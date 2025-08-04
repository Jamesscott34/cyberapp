package com.jdscott.cyber.core.fileencryptor;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.jdscott.cyber.R;

import java.io.File;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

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
    private Button decryptButton;
    private TextView selectedFileText;
    private TextView statusText;
    private ProgressBar progressBar;

    // File handling
    private Uri selectedFileUri;
    private String selectedFilePath;
    private File selectedFile;

    // Activity result launcher for file selection
    private final ActivityResultLauncher<Intent> filePickerLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                selectedFileUri = result.getData().getData();
                if (selectedFileUri != null) {
                    selectedFilePath = selectedFileUri.getPath();
                    selectedFile = new File(selectedFilePath);
                    updateFileSelectionUI();
                }
            }
        }
    );

    // Permission launcher for storage access
    private final ActivityResultLauncher<String> permissionLauncher = registerForActivityResult(
        new ActivityResultContracts.RequestPermission(),
        isGranted -> {
            if (isGranted) {
                openFilePicker();
            } else {
                Toast.makeText(this, "Storage permission required to select files", Toast.LENGTH_LONG).show();
            }
        }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_file_encryptor);
        
        initializeViews();
        setupClickListeners();
    }

    /**
     * Initialize all UI components and set initial states
     */
    private void initializeViews() {
        passwordInput = findViewById(R.id.password_input);
        selectFileButton = findViewById(R.id.select_file_button);
        encryptButton = findViewById(R.id.encrypt_button);
        decryptButton = findViewById(R.id.decrypt_button);
        selectedFileText = findViewById(R.id.selected_file_text);
        statusText = findViewById(R.id.status_text);
        progressBar = findViewById(R.id.progress_bar);

        // Set initial button states
        encryptButton.setEnabled(false);
        decryptButton.setEnabled(false);
        progressBar.setVisibility(View.GONE);
    }

    /**
     * Setup click listeners for all interactive elements
     */
    private void setupClickListeners() {
        selectFileButton.setOnClickListener(v -> checkPermissionAndSelectFile());
        
        encryptButton.setOnClickListener(v -> {
            if (validateInputs()) {
                performEncryption();
            }
        });
        
        decryptButton.setOnClickListener(v -> {
            if (validateInputs()) {
                performDecryption();
            }
        });
    }

    /**
     * Check storage permission and open file picker if granted
     */
    private void checkPermissionAndSelectFile() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) 
                != PackageManager.PERMISSION_GRANTED) {
            // Show explanation dialog first
            showPermissionExplanationDialog();
        } else {
            openFilePicker();
        }
    }

    /**
     * Show permission explanation dialog before requesting permission
     */
    private void showPermissionExplanationDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Storage Permission Required")
            .setMessage("This app needs access to your device storage to encrypt and decrypt files. " +
                       "This permission is required to select files for encryption/decryption.")
            .setPositiveButton("Grant Permission", (dialog, which) -> {
                permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    /**
     * Open system file picker for file selection
     */
    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        filePickerLauncher.launch(Intent.createChooser(intent, "Select a file"));
    }

    /**
     * Update UI to show selected file information
     */
    private void updateFileSelectionUI() {
        if (selectedFile != null && selectedFile.exists()) {
            selectedFileText.setText("Selected: " + selectedFile.getName());
            selectedFileText.setVisibility(View.VISIBLE);
            
            // Enable encryption/decryption buttons
            encryptButton.setEnabled(true);
            decryptButton.setEnabled(true);
            
            statusText.setText("File selected successfully");
        } else {
            selectedFileText.setVisibility(View.GONE);
            encryptButton.setEnabled(false);
            decryptButton.setEnabled(false);
            statusText.setText("No file selected");
        }
    }

    /**
     * Validate user inputs before proceeding with encryption/decryption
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
        
        if (selectedFile == null || !selectedFile.exists()) {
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
        
        // Show progress
        setProgressState(true, "Encrypting file...");
        
        // Run encryption in background thread
        new Thread(() -> {
            try {
                String outputPath = CryptoUtils.encryptFile(selectedFile.getAbsolutePath(), password);
                
                runOnUiThread(() -> {
                    setProgressState(false, "Encryption completed successfully!");
                    Toast.makeText(FileEncryptorActivity.this, 
                        "File encrypted: " + new File(outputPath).getName(), 
                        Toast.LENGTH_LONG).show();
                });
                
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
     * Perform file decryption using AES-256
     */
    private void performDecryption() {
        String password = passwordInput.getText().toString().trim();
        
        // Show progress
        setProgressState(true, "Decrypting file...");
        
        // Run decryption in background thread
        new Thread(() -> {
            try {
                String outputPath = CryptoUtils.decryptFile(selectedFile.getAbsolutePath(), password);
                
                runOnUiThread(() -> {
                    setProgressState(false, "Decryption completed successfully!");
                    Toast.makeText(FileEncryptorActivity.this, 
                        "File decrypted: " + new File(outputPath).getName(), 
                        Toast.LENGTH_LONG).show();
                });
                
            } catch (Exception e) {
                runOnUiThread(() -> {
                    setProgressState(false, "Decryption failed: " + e.getMessage());
                    Toast.makeText(FileEncryptorActivity.this, 
                        "Decryption error: " + e.getMessage(), 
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
        decryptButton.setEnabled(!inProgress);
        selectFileButton.setEnabled(!inProgress);
        passwordInput.setEnabled(!inProgress);
        statusText.setText(statusMessage);
    }
} 