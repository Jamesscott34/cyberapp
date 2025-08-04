package com.jdscott.cyber.core.nmap;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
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
import androidx.core.content.ContextCompat;

import com.jdscott.cyber.R;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * NmapActivity - Main activity for the Nmap Network Scanner module
 *
 * This activity provides a user interface for performing network scans
 * using Nmap-style functionality. It supports IP address input, subnet scanning,
 * and port scanning with customizable options.
 *
 * Features:
 * - IP address and subnet scanning
 * - Port scanning and banner grabbing
 * - Service detection and OS fingerprinting
 * - Scan result export and reporting
 * - Real-time scan progress
 * - Multiple scan types (ping, port, service)
 *
 * Security Notes:
 * - Only scan networks you own or have permission to test
 * - Network scanning may be detected by security systems
 * - Some networks may block scanning activities
 * - Always follow responsible disclosure practices
 *
 * @author Cyber Toolkit Team
 * @version 1.0
 * @since 2024
 */
public class NmapActivity extends AppCompatActivity {

    // UI Components
    private EditText targetInput;
    private Button scanButton;
    private Button stopButton;
    private ProgressBar progressBar;
    private TextView statusText;
    private TextView resultsText;
    private TextView scanOptionsText;

    // Scan state
    private boolean isScanning = false;
    private ExecutorService scanExecutor;
    private NmapScanner nmapScanner;

    // Activity result launcher for file selection
    private ActivityResultLauncher<String> permissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nmap);

        initializeViews();
        setupClickListeners();
        initializeScanner();
        setupPermissionLauncher();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (scanExecutor != null && !scanExecutor.isShutdown()) {
            scanExecutor.shutdown();
        }
        if (nmapScanner != null) {
            nmapScanner.stopScan();
        }
    }

    /**
     * Initialize all UI components and set initial states
     */
    private void initializeViews() {
        targetInput = findViewById(R.id.target_input);
        scanButton = findViewById(R.id.scan_button);
        stopButton = findViewById(R.id.stop_button);
        progressBar = findViewById(R.id.progress_bar);
        statusText = findViewById(R.id.status_text);
        resultsText = findViewById(R.id.results_text);
        scanOptionsText = findViewById(R.id.scan_options_text);

        // Set initial button states
        scanButton.setEnabled(true);
        stopButton.setEnabled(false);
        progressBar.setVisibility(View.GONE);
        resultsText.setVisibility(View.GONE);
    }

    /**
     * Setup click listeners for buttons
     */
    private void setupClickListeners() {
        scanButton.setOnClickListener(v -> startScan());
        stopButton.setOnClickListener(v -> stopScan());
    }

    /**
     * Initialize the Nmap scanner
     */
    private void initializeScanner() {
        nmapScanner = new NmapScanner();
        nmapScanner.setProgressCallback(new NmapScanner.ProgressCallback() {
            @Override
            public void onProgress(String message, int progress) {
                runOnUiThread(() -> {
                    statusText.setText(message);
                    if (progress >= 0) {
                        progressBar.setProgress(progress);
                    }
                });
            }

            @Override
            public void onComplete(String results) {
                runOnUiThread(() -> {
                    setScanningState(false);
                    resultsText.setText(results);
                    resultsText.setVisibility(View.VISIBLE);
                    Toast.makeText(NmapActivity.this, "Scan completed", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    setScanningState(false);
                    Toast.makeText(NmapActivity.this, "Scan failed: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    /**
     * Setup permission launcher for network access
     */
    private void setupPermissionLauncher() {
        permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    performScan();
                } else {
                    Toast.makeText(this, "Network permission required for scanning", Toast.LENGTH_LONG).show();
                }
            }
        );
    }

    /**
     * Start the network scan
     */
    private void startScan() {
        if (isScanning) {
            return;
        }

        String target = targetInput.getText().toString().trim();
        if (target.isEmpty()) {
            Toast.makeText(this, "Please enter a target IP address or subnet", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!validateTarget(target)) {
            Toast.makeText(this, "Invalid IP address or subnet format", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check network permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.INTERNET) 
            != PackageManager.PERMISSION_GRANTED) {
            showNetworkPermissionExplanationDialog();
            return;
        }

        setScanningState(true);
        performScan();
    }

    /**
     * Perform the actual network scan
     */
    private void performScan() {
        String target = targetInput.getText().toString().trim();
        
        // Initialize executor for background processing
        scanExecutor = Executors.newSingleThreadExecutor();
        
        scanExecutor.execute(() -> {
            try {
                nmapScanner.scanNetwork(target);
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(NmapActivity.this, 
                        "Scan failed: " + e.getMessage(), 
                        Toast.LENGTH_LONG).show();
                    setScanningState(false);
                });
            }
        });
    }

    /**
     * Stop the current scan
     */
    private void stopScan() {
        if (nmapScanner != null) {
            nmapScanner.stopScan();
        }
        setScanningState(false);
        Toast.makeText(this, "Scan stopped", Toast.LENGTH_SHORT).show();
    }

    /**
     * Show network permission explanation dialog before requesting permission
     */
    private void showNetworkPermissionExplanationDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Network Permission Required")
            .setMessage("This app needs network access to perform network scanning operations. " +
                       "This permission is required to scan IP addresses and detect open ports.")
            .setPositiveButton("Grant Permission", (dialog, which) -> {
                permissionLauncher.launch(Manifest.permission.INTERNET);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    /**
     * Set the scanning state and update UI accordingly
     */
    private void setScanningState(boolean scanning) {
        isScanning = scanning;
        scanButton.setEnabled(!scanning);
        stopButton.setEnabled(scanning);
        progressBar.setVisibility(scanning ? View.VISIBLE : View.GONE);
        
        if (scanning) {
            statusText.setText("Initializing scan...");
            resultsText.setVisibility(View.GONE);
        } else {
            statusText.setText("Ready to scan");
        }
    }

    /**
     * Validate target IP address or subnet format
     */
    private boolean validateTarget(String target) {
        // Basic IP validation
        if (target.contains("/")) {
            // Subnet format (e.g., 192.168.1.0/24)
            String[] parts = target.split("/");
            if (parts.length != 2) return false;
            
            String ip = parts[0];
            String mask = parts[1];
            
            if (!isValidIP(ip)) return false;
            
            try {
                int maskValue = Integer.parseInt(mask);
                return maskValue >= 0 && maskValue <= 32;
            } catch (NumberFormatException e) {
                return false;
            }
        } else {
            // Single IP address
            return isValidIP(target);
        }
    }

    /**
     * Validate IP address format
     */
    private boolean isValidIP(String ip) {
        String[] parts = ip.split("\\.");
        if (parts.length != 4) return false;
        
        for (String part : parts) {
            try {
                int value = Integer.parseInt(part);
                if (value < 0 || value > 255) return false;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return true;
    }

    /**
     * Update scan options display
     */
    private void updateScanOptions(String target) {
        String options = "Scan Options:\n";
        options += "• Target: " + target + "\n";
        options += "• Scan Type: Ping + Port Scan\n";
        options += "• Port Range: 1-1024 (Common)\n";
        options += "• Timeout: 5 seconds per host\n";
        options += "• Service Detection: Enabled";
        
        scanOptionsText.setText(options);
    }
} 