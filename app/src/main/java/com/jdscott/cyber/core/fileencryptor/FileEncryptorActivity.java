package com.jdscott.cyber.core.fileencryptor;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Spinner;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.jdscott.cyber.R;
import com.jdscott.cyber.core.utils.PermissionUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

import java.util.ArrayList;
import java.util.List;
import android.widget.ArrayAdapter;

/**
 * FileEncryptorActivity - Main activity for the File Encryptor module
 * 
 * This activity provides a user interface for encrypting and decrypting files
 * using AES encryption. It handles file selection, password input, and
 * displays progress during encryption/decryption operations.
 * 
 * Features:
 * - File selection via system file picker
 * - AES-256 encryption/decryption
 * - Progress indication during operations
 * - Error handling and user feedback
 * - Support for large files
 * 
 * @author Cyber Toolkit Team
 * @version 1.0
 * @since 2024
 */
public class FileEncryptorActivity extends AppCompatActivity {

    // UI Components
    private EditText passwordInput;
    private Button selectFileButton;
    private Button encryptButton;
    private TextView selectedFileText;
    private TextView statusText;
    private ProgressBar progressBar;
    private Spinner encryptionModeSpinner;
    
    // File selection
    private Uri selectedFileUri;
    private String selectedFileName;
    
    // File picker launcher
    private ActivityResultLauncher<String> filePickerLauncher;
    
