package com.jdscott.cyber.core.filecracker;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * CrackerEngine - Dictionary Attack Engine for Encrypted Files
 * 
 * This class provides dictionary attack functionality for files encrypted
 * by the File Encryptor module. It attempts to decrypt files using
 * passwords from a wordlist file.
 * 
 * Features:
 * - Dictionary attack on AES-256 encrypted files
 * - Support for large wordlists with streaming
 * - Real-time progress callbacks
 * - Efficient password testing
 * - GCM authentication validation
 * - Thread-safe operation with cancellation support
 * 
 * Security Notes:
 * - Only works on files encrypted by this toolkit
 * - Uses the same key derivation as the encryptor
 * - Validates GCM authentication tags
 * - Stops immediately on successful decryption
 * 
 * @author Cyber Toolkit Team
 * @version 1.0
 * @since 2024
 */
public class CrackerEngine {

    // Encryption constants (must match CryptoUtils)
    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String HASH_ALGORITHM = "SHA-256";
    private static final int KEY_SIZE = 256; // bits
    private static final int IV_SIZE = 12; // bytes for GCM
    private static final int GCM_TAG_LENGTH = 128; // bits
    private static final int BUFFER_SIZE = 8192; // 8KB buffer

    // Cracking state
    private volatile boolean shouldStop = false;
    private ProgressCallback progressCallback;

    /**
     * Progress callback interface for real-time updates
     */
    public interface ProgressCallback {
        void onAttempt(String password, int attemptCount);
        void onSuccess(String password, int attemptCount);
        void onFailure(int totalAttempts);
        void onError(String error);
    }

    /**
     * Set the progress callback for real-time updates
     * 
     * @param callback the progress callback interface
     */
    public void setProgressCallback(ProgressCallback callback) {
        this.progressCallback = callback;
    }

    /**
     * Stop the cracking process
     */
    public void stopCracking() {
        shouldStop = true;
    }

    /**
     * Perform dictionary attack on an encrypted file
     * 
     * @param encryptedFilePath path to the encrypted file
     * @param wordlistPath path to the wordlist file
     * @throws Exception if cracking fails
     */
    public void crackFile(String encryptedFilePath, String wordlistPath) throws Exception {
        // Reset stop flag
        shouldStop = false;

        // Validate inputs
        if (encryptedFilePath == null || encryptedFilePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Encrypted file path cannot be null or empty");
        }

        if (wordlistPath == null || wordlistPath.trim().isEmpty()) {
            throw new IllegalArgumentException("Wordlist path cannot be null or empty");
        }

        File encryptedFile = new File(encryptedFilePath);
        File wordlistFile = new File(wordlistPath);

        if (!encryptedFile.exists()) {
            throw new IllegalArgumentException("Encrypted file does not exist: " + encryptedFilePath);
        }

        if (!wordlistFile.exists()) {
            throw new IllegalArgumentException("Wordlist file does not exist: " + wordlistPath);
        }

        if (!encryptedFile.canRead()) {
            throw new IllegalArgumentException("Cannot read encrypted file: " + encryptedFilePath);
        }

        if (!wordlistFile.canRead()) {
            throw new IllegalArgumentException("Cannot read wordlist file: " + wordlistPath);
        }

        // Check if file is large enough to contain IV
        if (encryptedFile.length() < IV_SIZE) {
            throw new IllegalArgumentException("File is too small to be a valid encrypted file");
        }

        // Read IV from the beginning of the encrypted file
        byte[] iv = readIVFromFile(encryptedFile);

        // Perform dictionary attack
        performDictionaryAttack(encryptedFile, wordlistFile, iv);
    }

    /**
     * Read the IV from the beginning of the encrypted file
     * 
     * @param encryptedFile the encrypted file to read from
     * @return byte array containing the IV
     * @throws IOException if reading fails
     */
    private byte[] readIVFromFile(File encryptedFile) throws IOException {
        byte[] iv = new byte[IV_SIZE];
        try (FileInputStream fis = new FileInputStream(encryptedFile)) {
            int bytesRead = fis.read(iv);
            if (bytesRead != IV_SIZE) {
                throw new IllegalArgumentException("Invalid encrypted file format");
            }
        }
        return iv;
    }

    /**
     * Perform dictionary attack using the provided wordlist
     * 
     * @param encryptedFile the encrypted file to crack
     * @param wordlistFile the wordlist file to use
     * @param iv the initialization vector from the encrypted file
     * @throws Exception if cracking fails
     */
    private void performDictionaryAttack(File encryptedFile, File wordlistFile, byte[] iv) throws Exception {
        int attemptCount = 0;
        String currentPassword = "";

        try (BufferedReader reader = new BufferedReader(new FileReader(wordlistFile))) {
            String line;
            
            while ((line = reader.readLine()) != null && !shouldStop) {
                // Clean the password line
                currentPassword = line.trim();
                
                // Skip empty lines
                if (currentPassword.isEmpty()) {
                    continue;
                }

                attemptCount++;

                // Notify progress callback
                if (progressCallback != null) {
                    progressCallback.onAttempt(currentPassword, attemptCount);
                }

                // Try to decrypt with current password
                if (tryDecryptWithPassword(encryptedFile, currentPassword, iv)) {
                    // Success! Password found
                    if (progressCallback != null) {
                        progressCallback.onSuccess(currentPassword, attemptCount);
                    }
                    return;
                }

                // Check if we should stop
                if (shouldStop) {
                    break;
                }
            }

            // If we get here, password was not found
            if (progressCallback != null) {
                progressCallback.onFailure(attemptCount);
            }

        } catch (Exception e) {
            if (progressCallback != null) {
                progressCallback.onError("Error during cracking: " + e.getMessage());
            }
            throw e;
        }
    }

