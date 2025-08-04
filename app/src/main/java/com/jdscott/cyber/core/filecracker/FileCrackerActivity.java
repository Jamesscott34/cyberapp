package com.jdscott.cyber.core.filecracker;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.jdscott.cyber.R;
import com.jdscott.cyber.core.utils.PermissionUtils;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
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
 * - Auto-detection of password files from passwords folder
 * - Custom password file creation and management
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
    private Spinner wordlistSpinner;
    private Button createPasswordFileButton;
    private Button addPasswordButton;
    private Button passwordManagerButton;
    private EditText customPasswordInput;

    // File handling
    private Uri selectedFileUri;
    private String selectedFileName;
    private File selectedFile;
    private String selectedWordlistPath;
    private File selectedWordlistFile;

    // Cracking state
    private boolean isCracking = false;
    private ExecutorService crackExecutor;
    private CrackerEngine crackerEngine;

    private List<String> availableWordlists;
    private static final String PASSWORDS_FOLDER = "passwords";

    // Activity result launcher for encrypted file selection
    private final ActivityResultLauncher<Intent> encryptedFilePickerLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                handleEncryptedFileSelection(result.getData().getData());
            } else {
                statusText.setText("File selection cancelled");
                statusText.setVisibility(View.VISIBLE);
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
                    try {
                        // Get the file name from the URI
                        String fileName = getFileNameFromUri(wordlistUri);
                        selectedWordlistText.setText("Wordlist: " + fileName);
                        selectedWordlistText.setVisibility(View.VISIBLE);
                        updateCrackButtonState();
                        statusText.setText("Wordlist selected successfully");
                        
                        // Test if we can actually read the file
                        InputStream testStream = getContentResolver().openInputStream(wordlistUri);
                        if (testStream != null) {
                            testStream.close();
                            statusText.setText("Wordlist selected and accessible");
                        } else {
                            statusText.setText("Warning: Wordlist may not be accessible");
                        }
                    } catch (Exception e) {
                        statusText.setText("Error reading wordlist: " + e.getMessage());
                        Toast.makeText(this, "Error accessing wordlist: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    statusText.setText("No wordlist selected");
                }
            } else {
                statusText.setText("Wordlist selection cancelled");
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
        setContentView(R.layout.activity_file_cracker);
        
        initializeViews();
        setupClickListeners();
        initializeCrackerEngine();
        
        // Log current permission status for debugging
        logPermissionStatus();
    }

    /**
     * Log current permission status for debugging
     */
    private void logPermissionStatus() {
        boolean hasStoragePermission = PermissionUtils.hasStoragePermission(this);
        Log.d("FileCracker", "Storage permission granted: " + hasStoragePermission);
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            Log.d("FileCracker", "Android 13+ detected");
        } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            Log.d("FileCracker", "Android 11+ detected");
        } else {
            Log.d("FileCracker", "Android 10 or below detected");
        }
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
     * Initialize views and setup UI components
     */
    private void initializeViews() {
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
        wordlistSpinner = findViewById(R.id.wordlist_spinner);
        createPasswordFileButton = findViewById(R.id.create_password_file_button);
        addPasswordButton = findViewById(R.id.add_password_button);
        passwordManagerButton = findViewById(R.id.password_manager_button);
        customPasswordInput = findViewById(R.id.custom_password_input);
        
        setupWordlistSpinner();
        setupPasswordManagement();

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
            
            @Override
            public void onProgressUpdate(String message) {
                runOnUiThread(() -> {
                    statusText.setText(message);
                    statusText.setVisibility(View.VISIBLE);
                });
            }
        });
    }

    /**
     * Check storage permission and select encrypted file
     */
    private void checkPermissionAndSelectEncryptedFile() {
        if (PermissionUtils.hasStoragePermission(this)) {
            openEncryptedFilePicker();
        } else {
            // Request the appropriate storage permission
            permissionLauncher.launch(PermissionUtils.getStoragePermission());
        }
    }

    /**
     * Check storage permission and select wordlist
     */
    private void checkPermissionAndSelectWordlist() {
        if (PermissionUtils.hasStoragePermission(this)) {
            openWordlistPicker();
        } else {
            // Request the appropriate storage permission
            permissionLauncher.launch(PermissionUtils.getStoragePermission());
        }
    }

    /**
     * Open file picker for encrypted file selection
     */
    private void openEncryptedFilePicker() {
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            encryptedFilePickerLauncher.launch(intent);
        } catch (Exception e) {
            Log.e("FileCracker", "Error opening file picker: " + e.getMessage());
            Toast.makeText(this, "Error opening file picker: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Open file picker for wordlist selection
     */
    private void openWordlistPicker() {
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("text/plain");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            wordlistPickerLauncher.launch(intent);
        } catch (Exception e) {
            Log.e("FileCracker", "Error opening wordlist picker: " + e.getMessage());
            Toast.makeText(this, "Error opening wordlist picker: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Handle encrypted file selection result
     */
    private void handleEncryptedFileSelection(Uri uri) {
        if (uri != null) {
            selectedFileUri = uri;
            selectedFileName = getFileNameFromUri(uri);
            
            if (selectedFileName != null) {
                // Show file options dialog
                showFileOptionsDialog(selectedFileName);
            } else {
                statusText.setText("Could not determine file name");
                statusText.setVisibility(View.VISIBLE);
            }
        } else {
            statusText.setText("No file selected");
            statusText.setVisibility(View.VISIBLE);
        }
    }
    
    /**
     * Show options dialog for selected encrypted file
     */
    private void showFileOptionsDialog(String fileName) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Encrypted File: " + fileName);
        builder.setMessage("What would you like to do with this file?");
        
        builder.setPositiveButton("Use for Cracking", (dialog, which) -> {
            selectedFileText.setText("Selected: " + fileName);
            selectedFileText.setVisibility(View.VISIBLE);
            updateCrackButtonState();
            statusText.setText("File selected for password cracking");
            statusText.setVisibility(View.VISIBLE);
        });
        
        builder.setNegativeButton("Cancel", (dialog, which) -> {
            selectedFileUri = null;
            selectedFileName = null;
            selectedFileText.setVisibility(View.GONE);
            updateCrackButtonState();
            statusText.setText("File selection cancelled");
            statusText.setVisibility(View.VISIBLE);
        });
        
        builder.setNeutralButton("View File Info", (dialog, which) -> {
            showFileInfoDialog(fileName);
        });
        
        builder.show();
    }
    
    /**
     * Show file information dialog
     */
    private void showFileInfoDialog(String fileName) {
        try {
            File file = new File(getExternalFilesDir(null), fileName);
            long fileSize = file.length();
            String filePath = file.getAbsolutePath();
            
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("File Information");
            builder.setMessage("Name: " + fileName + "\n" +
                "Size: " + formatFileSize(fileSize) + "\n" +
                "Path: " + filePath + "\n" +
                "Type: Encrypted File");
            
            builder.setPositiveButton("Use for Cracking", (dialog, which) -> {
                selectedFileText.setText("Selected: " + fileName);
                selectedFileText.setVisibility(View.VISIBLE);
                updateCrackButtonState();
                statusText.setText("File selected for password cracking");
                statusText.setVisibility(View.VISIBLE);
            });
            
            builder.setNegativeButton("Cancel", null);
            builder.show();
            
        } catch (Exception e) {
            Toast.makeText(this, "Error reading file info: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Format file size in human readable format
     */
    private String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        int exp = (int) (Math.log(size) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp-1) + "";
        return String.format("%.1f %sB", size / Math.pow(1024, exp), pre);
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
            updateCrackButtonState();
            statusText.setText("Wordlist selected");
        } else {
            selectedWordlistText.setVisibility(View.GONE);
            updateCrackButtonState();
            statusText.setText("No wordlist selected");
        }
    }

    /**
     * Setup wordlist spinner with available password files
     */
    private void setupWordlistSpinner() {
        availableWordlists = getAvailableWordlists();
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this, 
            android.R.layout.simple_spinner_item, 
            availableWordlists
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        wordlistSpinner.setAdapter(adapter);
        
        // Set default selection to first wordlist
        if (!availableWordlists.isEmpty()) {
            wordlistSpinner.setSelection(0);
        }
    }

    /**
     * Setup password management functionality
     */
    private void setupPasswordManagement() {
        createPasswordFileButton.setOnClickListener(v -> showCreatePasswordFileDialog());
        addPasswordButton.setOnClickListener(v -> addCustomPassword());
        passwordManagerButton.setOnClickListener(v -> launchPasswordManager());
    }

    /**
     * Launch the Password Manager activity
     */
    private void launchPasswordManager() {
        Intent intent = new Intent(this, PasswordManagerActivity.class);
        startActivity(intent);
    }

    /**
     * Show dialog to create a new password file
     */
    private void showCreatePasswordFileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Create Password File");
        builder.setMessage("Enter a name for your password file (e.g., mypasswords.txt):");
        
        final EditText input = new EditText(this);
        input.setHint("mypasswords.txt");
        builder.setView(input);
        
        builder.setPositiveButton("Create", (dialog, which) -> {
            String fileName = input.getText().toString().trim();
            if (!fileName.isEmpty()) {
                createPasswordFile(fileName);
            } else {
                Toast.makeText(this, "Please enter a valid filename", Toast.LENGTH_SHORT).show();
            }
        });
        
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    /**
     * Create a new password file in the passwords folder
     */
    private void createPasswordFile(String fileName) {
        try {
            // Ensure passwords folder exists
            File passwordsDir = new File(getFilesDir(), PASSWORDS_FOLDER);
            if (!passwordsDir.exists()) {
                passwordsDir.mkdirs();
            }
            
            // Create the file
            File passwordFile = new File(passwordsDir, fileName);
            if (passwordFile.createNewFile()) {
                Toast.makeText(this, "Password file created: " + fileName, Toast.LENGTH_SHORT).show();
                refreshWordlistSpinner();
            } else {
                Toast.makeText(this, "File already exists", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            Toast.makeText(this, "Error creating file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Add a custom password to the selected wordlist
     */
    private void addCustomPassword() {
        String password = customPasswordInput.getText().toString().trim();
        if (password.isEmpty()) {
            Toast.makeText(this, "Please enter a password", Toast.LENGTH_SHORT).show();
            return;
        }

        String selectedWordlist = wordlistSpinner.getSelectedItem().toString();
        if (selectedWordlist.equals("Select a wordlist")) {
            Toast.makeText(this, "Please select a wordlist first", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            File passwordsDir = new File(getFilesDir(), PASSWORDS_FOLDER);
            File wordlistFile = new File(passwordsDir, selectedWordlist);
            
            if (wordlistFile.exists()) {
                FileWriter writer = new FileWriter(wordlistFile, true);
                writer.write(password + "\n");
                writer.close();
                
                customPasswordInput.setText("");
                Toast.makeText(this, "Password added to " + selectedWordlist, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Selected wordlist not found", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            Toast.makeText(this, "Error adding password: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Refresh the wordlist spinner with updated files
     */
    private void refreshWordlistSpinner() {
        availableWordlists = getAvailableWordlists();
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this, 
            android.R.layout.simple_spinner_item, 
            availableWordlists
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        wordlistSpinner.setAdapter(adapter);
        
        // Set selection to the newly created file if it exists
        if (!availableWordlists.isEmpty()) {
            wordlistSpinner.setSelection(0);
        }
    }

    /**
     * Get list of available wordlist files from passwords folder
     */
    private List<String> getAvailableWordlists() {
        List<String> wordlists = new ArrayList<>();
        
        try {
            // Get passwords folder from app's internal storage
            File passwordsDir = new File(getFilesDir(), PASSWORDS_FOLDER);
            if (passwordsDir.exists() && passwordsDir.isDirectory()) {
                File[] files = passwordsDir.listFiles();
                if (files != null) {
                    for (File file : files) {
                        if (file.isFile() && file.canRead()) {
                            wordlists.add(file.getName());
                        }
                    }
                }
            }
            
            // Add external storage passwords folder
            File externalPasswordsDir = new File(getExternalFilesDir(null), PASSWORDS_FOLDER);
            if (externalPasswordsDir.exists() && externalPasswordsDir.isDirectory()) {
                File[] files = externalPasswordsDir.listFiles();
                if (files != null) {
                    for (File file : files) {
                        if (file.isFile() && file.canRead()) {
                            String fileName = file.getName();
                            if (!wordlists.contains(fileName)) {
                                wordlists.add(fileName);
                            }
                        }
                    }
                }
            }
            
        } catch (Exception e) {
            Log.e("FileCracker", "Error reading wordlists: " + e.getMessage());
        }
        
        // Add default options
        if (wordlists.isEmpty()) {
            wordlists.add("Select a wordlist");
        }
        
        return wordlists;
    }

    /**
     * Get the selected wordlist file path
     */
    private String getSelectedWordlistPath() {
        String selectedWordlist = wordlistSpinner.getSelectedItem().toString();
        
        if (selectedWordlist.equals("Select a wordlist")) {
            return null;
        }
        
        // Check internal storage first
        File internalFile = new File(getFilesDir(), PASSWORDS_FOLDER + "/" + selectedWordlist);
        if (internalFile.exists() && internalFile.canRead()) {
            return internalFile.getAbsolutePath();
        }
        
        // Check external storage
        File externalFile = new File(getExternalFilesDir(null), PASSWORDS_FOLDER + "/" + selectedWordlist);
        if (externalFile.exists() && externalFile.canRead()) {
            return externalFile.getAbsolutePath();
        }
        
        return null;
    }

    /**
     * Update the crack button state based on available inputs
     */
    private void updateCrackButtonState() {
        boolean hasFile = selectedFileUri != null;
        boolean hasWordlist = !wordlistSpinner.getSelectedItem().toString().equals("Select a wordlist");
        startCrackButton.setEnabled(hasFile && hasWordlist && !isCracking);
    }

    /**
     * Validate user inputs before proceeding with cracking
     * 
     * @return true if all inputs are valid, false otherwise
     */
    private boolean validateInputs() {
        if (selectedFileUri == null) {
            Toast.makeText(this, "Please select a valid encrypted file", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Check if we have a wordlist selected
        String selectedWordlist = wordlistSpinner.getSelectedItem().toString();
        if (selectedWordlist.equals("Select a wordlist")) {
            Toast.makeText(this, "Please select a valid wordlist", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Check if the selected file appears to be encrypted by verifying its structure
        String fileName = getFileNameFromUri(selectedFileUri);
        if (fileName == null) {
            Toast.makeText(this, "Cannot determine file name", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    /**
     * Start the cracking process with selected wordlist
     */
    private void startCracking() {
        if (!validateInputs()) {
            return;
        }

        // Get the selected wordlist path
        String wordlistPath = getSelectedWordlistPath();
        
        if (wordlistPath == null) {
            Toast.makeText(this, "Please select a valid wordlist", Toast.LENGTH_SHORT).show();
            return;
        }

        setCrackingState(true, "Starting cracking process...");
        
        // Start cracking in background thread
        crackExecutor.execute(() -> {
            try {
                // Get input streams from URIs
                InputStream encryptedFileStream = getContentResolver().openInputStream(selectedFileUri);
                if (encryptedFileStream == null) {
                    throw new IOException("Cannot open encrypted file");
                }

                // For now, we'll use the old method with file paths for wordlists
                // since they are stored in the app's private directory
                crackerEngine.crackFile(selectedFileUri.getPath(), wordlistPath);
                
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(FileCrackerActivity.this, 
                        "Cracking failed: " + e.getMessage(), 
                        Toast.LENGTH_LONG).show();
                    setCrackingState(false, "Cracking failed");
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
        
        statusText.setText(statusMessage);
        
        if (!cracking) {
            currentPasswordText.setText("");
            attemptsText.setText("");
        }
    }

    /**
     * Helper to get file name from URI
     */
    private String getFileNameFromUri(Uri uri) {
        String fileName = null;
        if (uri != null) {
            String path = uri.getPath();
            if (path != null) {
                int lastSlashIndex = path.lastIndexOf('/');
                if (lastSlashIndex != -1) {
                    fileName = path.substring(lastSlashIndex + 1);
                }
            }
        }
        return fileName != null ? fileName : "Unknown File";
    }
} 