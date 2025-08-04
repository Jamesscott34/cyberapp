package com.jdscott.cyber.core.filecracker;

import android.util.Log;

import com.jdscott.cyber.core.fileencryptor.CryptoUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.GeneralSecurityException;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * CrackerEngine - Core dictionary attack engine for encrypted files
 * 
 * This class implements the dictionary attack functionality for cracking
 * encrypted files. It reads passwords from a wordlist and attempts to
 * decrypt the target file using each password.
 * 
 * Features:
 * - Dictionary attack on AES-256 encrypted files
 * - Progress tracking and callbacks
 * - Configurable attack parameters
 * - Thread-safe operation
 * - Error handling and recovery
 * 
 * Security Notes:
 * - Only works on files encrypted by this toolkit
 * - Requires the original encrypted file
 * - Dictionary attacks are resource-intensive
 * - Success rate depends on wordlist quality
 * 
 * @author Cyber Toolkit Team
 * @version 1.0
 * @since 2024
 */
public class CrackerEngine {

    private static final String TAG = "CrackerEngine";
    private ProgressCallback progressCallback;
    private final AtomicBoolean shouldStop = new AtomicBoolean(false);

    /**
     * Progress callback interface for real-time updates
     */
    public interface ProgressCallback {
        /**
         * Called when a password attempt is made
         * 
         * @param password the password being tried
         * @param attemptCount the current attempt number
         */
        void onAttempt(String password, int attemptCount);

        /**
         * Called when a password is successfully found
         * 
         * @param password the correct password
         * @param attemptCount the number of attempts made
         */
        void onSuccess(String password, int attemptCount);

        /**
         * Called when all passwords have been tried without success
         * 
         * @param totalAttempts the total number of attempts made
         */
        void onFailure(int totalAttempts);

        /**
         * Called when an error occurs during cracking
         * 
         * @param error the error message
         */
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
     * Stop the current cracking operation
     */
    public void stopCracking() {
        shouldStop.set(true);
    }

    /**
     * Attempt to crack an encrypted file using a dictionary attack
     * 
     * @param encryptedFilePath path to the encrypted file
     * @param wordlistPath path to the wordlist file
     * @throws IOException if file operations fail
     * @throws GeneralSecurityException if cryptographic operations fail
     */
    public void crackFile(String encryptedFilePath, String wordlistPath) 
            throws IOException, GeneralSecurityException {
        
        Log.d(TAG, "Starting dictionary attack on: " + encryptedFilePath);
        Log.d(TAG, "Using wordlist: " + wordlistPath);

        // Reset stop flag
        shouldStop.set(false);

        // Validate inputs
        File encryptedFile = new File(encryptedFilePath);
        File wordlistFile = new File(wordlistPath);

        if (!encryptedFile.exists()) {
            String error = "Encrypted file not found: " + encryptedFilePath;
            Log.e(TAG, error);
            if (progressCallback != null) {
                progressCallback.onError(error);
            }
            return;
        }

        if (!wordlistFile.exists()) {
            String error = "Wordlist file not found: " + wordlistPath;
            Log.e(TAG, error);
            if (progressCallback != null) {
                progressCallback.onError(error);
            }
            return;
        }

        // Read wordlist
        BufferedReader reader = new BufferedReader(new FileReader(wordlistFile));
        String password;
        int attemptCount = 0;

        try {
            while ((password = reader.readLine()) != null && !shouldStop.get()) {
                // Skip empty lines
                password = password.trim();
                if (password.isEmpty()) {
                    continue;
                }

                attemptCount++;

                // Notify progress
                if (progressCallback != null) {
                    progressCallback.onAttempt(password, attemptCount);
                }

                // Try to decrypt with this password
                if (tryPassword(encryptedFilePath, password)) {
                    Log.i(TAG, "Password found: " + password + " after " + attemptCount + " attempts");
                    if (progressCallback != null) {
                        progressCallback.onSuccess(password, attemptCount);
                    }
                    return;
                }

                // Log progress every 100 attempts
                if (attemptCount % 100 == 0) {
                    Log.d(TAG, "Tried " + attemptCount + " passwords...");
                }
            }

            // If we get here, no password was found
            Log.w(TAG, "Password not found after " + attemptCount + " attempts");
            if (progressCallback != null) {
                progressCallback.onFailure(attemptCount);
            }

        } finally {
            reader.close();
        }
    }

