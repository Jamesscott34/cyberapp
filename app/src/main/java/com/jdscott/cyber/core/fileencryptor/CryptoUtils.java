package com.jdscott.cyber.core.fileencryptor;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.CipherOutputStream;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * CryptoUtils - AES Encryption/Decryption Utility Class
 * 
 * This class provides AES-256 encryption and decryption functionality for files.
 * It uses AES/GCM/NoPadding mode for authenticated encryption, which provides
 * both confidentiality and integrity protection.
 * 
 * Features:
 * - AES-256 encryption with GCM mode
 * - Secure random IV generation
 * - Password-based key derivation using SHA-256
 * - Support for large files with streaming
 * - Authenticated encryption (prevents tampering)
 * - Proper error handling and validation
 * 
 * Security Notes:
 * - Uses 256-bit AES keys
 * - 12-byte random IV for each operation
 * - GCM mode provides authentication
 * - Password is hashed before key derivation
 * 
 * @author Cyber Toolkit Team
 * @version 1.0
 * @since 2024
 */
public class CryptoUtils {

    // Encryption constants
    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String HASH_ALGORITHM = "SHA-256";
    private static final int KEY_SIZE = 256; // bits
    private static final int IV_SIZE = 12; // bytes for GCM
    private static final int GCM_TAG_LENGTH = 128; // bits
    private static final int BUFFER_SIZE = 8192; // 8KB buffer for streaming

    /**
     * Encrypt a file using AES-256 with GCM mode
     * 
     * @param inputFilePath path to the file to encrypt
     * @param password password to derive the encryption key
     * @return path to the encrypted file
     * @throws Exception if encryption fails
     */
    public static String encryptFile(String inputFilePath, String password) throws Exception {
        // Validate inputs
        if (inputFilePath == null || inputFilePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Input file path cannot be null or empty");
        }
        
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }

        File inputFile = new File(inputFilePath);
        if (!inputFile.exists()) {
            throw new IllegalArgumentException("Input file does not exist: " + inputFilePath);
        }

        if (!inputFile.canRead()) {
            throw new IllegalArgumentException("Cannot read input file: " + inputFilePath);
        }

        // Generate output file path
        String outputFilePath = generateEncryptedFilePath(inputFilePath);
        File outputFile = new File(outputFilePath);

