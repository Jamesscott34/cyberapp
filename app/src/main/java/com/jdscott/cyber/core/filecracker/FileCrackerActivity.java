package com.jdscott.cyber.core.filecracker;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * FileCrackerActivity - Main activity for the File Cracker module
 * 
 * This activity provides a user interface for performing dictionary attacks
 * on encrypted files. It supports both single file cracking and batch processing
 * with customizable wordlists and attack strategies.
 * 
 * Features:
 * - Dictionary attack on encrypted files
 * - Custom wordlist support
 * - Progress tracking and statistics
 * - Multiple attack modes (brute force, dictionary, hybrid)
 * - Real-time password attempts display
 * - Export results functionality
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
public class FileCrackerActivity extends AppCompatActivity {

    // UI Components
    private EditText wordlistPathInput;
    private Button selectEncryptedFileButton;
    private Button selectWordlistButton;
    private Button startCrackButton;
    private Button stopCrackButton;
    private TextView selectedFileText;
    private TextView selectedWordlistText;
    private TextView statusText;
    private TextView attemptsText;
    private TextView currentPasswordText;
    private ProgressBar progressBar;

    // File handling
    private Uri selectedFileUri;
    private String selectedFilePath;
    private File selectedFile;
    private String selectedWordlistPath;
    private File selectedWordlistFile;

    // Cracking state
    private boolean isCracking = false;
    private ExecutorService crackExecutor;
    private CrackerEngine crackerEngine;