    /**
     * Try to decrypt the file with a specific password
     * 
     * @param encryptedFile the encrypted file
     * @param password the password to try
     * @param iv the initialization vector
     * @return true if decryption succeeds, false otherwise
     */
    private boolean tryDecryptWithPassword(File encryptedFile, String password, byte[] iv) {
        try {
            // Generate key from password (same as CryptoUtils)
            SecretKey secretKey = deriveKeyFromPassword(password);

            // Initialize cipher for decryption
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmSpec);

            // Try to decrypt a small portion to test the password
            return testDecryption(encryptedFile, cipher);

        } catch (Exception e) {
            // Password is incorrect or file is corrupted
            return false;
        }
    }

    /**
     * Test decryption by attempting to decrypt a small portion
     * 
     * @param encryptedFile the encrypted file
     * @param cipher the initialized cipher
     * @return true if decryption test succeeds, false otherwise
     */
    private boolean testDecryption(File encryptedFile, Cipher cipher) {
        try (FileInputStream fis = new FileInputStream(encryptedFile)) {
            // Skip the IV bytes
            fis.skip(IV_SIZE);
            
            // Try to decrypt a small buffer to test the password
            byte[] testBuffer = new byte[Math.min(BUFFER_SIZE, (int) (encryptedFile.length() - IV_SIZE))];
            int bytesRead = fis.read(testBuffer);
            
            if (bytesRead > 0) {
                // Try to decrypt the test buffer
                cipher.doFinal(testBuffer, 0, bytesRead);
                return true; // If no exception, password is correct
            }
            
            return false;
            
        } catch (Exception e) {
            // Decryption failed, password is incorrect
            return false;
        }
    }

    /**
     * Derive a 256-bit AES key from a password using SHA-256
     * (Same implementation as CryptoUtils)
     * 
     * @param password the password to derive the key from
     * @return SecretKey object for AES encryption
     * @throws NoSuchAlgorithmException if SHA-256 is not available
     */
    private SecretKey deriveKeyFromPassword(String password) throws NoSuchAlgorithmException {
        // Hash the password to create a consistent key
        MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
        byte[] hashedPassword = digest.digest(password.getBytes(StandardCharsets.UTF_8));
        
        // Use the first 32 bytes (256 bits) of the hash as the key
        byte[] keyBytes = Arrays.copyOf(hashedPassword, KEY_SIZE / 8);
        
        return new SecretKeySpec(keyBytes, ALGORITHM);
    }

    /**
     * Get estimated time for cracking based on wordlist size
     * 
     * @param wordlistPath path to the wordlist file
     * @return estimated time in seconds (rough approximation)
     */
    public static long getEstimatedTime(String wordlistPath) {
        try {
            File wordlistFile = new File(wordlistPath);
            if (!wordlistFile.exists()) {
                return -1;
            }

            // Count lines in wordlist (rough estimate)
            long lineCount = 0;
            try (BufferedReader reader = new BufferedReader(new FileReader(wordlistFile))) {
                while (reader.readLine() != null) {
                    lineCount++;
                }
            }

            // Rough estimate: 1000 attempts per second
            return lineCount / 1000;

        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * Validate if a file appears to be encrypted by this toolkit
     * 
     * @param filePath path to the file to check
     * @return true if the file appears to be encrypted, false otherwise
     */
    public static boolean isEncryptedFile(String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists() || file.length() < IV_SIZE) {
                return false;
            }
            
            // Check if file has .encrypted extension
            return file.getName().endsWith(".encrypted");
            
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get wordlist statistics
     * 
     * @param wordlistPath path to the wordlist file
     * @return WordlistStats object with statistics
     */
    public static WordlistStats getWordlistStats(String wordlistPath) {
        WordlistStats stats = new WordlistStats();
        
        try {
            File wordlistFile = new File(wordlistPath);
            if (!wordlistFile.exists()) {
                return stats;
            }

            long lineCount = 0;
            long totalLength = 0;
            int minLength = Integer.MAX_VALUE;
            int maxLength = 0;

            try (BufferedReader reader = new BufferedReader(new FileReader(wordlistFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (!line.isEmpty()) {
                        lineCount++;
                        int length = line.length();
                        totalLength += length;
                        minLength = Math.min(minLength, length);
                        maxLength = Math.max(maxLength, length);
                    }
                }
            }

            stats.totalWords = lineCount;
            stats.averageLength = lineCount > 0 ? (double) totalLength / lineCount : 0;
            stats.minLength = minLength == Integer.MAX_VALUE ? 0 : minLength;
            stats.maxLength = maxLength;
            stats.fileSize = wordlistFile.length();

        } catch (Exception e) {
            // Return empty stats on error
        }

        return stats;
    }

    /**
     * Wordlist statistics class
     */
    public static class WordlistStats {
        public long totalWords = 0;
        public double averageLength = 0;
        public int minLength = 0;
        public int maxLength = 0;
        public long fileSize = 0;
    }
} 