    // Permission launcher for storage access
    private ActivityResultLauncher<String> permissionLauncher;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_file_encryptor);
        
        // Initialize UI components
        initializeViews();
        setupClickListeners();
        setupSpinners();
        setupFilePickerLauncher();
        setupPermissionLauncher();
        
        // Log permission status for debugging
        logPermissionStatus();
    }

    /**
     * Log current permission status for debugging
     */
    private void logPermissionStatus() {
        boolean hasStoragePermission = PermissionUtils.hasStoragePermission(this);
        android.util.Log.d("FileEncryptor", "Storage permission granted: " + hasStoragePermission);
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            android.util.Log.d("FileEncryptor", "Android 13+ detected");
        } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            android.util.Log.d("FileEncryptor", "Android 11+ detected");
        } else {
            android.util.Log.d("FileEncryptor", "Android 10 or below detected");
        }
    }
    
    /**
     * Initialize UI components
     */
    private void initializeViews() {
        passwordInput = findViewById(R.id.password_input);
        selectFileButton = findViewById(R.id.select_file_button);
        encryptButton = findViewById(R.id.encrypt_button);
        selectedFileText = findViewById(R.id.selected_file_text);
        statusText = findViewById(R.id.status_text);
        progressBar = findViewById(R.id.progress_bar);
        encryptionModeSpinner = findViewById(R.id.encryption_mode_spinner);
        
        // Set initial button states
        encryptButton.setEnabled(false);
        selectedFileText.setVisibility(View.GONE);
        statusText.setVisibility(View.GONE);
        progressBar.setVisibility(View.GONE);
    }
    
    /**
     * Setup click listeners for buttons
     */
    private void setupClickListeners() {
        selectFileButton.setOnClickListener(v -> checkPermissionAndSelectFile());
        encryptButton.setOnClickListener(v -> {
            if (validateInputs()) {
                performEncryption();
            }
        });
    }
    
    /**
     * Setup spinners for encryption mode selection
     */
    private void setupSpinners() {
        // Encryption mode spinner
        List<String> encryptionModes = new ArrayList<>();
        encryptionModes.add("Strong Encryption (AES-256)");
        encryptionModes.add("Application-Compatible");
        
        ArrayAdapter<String> modeAdapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, encryptionModes);
        modeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        encryptionModeSpinner.setAdapter(modeAdapter);
    }
    
    /**
     * Setup file picker launcher
     */
    private void setupFilePickerLauncher() {
        filePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedFileUri = uri;
                    selectedFileName = getFileNameFromUri(uri);
                    
                    if (selectedFileName != null) {
                        selectedFileText.setText("Selected: " + selectedFileName);
                        selectedFileText.setVisibility(View.VISIBLE);
                        encryptButton.setEnabled(true);
                        statusText.setText("File selected successfully");
                        statusText.setVisibility(View.VISIBLE);
                        
                        // Test file accessibility
                        try {
                            InputStream testStream = getContentResolver().openInputStream(selectedFileUri);
                            if (testStream != null) {
                                testStream.close();
                                statusText.setText("File selected and accessible");
                            } else {
                                statusText.setText("Warning: File may not be accessible");
                            }
                        } catch (Exception e) {
                            statusText.setText("Error reading file: " + e.getMessage());
                            Toast.makeText(this, "Error accessing file: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    } else {
                        statusText.setText("Could not determine file name");
                        selectedFileText.setVisibility(View.GONE);
                        encryptButton.setEnabled(false);
                    }
                } else {
                    statusText.setText("No file selected");
                    statusText.setVisibility(View.VISIBLE);
                }
            }
        );
    }

    /**
     * Setup permission launcher
     */
    private void setupPermissionLauncher() {
        permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    openFilePicker();
                } else {
                    Toast.makeText(this, "Storage permission required to select files", Toast.LENGTH_LONG).show();
                }
            }
        );
    }

    /**
     * Check storage permission and select file
     */
    private void checkPermissionAndSelectFile() {
        if (PermissionUtils.hasStoragePermission(this)) {
            openFilePicker();
        } else {
            // Request the appropriate storage permission
            permissionLauncher.launch(PermissionUtils.getStoragePermission());
        }
    }

    /**
     * Open system file picker for file selection
     */
    private void openFilePicker() {
        filePickerLauncher.launch("*/*");
    }

    /**
     * Get file name from URI
     */
    private String getFileNameFromUri(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (index >= 0) {
                        result = cursor.getString(index);
                    }
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result;
    }

    /**
     * Validate user inputs before proceeding with encryption
     * 
     * @return true if all inputs are valid, false otherwise
     */
    private boolean validateInputs() {
        String password = passwordInput.getText().toString().trim();
        
        if (password.isEmpty()) {
            Toast.makeText(this, "Please enter a password", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        if (password.length() < 8) {
            Toast.makeText(this, "Password must be at least 8 characters", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        if (selectedFileUri == null) {
            Toast.makeText(this, "Please select a valid file", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        return true;
    }

    /**
     * Perform file encryption using AES-256
     */
    private void performEncryption() {
        String password = passwordInput.getText().toString().trim();
        String encryptionMode = encryptionModeSpinner.getSelectedItem().toString();
        
        // Show progress
        setProgressState(true, "Encrypting file...");
        
        // Run encryption in background thread
        new Thread(() -> {
            try {
                // Get input stream from URI
                InputStream inputStream = getContentResolver().openInputStream(selectedFileUri);
                if (inputStream == null) {
                    throw new IOException("Cannot open file");
                }
                
                // Create output file in app's private directory with original name
                String fileName = getFileNameFromUri(selectedFileUri);
                File outputDir = new File(getExternalFilesDir(null), "encrypted");
                if (!outputDir.exists()) {
                    outputDir.mkdirs();
                }
                File outputFile = new File(outputDir, fileName);
                
                // Choose encryption method based on selected mode
                if (encryptionMode.equals("Application-Compatible")) {
                    // Use application-compatible encryption
                    CryptoUtils.encryptStreamAppCompatible(inputStream, outputFile, password);
                    
                    runOnUiThread(() -> {
                        setProgressState(false, "File password-protected successfully!");
                        Toast.makeText(FileEncryptorActivity.this, 
                            "File password-protected: " + fileName + "\n" +
                            "Applications will prompt for password when opened", 
                            Toast.LENGTH_LONG).show();
                    });
                } else {
                    // Use strong encryption (original method)
                    CryptoUtils.encryptStream(inputStream, outputFile, password);
                    
                    // Verify the encrypted file
                    if (CryptoUtils.verifyEncryptedFile(outputFile.getAbsolutePath())) {
                        runOnUiThread(() -> {
                            setProgressState(false, "Encryption completed successfully!");
                            Toast.makeText(FileEncryptorActivity.this, 
                                "File encrypted and password protected: " + fileName + "\n" +
                                "File cannot be opened by regular applications", 
                                Toast.LENGTH_LONG).show();
                        });
                    } else {
                        throw new IOException("File encryption verification failed");
                    }
                }
                
            } catch (Exception e) {
                runOnUiThread(() -> {
                    setProgressState(false, "Encryption failed: " + e.getMessage());
                    Toast.makeText(FileEncryptorActivity.this, 
                        "Encryption error: " + e.getMessage(), 
                        Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }



    /**
     * Update UI to show progress state
     * 
     * @param inProgress true if operation is in progress, false otherwise
     * @param statusMessage message to display in status text
     */
    private void setProgressState(boolean inProgress, String statusMessage) {
        progressBar.setVisibility(inProgress ? View.VISIBLE : View.GONE);
        encryptButton.setEnabled(!inProgress);
        selectFileButton.setEnabled(!inProgress);
        passwordInput.setEnabled(!inProgress);
        statusText.setText(statusMessage);
    }
} 