    /**
     * Attempt to crack an encrypted file using a dictionary attack with InputStream
     * 
     * @param encryptedFileStream input stream of the encrypted file
     * @param wordlistStream input stream of the wordlist file
     * @throws IOException if stream operations fail
     * @throws GeneralSecurityException if cryptographic operations fail
     */
    public void crackFileWithStream(InputStream encryptedFileStream, InputStream wordlistStream) 
            throws IOException, GeneralSecurityException {
        
        Log.d(TAG, "Starting dictionary attack with streams");

        // Reset stop flag
        shouldStop.set(false);

        // Validate inputs
        if (encryptedFileStream == null) {
            String error = "Encrypted file stream is null";
            Log.e(TAG, error);
            if (progressCallback != null) {
                progressCallback.onError(error);
            }
            return;
        }

        if (wordlistStream == null) {
            String error = "Wordlist stream is null";
            Log.e(TAG, error);
            if (progressCallback != null) {
                progressCallback.onError(error);
            }
            return;
        }

        // Read wordlist
        BufferedReader reader = new BufferedReader(new InputStreamReader(wordlistStream));
        String password;
        int attemptCount = 0;

        try {
            while ((password = reader.readLine()) != null && !shouldStop.get()) {
                // Skip empty lines
                password = password.trim();
                if (password.isEmpty()) {
                    continue;
                }

                attemptCount++;

                // Notify progress
                if (progressCallback != null) {
                    progressCallback.onAttempt(password, attemptCount);
                }

                // Try to decrypt with this password
                if (tryPasswordWithStream(encryptedFileStream, password)) {
                    Log.i(TAG, "Password found: " + password + " after " + attemptCount + " attempts");
                    if (progressCallback != null) {
                        progressCallback.onSuccess(password, attemptCount);
                    }
                    return;
                }

                // Log progress every 100 attempts
                if (attemptCount % 100 == 0) {
                    Log.d(TAG, "Tried " + attemptCount + " passwords...");
                }
            }

            // If we get here, no password was found
            Log.w(TAG, "Password not found after " + attemptCount + " attempts");
            if (progressCallback != null) {
                progressCallback.onFailure(attemptCount);
            }

        } finally {
            reader.close();
        }
    }

    /**
     * Try to decrypt the file with a specific password
     * 
     * @param encryptedFilePath path to the encrypted file
     * @param password the password to try
     * @return true if the password is correct, false otherwise
     */
    private boolean tryPassword(String encryptedFilePath, String password) {
        try {
            // Attempt to decrypt - CryptoUtils will create the output file automatically
            String decryptedFilePath = CryptoUtils.decryptFile(encryptedFilePath, password);
            
            // If we get here, decryption was successful
            Log.d(TAG, "Successful decryption with password: " + password);
            
            // Clean up the decrypted file since we only needed to test the password
            File decryptedFile = new File(decryptedFilePath);
            if (decryptedFile.exists()) {
                decryptedFile.delete();
            }
            
            return true;
            
        } catch (Exception e) {
            // Decryption failed, this password is incorrect
            Log.d(TAG, "Password '" + password + "' failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Try to decrypt the file with a specific password using InputStream
     * 
     * @param encryptedFileStream input stream of the encrypted file
     * @param password the password to try
     * @return true if the password is correct, false otherwise
     */
    private boolean tryPasswordWithStream(InputStream encryptedFileStream, String password) {
        try {
            // Test the password without actually decrypting
            return CryptoUtils.testPassword(encryptedFileStream, password);
        } catch (Exception e) {
            Log.d(TAG, "Password test failed for: " + password + " - " + e.getMessage());
            return false;
        }
    }

    /**
     * Get statistics about the cracking process
     * 
     * @param wordlistPath path to the wordlist file
     * @return number of passwords in the wordlist
     * @throws IOException if file operations fail
     */
    public int getWordlistSize(String wordlistPath) throws IOException {
        File wordlistFile = new File(wordlistPath);
        if (!wordlistFile.exists()) {
            return 0;
        }

        BufferedReader reader = new BufferedReader(new FileReader(wordlistFile));
        int count = 0;
        
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    count++;
                }
            }
        } finally {
            reader.close();
        }

        return count;
    }

    /**
     * Validate if a file appears to be encrypted by this utility
     * 
     * @param filePath path to the file to check
     * @return true if the file appears to be encrypted, false otherwise
     */
    public boolean isEncryptedFile(String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists() || file.length() < 12) { // Minimum size for IV
                return false;
            }
            
            // Check if the file has the proper encrypted structure
            return CryptoUtils.verifyEncryptedFile(filePath);
            
        } catch (Exception e) {
            return false;
        }
    }
} 