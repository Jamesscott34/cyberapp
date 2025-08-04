package com.jdscott.cyber;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.jdscott.cyber.core.fileencryptor.FileEncryptorActivity;

/**
 * MainActivity - Entry point for the Cyber Toolkit application
 * 
 * This activity serves as the main launcher for the Cyber Toolkit app.
 * It provides navigation to different cybersecurity modules.
 * 
 * @author Cyber Toolkit Team
 * @version 1.0
 * @since 2024
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        setupModuleButtons();
    }

    /**
     * Setup click listeners for module navigation buttons
     */
    private void setupModuleButtons() {
        Button fileEncryptorButton = findViewById(R.id.file_encryptor_button);
        if (fileEncryptorButton != null) {
            fileEncryptorButton.setOnClickListener(v -> launchFileEncryptor());
        }
    }

    /**
     * Launch the File Encryptor module
     */
    private void launchFileEncryptor() {
        Intent intent = new Intent(this, FileEncryptorActivity.class);
        startActivity(intent);
    }
} 