        // Create parent directories if they don't exist
        File parentDir = outputFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            if (!parentDir.mkdirs()) {
                throw new IOException("Failed to create output directory: " + parentDir.getAbsolutePath());
            }
        }

        // Generate encryption key from password
        SecretKey secretKey = deriveKeyFromPassword(password);
        
        // Generate random IV
        byte[] iv = generateRandomIV();
        
        // Initialize cipher for encryption
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, gcmSpec);

        // Perform encryption with streaming
        try (FileInputStream fis = new FileInputStream(inputFile);
             FileOutputStream fos = new FileOutputStream(outputFile)) {
            
            // Write IV to the beginning of the encrypted file
            fos.write(iv);
            
            // Encrypt file content
            try (CipherOutputStream cos = new CipherOutputStream(fos, cipher)) {
                byte[] buffer = new byte[BUFFER_SIZE];
                int bytesRead;
                
                while ((bytesRead = fis.read(buffer)) != -1) {
                    cos.write(buffer, 0, bytesRead);
                }
            }
        }

        return outputFilePath;
    }

    /**
     * Encrypt a file from input stream to output file using AES-256 with GCM mode
     * 
     * @param inputStream input stream to encrypt
     * @param outputFile output file to write encrypted data
     * @param password password to derive the encryption key
     * @throws Exception if encryption fails
     */
    public static void encryptStream(InputStream inputStream, File outputFile, String password) throws Exception {
        // Validate inputs
        if (inputStream == null) {
            throw new IllegalArgumentException("Input stream cannot be null");
        }
        
        if (outputFile == null) {
            throw new IllegalArgumentException("Output file cannot be null");
        }
        
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }

        // Create parent directories if they don't exist
        File parentDir = outputFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            if (!parentDir.mkdirs()) {
                throw new IOException("Failed to create output directory: " + parentDir.getAbsolutePath());
            }
        }

        // Generate encryption key from password
        SecretKey secretKey = deriveKeyFromPassword(password);
        
        // Generate random IV
        byte[] iv = generateRandomIV();
        
        // Initialize cipher
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, gcmSpec);
        
        // Write IV to output file first
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            fos.write(iv);
            
            // Create cipher output stream
            CipherOutputStream cos = new CipherOutputStream(fos, cipher);
            
            // Copy data from input stream to cipher output stream
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                cos.write(buffer, 0, bytesRead);
            }
            
            // Important: Close the cipher output stream to finalize encryption
            cos.close();
        }
        
        inputStream.close();
    }

    /**
     * Decrypt a file using AES-256 with GCM mode
     * 
     * @param inputFilePath path to the encrypted file
     * @param password password used for encryption
     * @return path to the decrypted file
     * @throws Exception if decryption fails
     */
    public static String decryptFile(String inputFilePath, String password) throws Exception {
        // Validate inputs
        if (inputFilePath == null || inputFilePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Input file path cannot be null or empty");
        }
        
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }

        File inputFile = new File(inputFilePath);
        if (!inputFile.exists()) {
            throw new IllegalArgumentException("Input file does not exist: " + inputFilePath);
        }

        if (!inputFile.canRead()) {
            throw new IllegalArgumentException("Cannot read input file: " + inputFilePath);
        }

        // Check if file is large enough to contain IV
        if (inputFile.length() < IV_SIZE) {
            throw new IllegalArgumentException("File is too small to be a valid encrypted file");
        }

        // Generate output file path
        String outputFilePath = generateDecryptedFilePath(inputFilePath);
        File outputFile = new File(outputFilePath);

        // Create parent directories if they don't exist
        File parentDir = outputFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            if (!parentDir.mkdirs()) {
                throw new IOException("Failed to create output directory: " + parentDir.getAbsolutePath());
            }
        }

        // Generate decryption key from password
        SecretKey secretKey = deriveKeyFromPassword(password);

        // Read IV from the beginning of the encrypted file
        byte[] iv = new byte[IV_SIZE];
        try (FileInputStream fis = new FileInputStream(inputFile)) {
            int bytesRead = fis.read(iv);
            if (bytesRead != IV_SIZE) {
                throw new IllegalArgumentException("Invalid encrypted file format");
            }
        }

        // Initialize cipher for decryption
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmSpec);

        // Perform decryption with streaming
        try (FileInputStream fis = new FileInputStream(inputFile);
             FileOutputStream fos = new FileOutputStream(outputFile)) {
            
            // Skip the IV bytes
            fis.skip(IV_SIZE);
            
            // Decrypt file content
            try (CipherInputStream cis = new CipherInputStream(fis, cipher)) {
                byte[] buffer = new byte[BUFFER_SIZE];
                int bytesRead;
                
                while ((bytesRead = cis.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesRead);
                }
            }
        }

        return outputFilePath;
    }

    /**
     * Decrypt a file from input stream to output file using AES-256 with GCM mode
     * 
     * @param inputStream input stream to decrypt
     * @param outputFile output file to write decrypted data
     * @param password password to derive the decryption key
     * @throws Exception if decryption fails
     */
    public static void decryptStream(InputStream inputStream, File outputFile, String password) throws Exception {
        // Validate inputs
        if (inputStream == null) {
            throw new IllegalArgumentException("Input stream cannot be null");
        }
        
        if (outputFile == null) {
            throw new IllegalArgumentException("Output file cannot be null");
        }
        
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }

        // Create parent directories if they don't exist
        File parentDir = outputFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            if (!parentDir.mkdirs()) {
                throw new IOException("Failed to create output directory: " + parentDir.getAbsolutePath());
            }
        }

        // Generate decryption key from password
        SecretKey secretKey = deriveKeyFromPassword(password);

        // Read IV from the beginning of the encrypted file
        byte[] iv = new byte[IV_SIZE];
        int bytesRead = inputStream.read(iv);
        if (bytesRead != IV_SIZE) {
            throw new IllegalArgumentException("Invalid encrypted file format - cannot read IV");
        }

        // Initialize cipher for decryption
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmSpec);

        // Decrypt file content
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            // Create cipher input stream
            CipherInputStream cis = new CipherInputStream(inputStream, cipher);
            
            // Copy data from cipher input stream to output file
            byte[] buffer = new byte[BUFFER_SIZE];
            while ((bytesRead = cis.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }
    }

    /**
     * Test if a password can decrypt a file without saving the result
     * 
     * @param inputStream input stream of the encrypted file
     * @param password password to test
     * @return true if the password is correct, false otherwise
     * @throws Exception if there's an error reading the file
     */
    public static boolean testPassword(InputStream inputStream, String password) throws Exception {
        // Validate inputs
        if (inputStream == null) {
            throw new IllegalArgumentException("Input stream cannot be null");
        }
        
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }

        // Generate decryption key from password
        SecretKey secretKey = deriveKeyFromPassword(password);

        // Read IV from the beginning of the encrypted file
        byte[] iv = new byte[IV_SIZE];
        int bytesRead = inputStream.read(iv);
        if (bytesRead != IV_SIZE) {
            throw new IllegalArgumentException("Invalid encrypted file format - cannot read IV");
        }

        // Initialize cipher for decryption
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmSpec);

        // Try to decrypt a small portion to test the password
        try (CipherInputStream cis = new CipherInputStream(inputStream, cipher)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int totalBytesRead = 0;
            
            // Read a small amount to test if decryption works
            while ((bytesRead = cis.read(buffer)) != -1) {
                totalBytesRead += bytesRead;
                // If we can read at least some data, the password is likely correct
                if (totalBytesRead > 0) {
                    return true;
                }
            }
            
            // If we get here, the password was correct but the file was empty
            return true;
        } catch (Exception e) {
            // If decryption fails, the password is incorrect
            return false;
        }
    }

    /**
     * Verify that a file is properly encrypted by checking its structure
     * 
     * @param filePath path to the file to verify
     * @return true if the file appears to be properly encrypted, false otherwise
     */
    public static boolean verifyEncryptedFile(String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists() || file.length() < IV_SIZE + 16) { // IV + minimum encrypted data
                return false;
            }
            
            // Try to read the IV (first 12 bytes)
            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] iv = new byte[IV_SIZE];
                int bytesRead = fis.read(iv);
                if (bytesRead != IV_SIZE) {
                    return false;
                }
                
                // Check if the file contains more data after the IV
                if (file.length() <= IV_SIZE) {
                    return false;
                }
                
                return true;
            }
            
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Derive a 256-bit AES key from a password using SHA-256
     * 
     * @param password the password to derive the key from
     * @return SecretKey object for AES encryption
     * @throws NoSuchAlgorithmException if SHA-256 is not available
     */
    private static SecretKey deriveKeyFromPassword(String password) throws NoSuchAlgorithmException {
        // Hash the password to create a consistent key
        MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
        byte[] hashedPassword = digest.digest(password.getBytes(StandardCharsets.UTF_8));
        
        // Use the first 32 bytes (256 bits) of the hash as the key
        byte[] keyBytes = Arrays.copyOf(hashedPassword, KEY_SIZE / 8);
        
        return new SecretKeySpec(keyBytes, ALGORITHM);
    }

    /**
     * Generate a cryptographically secure random IV
     * 
     * @return byte array containing the random IV
     */
    private static byte[] generateRandomIV() {
        SecureRandom secureRandom = new SecureRandom();
        byte[] iv = new byte[IV_SIZE];
        secureRandom.nextBytes(iv);
        return iv;
    }

    /**
     * Generate the output file path for encrypted files
     * 
     * @param inputFilePath path to the original file
     * @return path for the encrypted file
     */
    private static String generateEncryptedFilePath(String inputFilePath) {
        File inputFile = new File(inputFilePath);
        String fileName = inputFile.getName();
        String parentPath = inputFile.getParent();
        
        // Keep original filename (no .encrypted extension)
        String encryptedFileName = fileName;
        
        if (parentPath != null) {
            return parentPath + File.separator + encryptedFileName;
        } else {
            return encryptedFileName;
        }
    }

    /**
     * Generate the output file path for decrypted files
     * 
     * @param inputFilePath path to the encrypted file
     * @return path for the decrypted file
     */
    private static String generateDecryptedFilePath(String inputFilePath) {
        File inputFile = new File(inputFilePath);
        String fileName = inputFile.getName();
        String parentPath = inputFile.getParent();
        
        // Remove .encrypted extension if present
        String decryptedFileName = fileName;
        if (fileName.endsWith(".encrypted")) {
            decryptedFileName = fileName.substring(0, fileName.length() - 10);
        } else {
            decryptedFileName = fileName + ".decrypted";
        }
        
        if (parentPath != null) {
            return parentPath + File.separator + decryptedFileName;
        } else {
            return decryptedFileName;
        }
    }

    /**
     * Validate if a file appears to be encrypted by this utility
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
            
            // Use the verification method to check if it's properly encrypted
            return verifyEncryptedFile(filePath);
            
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get the size of the encrypted file (original size + overhead)
     * 
     * @param originalFileSize size of the original file in bytes
     * @return estimated size of the encrypted file in bytes
     */
    public static long getEncryptedFileSize(long originalFileSize) {
        // IV size + original size + GCM tag size
        return IV_SIZE + originalFileSize + (GCM_TAG_LENGTH / 8);
    }

    /**
     * Encrypt a file in application-compatible mode (maintains file structure)
     * This creates a password-protected file that applications can recognize
     * 
     * @param inputStream input stream to encrypt
     * @param outputFile output file to write encrypted data
     * @param password password to derive the encryption key
     * @throws Exception if encryption fails
     */
    public static void encryptStreamAppCompatible(InputStream inputStream, File outputFile, String password) throws Exception {
        // Validate inputs
        if (inputStream == null) {
            throw new IllegalArgumentException("Input stream cannot be null");
        }
        
        if (outputFile == null) {
            throw new IllegalArgumentException("Output file cannot be null");
        }
        
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }

        // Create parent directories if they don't exist
        File parentDir = outputFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            if (!parentDir.mkdirs()) {
                throw new IOException("Failed to create output directory: " + parentDir.getAbsolutePath());
            }
        }

        // Generate encryption key from password
        SecretKey secretKey = deriveKeyFromPassword(password);
        
        // Generate random IV
        byte[] iv = generateRandomIV();
        
        // Initialize cipher
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, gcmSpec);
        
        // For application-compatible mode, we'll add a header that applications can recognize
        // but the actual content will be encrypted
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            // Write a custom header that indicates this is a password-protected file
            String header = "CYBER_TOOLKIT_PROTECTED_FILE";
            fos.write(header.getBytes(StandardCharsets.UTF_8));
            fos.write(iv);
            
            // Create cipher output stream
            CipherOutputStream cos = new CipherOutputStream(fos, cipher);
            
            // Copy data from input stream to cipher output stream
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                cos.write(buffer, 0, bytesRead);
            }
            
            cos.close(); // Important: Close the cipher output stream to finalize encryption
        }
        
        inputStream.close();
    }
    
    /**
     * Decrypt a file in application-compatible mode
     * 
     * @param inputStream input stream of the encrypted file
     * @param outputFile output file to write decrypted data
     * @param password password to derive the decryption key
     * @throws Exception if decryption fails
     */
    public static void decryptStreamAppCompatible(InputStream inputStream, File outputFile, String password) throws Exception {
        // Validate inputs
        if (inputStream == null) {
            throw new IllegalArgumentException("Input stream cannot be null");
        }
        
        if (outputFile == null) {
            throw new IllegalArgumentException("Output file cannot be null");
        }
        
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }

        // Create parent directories if they don't exist
        File parentDir = outputFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            if (!parentDir.mkdirs()) {
                throw new IOException("Failed to create output directory: " + parentDir.getAbsolutePath());
            }
        }

        // Generate decryption key from password
        SecretKey secretKey = deriveKeyFromPassword(password);

        // Read header and IV
        byte[] headerBytes = new byte[28]; // "CYBER_TOOLKIT_PROTECTED_FILE" length
        int headerRead = inputStream.read(headerBytes);
        if (headerRead != 28) {
            throw new IllegalArgumentException("Invalid protected file format - cannot read header");
        }
        
        String header = new String(headerBytes, StandardCharsets.UTF_8);
        if (!header.equals("CYBER_TOOLKIT_PROTECTED_FILE")) {
            throw new IllegalArgumentException("Invalid protected file format - incorrect header");
        }

        // Read IV from the file
        byte[] iv = new byte[IV_SIZE];
        int bytesRead = inputStream.read(iv);
        if (bytesRead != IV_SIZE) {
            throw new IllegalArgumentException("Invalid protected file format - cannot read IV");
        }

        // Initialize cipher for decryption
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmSpec);

        // Decrypt file content
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            // Create cipher input stream
            CipherInputStream cis = new CipherInputStream(inputStream, cipher);
            
            // Copy data from cipher input stream to output file
            byte[] buffer = new byte[BUFFER_SIZE];
            while ((bytesRead = cis.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }
    }
    
    /**
     * Test if a password can decrypt an application-compatible file
     * 
     * @param inputStream input stream of the protected file
     * @param password password to test
     * @return true if the password is correct, false otherwise
     * @throws Exception if there's an error reading the file
     */
    public static boolean testPasswordAppCompatible(InputStream inputStream, String password) throws Exception {
        // Validate inputs
        if (inputStream == null) {
            throw new IllegalArgumentException("Input stream cannot be null");
        }
        
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }

        // Generate decryption key from password
        SecretKey secretKey = deriveKeyFromPassword(password);

        // Read header
        byte[] headerBytes = new byte[28];
        int headerRead = inputStream.read(headerBytes);
        if (headerRead != 28) {
            return false;
        }
        
        String header = new String(headerBytes, StandardCharsets.UTF_8);
        if (!header.equals("CYBER_TOOLKIT_PROTECTED_FILE")) {
            return false;
        }

        // Read IV
        byte[] iv = new byte[IV_SIZE];
        int bytesRead = inputStream.read(iv);
        if (bytesRead != IV_SIZE) {
            return false;
        }

        // Initialize cipher for decryption
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmSpec);

        // Try to decrypt a small portion to test the password
        try (CipherInputStream cis = new CipherInputStream(inputStream, cipher)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int totalBytesRead = 0;
            
            // Read a small amount to test if decryption works
            while ((bytesRead = cis.read(buffer)) != -1) {
                totalBytesRead += bytesRead;
                // If we can read at least some data, the password is likely correct
                if (totalBytesRead > 0) {
                    return true;
                }
            }
            
            // If we get here, the password was correct but the file was empty
            return true;
        } catch (Exception e) {
            // If decryption fails, the password is incorrect
            return false;
        }
    }
} 