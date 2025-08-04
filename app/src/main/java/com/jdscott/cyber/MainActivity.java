package com.jdscott.cyber;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.jdscott.cyber.core.fileencryptor.FileEncryptorActivity;
import com.jdscott.cyber.core.filecracker.FileCrackerActivity;
import com.jdscott.cyber.core.filecracker.PasswordManagerActivity;
import com.jdscott.cyber.core.nmap.NmapActivity;
import com.jdscott.cyber.core.payload.PayloadActivity;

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
        
        Button fileCrackerButton = findViewById(R.id.file_cracker_button);
        if (fileCrackerButton != null) {
            fileCrackerButton.setOnClickListener(v -> launchFileCracker());
        }
        
        Button nmapButton = findViewById(R.id.nmap_button);
        if (nmapButton != null) {
            nmapButton.setOnClickListener(v -> launchNmap());
        }

        Button payloadButton = findViewById(R.id.payload_button);
        if (payloadButton != null) {
            payloadButton.setOnClickListener(v -> launchPayload());
        }

        Button passwordManagerButton = findViewById(R.id.password_manager_button);
        if (passwordManagerButton != null) {
            passwordManagerButton.setOnClickListener(v -> launchPasswordManager());
        }
    }

    /**
     * Launch the File Encryptor module
     */
    private void launchFileEncryptor() {
        Intent intent = new Intent(this, FileEncryptorActivity.class);
        startActivity(intent);
    }

    /**
     * Launch the File Cracker module
     */
    private void launchFileCracker() {
        Intent intent = new Intent(this, FileCrackerActivity.class);
        startActivity(intent);
    }

    /**
     * Launch the Nmap module
     */
    private void launchNmap() {
        Intent intent = new Intent(this, NmapActivity.class);
        startActivity(intent);
    }

    /**
     * Launch the Payload Creation module
     */
    private void launchPayload() {
        Intent intent = new Intent(this, PayloadActivity.class);
        startActivity(intent);
    }

    /**
     * Launch the Password Manager module
     */
    private void launchPasswordManager() {
        Intent intent = new Intent(this, PasswordManagerActivity.class);
        startActivity(intent);
    }
} 