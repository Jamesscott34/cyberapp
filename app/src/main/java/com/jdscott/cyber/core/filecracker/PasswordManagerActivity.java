package com.jdscott.cyber.core.filecracker;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.jdscott.cyber.R;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * PasswordManagerActivity - Password file management interface
 *
 * This activity allows users to view, edit, and manage their password files
 * in the passwords folder. Users can create new files, add passwords,
 * view existing passwords, and delete files.
 *
 * Features:
 * - View all password files in the passwords folder
 * - Create new password files
 * - Add passwords to existing files
 * - View passwords in a file
 * - Delete password files
 * - Edit password files
 *
 * @author Cyber Toolkit Team
 * @version 1.0
 * @since 2024
 */
public class PasswordManagerActivity extends AppCompatActivity {

    private ListView fileListView;
    private Button createFileButton;
    private Button refreshButton;
    private TextView statusText;
    
    private List<String> passwordFiles;
    private ArrayAdapter<String> fileAdapter;
    private static final String PASSWORDS_FOLDER = "passwords";

    // Permission launcher for storage access
    private final ActivityResultLauncher<String> permissionLauncher = registerForActivityResult(
        new ActivityResultContracts.RequestPermission(),
        isGranted -> {
            if (isGranted) {
                loadPasswordFiles();
            } else {
                Toast.makeText(this, "Storage permission required to access password files", Toast.LENGTH_LONG).show();
            }
        }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_password_manager);

        initializeViews();
        checkPermissionAndLoadFiles();
    }

    /**
     * Initialize UI components
     */
    private void initializeViews() {
        fileListView = findViewById(R.id.file_list_view);
        createFileButton = findViewById(R.id.create_file_button);
        refreshButton = findViewById(R.id.refresh_button);
        statusText = findViewById(R.id.status_text);

        createFileButton.setOnClickListener(v -> showCreateFileDialog());
        refreshButton.setOnClickListener(v -> loadPasswordFiles());
        
        fileListView.setOnItemClickListener((parent, view, position, id) -> {
            String fileName = passwordFiles.get(position);
            showFileOptionsDialog(fileName);
        });
    }

    /**
     * Check storage permission before loading files
     */
    private void checkPermissionAndLoadFiles() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) 
            != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
        } else {
            loadPasswordFiles();
        }
    }

    /**
     * Load password files from the passwords folder
     */
    private void loadPasswordFiles() {
        passwordFiles = new ArrayList<>();
        
        try {
            File passwordsDir = new File(getFilesDir(), PASSWORDS_FOLDER);
            if (passwordsDir.exists() && passwordsDir.isDirectory()) {
                File[] files = passwordsDir.listFiles();
                if (files != null) {
                    for (File file : files) {
                        if (file.isFile() && file.canRead()) {
                            passwordFiles.add(file.getName());
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e("PasswordManager", "Error loading files: " + e.getMessage());
        }

        if (passwordFiles.isEmpty()) {
            statusText.setText("No password files found. Create one to get started!");
        } else {
            statusText.setText("Found " + passwordFiles.size() + " password file(s)");
        }

        fileAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, passwordFiles);
        fileListView.setAdapter(fileAdapter);
    }

    /**
     * Show dialog to create a new password file
     */
    private void showCreateFileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Create Password File");
        builder.setMessage("Enter a name for your password file:");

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
     * Create a new password file
     */
    private void createPasswordFile(String fileName) {
        try {
            File passwordsDir = new File(getFilesDir(), PASSWORDS_FOLDER);
            if (!passwordsDir.exists()) {
                passwordsDir.mkdirs();
            }

            File passwordFile = new File(passwordsDir, fileName);
            if (passwordFile.createNewFile()) {
                Toast.makeText(this, "Password file created: " + fileName, Toast.LENGTH_SHORT).show();
                loadPasswordFiles();
            } else {
                Toast.makeText(this, "File already exists", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            Toast.makeText(this, "Error creating file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Show options dialog for a selected file
     */
    private void showFileOptionsDialog(String fileName) {
        String[] options = {"View Passwords", "Add Password", "Delete File"};
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("File: " + fileName);
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0:
                    viewPasswords(fileName);
                    break;
                case 1:
                    addPassword(fileName);
                    break;
                case 2:
                    deletePasswordFile(fileName);
                    break;
            }
        });
        builder.show();
    }

    /**
     * View passwords in a file
     */
    private void viewPasswords(String fileName) {
        try {
            File passwordsDir = new File(getFilesDir(), PASSWORDS_FOLDER);
            File passwordFile = new File(passwordsDir, fileName);
            
            if (!passwordFile.exists()) {
                Toast.makeText(this, "File not found", Toast.LENGTH_SHORT).show();
                return;
            }

            List<String> passwords = new ArrayList<>();
            BufferedReader reader = new BufferedReader(new FileReader(passwordFile));
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    passwords.add(line.trim());
                }
            }
            reader.close();

            if (passwords.isEmpty()) {
                Toast.makeText(this, "File is empty", Toast.LENGTH_SHORT).show();
                return;
            }

            showPasswordsDialog(fileName, passwords);
            
        } catch (IOException e) {
            Toast.makeText(this, "Error reading file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Show passwords in a dialog
     */
    private void showPasswordsDialog(String fileName, List<String> passwords) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Passwords in " + fileName);
        
        StringBuilder content = new StringBuilder();
        content.append("Total passwords: ").append(passwords.size()).append("\n\n");
        
        for (int i = 0; i < Math.min(passwords.size(), 50); i++) {
            content.append(passwords.get(i)).append("\n");
        }
        
        if (passwords.size() > 50) {
            content.append("\n... and ").append(passwords.size() - 50).append(" more");
        }
        
        builder.setMessage(content.toString());
        builder.setPositiveButton("OK", null);
        builder.show();
    }

    /**
     * Add a password to a file
     */
    private void addPassword(String fileName) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Password to " + fileName);
        builder.setMessage("Enter a password to add:");

        final EditText input = new EditText(this);
        input.setHint("Enter password");
        builder.setView(input);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String password = input.getText().toString().trim();
            if (!password.isEmpty()) {
                addPasswordToFile(fileName, password);
            } else {
                Toast.makeText(this, "Please enter a password", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    /**
     * Add password to a specific file
     */
    private void addPasswordToFile(String fileName, String password) {
        try {
            File passwordsDir = new File(getFilesDir(), PASSWORDS_FOLDER);
            File passwordFile = new File(passwordsDir, fileName);
            
            if (passwordFile.exists()) {
                FileWriter writer = new FileWriter(passwordFile, true);
                writer.write(password + "\n");
                writer.close();
                
                Toast.makeText(this, "Password added to " + fileName, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "File not found", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            Toast.makeText(this, "Error adding password: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Delete a password file
     */
    private void deletePasswordFile(String fileName) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete File");
        builder.setMessage("Are you sure you want to delete " + fileName + "?");
        
        builder.setPositiveButton("Delete", (dialog, which) -> {
            try {
                File passwordsDir = new File(getFilesDir(), PASSWORDS_FOLDER);
                File passwordFile = new File(passwordsDir, fileName);
                
                if (passwordFile.delete()) {
                    Toast.makeText(this, "File deleted: " + fileName, Toast.LENGTH_SHORT).show();
                    loadPasswordFiles();
                } else {
                    Toast.makeText(this, "Error deleting file", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Error deleting file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
} 