    // Activity result launcher for file selection
    private final ActivityResultLauncher<Intent> encryptedFilePickerLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                selectedFileUri = result.getData().getData();
                if (selectedFileUri != null) {
                    selectedFilePath = selectedFileUri.getPath();
                    selectedFile = new File(selectedFilePath);
                    updateEncryptedFileUI();
                }
            }
        }
    );

    // Activity result launcher for wordlist selection
    private final ActivityResultLauncher<Intent> wordlistPickerLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                Uri wordlistUri = result.getData().getData();
                if (wordlistUri != null) {
                    selectedWordlistPath = wordlistUri.getPath();
                    selectedWordlistFile = new File(selectedWordlistPath);
                    updateWordlistUI();
                }
            }
        }
    );

    // Permission launcher for storage access
    private final ActivityResultLauncher<String> permissionLauncher = registerForActivityResult(
        new ActivityResultContracts.RequestPermission(),
        isGranted -> {
            if (isGranted) {
                // Permission granted, but we need to know which picker to open
                // This will be handled by the specific button that triggered the permission request
            } else {
                Toast.makeText(this, "Storage permission required to select files", Toast.LENGTH_LONG).show();
            }
        }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.filecracker_activity_file_cracker);
        
        initializeViews();
        setupClickListeners();
        initializeCrackerEngine();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopCracking();
        if (crackExecutor != null && !crackExecutor.isShutdown()) {
            crackExecutor.shutdown();
        }
    }

    /**
     * Initialize all UI components and set initial states
     */
    private void initializeViews() {
        wordlistPathInput = findViewById(R.id.wordlist_path_input);
        selectEncryptedFileButton = findViewById(R.id.select_encrypted_file_button);
        selectWordlistButton = findViewById(R.id.select_wordlist_button);
        startCrackButton = findViewById(R.id.start_crack_button);
        stopCrackButton = findViewById(R.id.stop_crack_button);
        selectedFileText = findViewById(R.id.selected_file_text);
        selectedWordlistText = findViewById(R.id.selected_wordlist_text);
        statusText = findViewById(R.id.status_text);
        attemptsText = findViewById(R.id.attempts_text);
        currentPasswordText = findViewById(R.id.current_password_text);
        progressBar = findViewById(R.id.progress_bar);

        // Set initial button states
        startCrackButton.setEnabled(false);
        stopCrackButton.setEnabled(false);
        progressBar.setVisibility(View.GONE);
        currentPasswordText.setVisibility(View.GONE);
    }

    /**
     * Setup click listeners for all interactive elements
     */
    private void setupClickListeners() {
        selectEncryptedFileButton.setOnClickListener(v -> checkPermissionAndSelectEncryptedFile());
        selectWordlistButton.setOnClickListener(v -> checkPermissionAndSelectWordlist());
        
        startCrackButton.setOnClickListener(v -> {
            if (validateInputs()) {
                startCracking();
            }
        });
        
        stopCrackButton.setOnClickListener(v -> stopCracking());
    }

    /**
     * Initialize the cracker engine with callbacks
     */
    private void initializeCrackerEngine() {
        crackerEngine = new CrackerEngine();
        crackerEngine.setProgressCallback(new CrackerEngine.ProgressCallback() {
            @Override
            public void onAttempt(String password, int attemptCount) {
                runOnUiThread(() -> {
                    currentPasswordText.setText("Trying: " + password);
                    attemptsText.setText("Attempts: " + attemptCount);
                });
            }

            @Override
            public void onSuccess(String password, int attemptCount) {
                runOnUiThread(() -> {
                    setCrackingState(false, "Password found: " + password);
                    Toast.makeText(FileCrackerActivity.this, 
                        "Password cracked in " + attemptCount + " attempts!", 
                        Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onFailure(int totalAttempts) {
                runOnUiThread(() -> {
                    setCrackingState(false, "Password not found after " + totalAttempts + " attempts");
                    Toast.makeText(FileCrackerActivity.this, 
                        "Password not found in wordlist", 
                        Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    setCrackingState(false, "Error: " + error);
                    Toast.makeText(FileCrackerActivity.this, 
                        "Cracking error: " + error, 
                        Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    /**
     * Check storage permission and open encrypted file picker if granted
     */
    private void checkPermissionAndSelectEncryptedFile() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) 
                != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
        } else {
            openEncryptedFilePicker();
        }
    }

    /**
     * Check storage permission and open wordlist picker if granted
     */
    private void checkPermissionAndSelectWordlist() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) 
                != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
        } else {
            openWordlistPicker();
        }
    }

    /**
     * Open system file picker for encrypted file selection
     */
    private void openEncryptedFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        encryptedFilePickerLauncher.launch(Intent.createChooser(intent, "Select encrypted file"));
    }

    /**
     * Open system file picker for wordlist selection
     */
    private void openWordlistPicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("text/plain");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        wordlistPickerLauncher.launch(Intent.createChooser(intent, "Select wordlist file"));
    }

    /**
     * Update UI to show selected encrypted file information
     */
    private void updateEncryptedFileUI() {
        if (selectedFile != null && selectedFile.exists()) {
            selectedFileText.setText("Selected: " + selectedFile.getName());
            selectedFileText.setVisibility(View.VISIBLE);
            updateCrackButtonState();
            statusText.setText("Encrypted file selected");
        } else {
            selectedFileText.setVisibility(View.GONE);
            updateCrackButtonState();
            statusText.setText("No encrypted file selected");
        }
    }

    /**
     * Update UI to show selected wordlist information
     */
    private void updateWordlistUI() {
        if (selectedWordlistFile != null && selectedWordlistFile.exists()) {
            selectedWordlistText.setText("Wordlist: " + selectedWordlistFile.getName());
            selectedWordlistText.setVisibility(View.VISIBLE);
            wordlistPathInput.setText(selectedWordlistPath);
            updateCrackButtonState();
            statusText.setText("Wordlist selected");
        } else {
            selectedWordlistText.setVisibility(View.GONE);
            updateCrackButtonState();
            statusText.setText("No wordlist selected");
        }
    }

    /**
     * Update the crack button state based on available inputs
     */
    private void updateCrackButtonState() {
        boolean hasFile = selectedFile != null && selectedFile.exists();
        boolean hasWordlist = selectedWordlistFile != null && selectedWordlistFile.exists();
        startCrackButton.setEnabled(hasFile && hasWordlist && !isCracking);
    }

    /**
     * Validate user inputs before proceeding with cracking
     * 
     * @return true if all inputs are valid, false otherwise
     */
    private boolean validateInputs() {
        if (selectedFile == null || !selectedFile.exists()) {
            Toast.makeText(this, "Please select a valid encrypted file", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (selectedWordlistFile == null || !selectedWordlistFile.exists()) {
            Toast.makeText(this, "Please select a valid wordlist file", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Check if the selected file appears to be encrypted
        if (!selectedFile.getName().endsWith(".encrypted")) {
            Toast.makeText(this, "Selected file does not appear to be encrypted", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    /**
     * Start the cracking process
     */
    private void startCracking() {
        if (isCracking) {
            return;
        }

        setCrackingState(true, "Starting dictionary attack...");
        
        // Initialize executor for background processing
        crackExecutor = Executors.newSingleThreadExecutor();
        
        crackExecutor.execute(() -> {
            try {
                crackerEngine.crackFile(
                    selectedFile.getAbsolutePath(),
                    selectedWordlistFile.getAbsolutePath()
                );
            } catch (Exception e) {
                runOnUiThread(() -> {
                    setCrackingState(false, "Cracking failed: " + e.getMessage());
                    Toast.makeText(FileCrackerActivity.this, 
                        "Cracking error: " + e.getMessage(), 
                        Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    /**
     * Stop the cracking process
     */
    private void stopCracking() {
        if (!isCracking) {
            return;
        }

        if (crackerEngine != null) {
            crackerEngine.stopCracking();
        }

        if (crackExecutor != null && !crackExecutor.isShutdown()) {
            crackExecutor.shutdownNow();
        }

        setCrackingState(false, "Cracking stopped by user");
    }

    /**
     * Update UI to show cracking state
     * 
     * @param cracking true if cracking is in progress, false otherwise
     * @param statusMessage message to display in status text
     */
    private void setCrackingState(boolean cracking, String statusMessage) {
        isCracking = cracking;
        
        progressBar.setVisibility(cracking ? View.VISIBLE : View.GONE);
        currentPasswordText.setVisibility(cracking ? View.VISIBLE : View.GONE);
        
        startCrackButton.setEnabled(!cracking);
        stopCrackButton.setEnabled(cracking);
        selectEncryptedFileButton.setEnabled(!cracking);
        selectWordlistButton.setEnabled(!cracking);
        wordlistPathInput.setEnabled(!cracking);
        
        statusText.setText(statusMessage);
        
        if (!cracking) {
            currentPasswordText.setText("");
            attemptsText.setText("");
        }
    }
} 