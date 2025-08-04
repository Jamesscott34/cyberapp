package com.jdscott.cyber.core.payload;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.jdscott.cyber.R;

import java.util.ArrayList;
import java.util.List;

/**
 * PayloadActivity - Main activity for the Payload Creation module
 *
 * This activity provides various payload obfuscation and encoding techniques
 * for cybersecurity testing and research purposes.
 *
 * Features:
 * - Base64 encoding/decoding
 * - XOR encryption/decryption
 * - URL encoding/decoding
 * - Hex encoding/decoding
 * - ROT13 encoding
 * - Custom key-based obfuscation
 * - Multiple output formats
 * - OS-specific payload generation (Linux, Windows, Android)
 * - Batch processing support
 *
 * Security Notes:
 * - Use only for authorized testing and research
 * - Payloads may be detected by security systems
 * - Always follow responsible disclosure practices
 * - Some payloads may be flagged as malicious
 *
 * @author Cyber Toolkit Team
 * @version 1.0
 * @since 2024
 */
public class PayloadActivity extends AppCompatActivity {

    // UI Components
    private EditText inputText;
    private EditText keyInput;
    private Spinner operationSpinner;
    private Spinner osSpinner;
    private Spinner outputFormatSpinner;
    private Button processButton;
    private Button clearButton;
    private Button copyButton;
    private TextView outputText;
    private TextView statusText;

    // Payload processor
    private PayloadProcessor payloadProcessor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payload);

        initializeViews();
        setupClickListeners();
        initializePayloadProcessor();
    }

    /**
     * Initialize UI components
     */
    private void initializeViews() {
        inputText = findViewById(R.id.input_text);
        keyInput = findViewById(R.id.key_input);
        operationSpinner = findViewById(R.id.operation_spinner);
        osSpinner = findViewById(R.id.os_spinner);
        outputFormatSpinner = findViewById(R.id.output_format_spinner);
        processButton = findViewById(R.id.process_button);
        clearButton = findViewById(R.id.clear_button);
        copyButton = findViewById(R.id.copy_button);
        outputText = findViewById(R.id.output_text);
        statusText = findViewById(R.id.status_text);

        setupSpinners();
    }

    /**
     * Setup spinner adapters with available operations and formats
     */
    private void setupSpinners() {
        // Operations spinner
        List<String> operations = new ArrayList<>();
        operations.add("Base64 Encode");
        operations.add("Base64 Decode");
        operations.add("XOR Encrypt");
        operations.add("XOR Decrypt");
        operations.add("URL Encode");
        operations.add("URL Decode");
        operations.add("Hex Encode");
        operations.add("Hex Decode");
        operations.add("ROT13 Encode");
        operations.add("ROT13 Decode");
        operations.add("Custom Obfuscate");
        operations.add("Generate Payload");

        PayloadSpinnerAdapter operationAdapter = new PayloadSpinnerAdapter(this, operations);
        operationSpinner.setAdapter(operationAdapter);

        // OS spinner
        List<String> operatingSystems = new ArrayList<>();
        operatingSystems.add("Linux");
        operatingSystems.add("Windows");
        operatingSystems.add("Android");

        PayloadSpinnerAdapter osAdapter = new PayloadSpinnerAdapter(this, operatingSystems);
        osSpinner.setAdapter(osAdapter);

        // Output format spinner
        List<String> formats = new ArrayList<>();
        formats.add("Text Output");
        formats.add("Hex Output");
        formats.add("Base64 Output");
        formats.add("URL Encoded");
        formats.add("C Style String");
        formats.add("Python String");
        formats.add("JavaScript String");
        formats.add("Shell Script");
        formats.add("Batch File");
        formats.add("PowerShell");

        PayloadSpinnerAdapter formatAdapter = new PayloadSpinnerAdapter(this, formats);
        outputFormatSpinner.setAdapter(formatAdapter);
    }

    /**
     * Setup click listeners for buttons
     */
    private void setupClickListeners() {
        processButton.setOnClickListener(v -> processPayload());
        clearButton.setOnClickListener(v -> clearAll());
        copyButton.setOnClickListener(v -> copyToClipboard());
    }

    /**
     * Initialize the payload processor
     */
    private void initializePayloadProcessor() {
        payloadProcessor = new PayloadProcessor();
    }

    /**
     * Process the input payload based on selected operation
     */
    private void processPayload() {
        String input = inputText.getText().toString().trim();
        String key = keyInput.getText().toString().trim();
        String operation = operationSpinner.getSelectedItem().toString();
        String os = osSpinner.getSelectedItem().toString();
        String outputFormat = outputFormatSpinner.getSelectedItem().toString();

        if (TextUtils.isEmpty(input) && !operation.equals("Generate Payload")) {
            Toast.makeText(this, "Please enter input text", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            String result;
            if (operation.equals("Generate Payload")) {
                result = payloadProcessor.generatePayload(input, key, os, outputFormat);
            } else {
                result = payloadProcessor.processPayload(input, key, operation, outputFormat);
            }
            outputText.setText(result);
            statusText.setText("Payload processed successfully");
            statusText.setVisibility(View.VISIBLE);
        } catch (Exception e) {
            outputText.setText("Error: " + e.getMessage());
            statusText.setText("Processing failed");
            statusText.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Clear all input and output fields
     */
    private void clearAll() {
        inputText.setText("");
        keyInput.setText("");
        outputText.setText("");
        statusText.setVisibility(View.GONE);
        inputText.requestFocus();
    }

    /**
     * Copy the output to clipboard
     */
    private void copyToClipboard() {
        String output = outputText.getText().toString();
        if (!TextUtils.isEmpty(output)) {
            android.content.ClipboardManager clipboard = 
                (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            android.content.ClipData clip = 
                android.content.ClipData.newPlainText("Payload", output);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "No output to copy", Toast.LENGTH_SHORT).show();
        }
    }
} 