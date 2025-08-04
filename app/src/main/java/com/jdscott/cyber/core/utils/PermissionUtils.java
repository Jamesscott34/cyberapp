package com.jdscott.cyber.core.utils;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/**
 * PermissionUtils - Utility class for handling runtime permissions
 * 
 * This class provides centralized permission handling for the Cyber Toolkit app.
 * It includes methods for checking and requesting common permissions needed
 * by various modules.
 * 
 * Features:
 * - Storage permission handling (READ/WRITE_EXTERNAL_STORAGE)
 * - Network permission handling (INTERNET, ACCESS_NETWORK_STATE)
 * - Permission status checking
 * - User-friendly permission request dialogs
 * 
 * @author Cyber Toolkit Team
 * @version 1.0
 * @since 2024
 */
public class PermissionUtils {

    /**
     * Get the appropriate storage permission for the current Android version
     * 
     * @return The permission string to request
     */
    public static String getStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ - request media permissions (start with images)
            return Manifest.permission.READ_MEDIA_IMAGES;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+ - request READ_EXTERNAL_STORAGE
            return Manifest.permission.READ_EXTERNAL_STORAGE;
        } else {
            // Android 10 and below - request READ_EXTERNAL_STORAGE
            return Manifest.permission.READ_EXTERNAL_STORAGE;
        }
    }

    /**
     * Check if storage permission is granted
     * 
     * @param context The context to check permissions
     * @return true if storage permission is granted, false otherwise
     */
    public static boolean hasStoragePermission(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ uses granular media permissions
            return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) 
                == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VIDEO) 
                == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_AUDIO) 
                == PackageManager.PERMISSION_GRANTED;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+ uses READ_EXTERNAL_STORAGE
            return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) 
                == PackageManager.PERMISSION_GRANTED;
        } else {
            // Android 10 and below use both READ and WRITE
            return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) 
                == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) 
                == PackageManager.PERMISSION_GRANTED;
        }
    }

    /**
     * Check if network permission is granted
     * 
     * @param context The context to check permissions
     * @return true if network permission is granted, false otherwise
     */
    public static boolean hasNetworkPermission(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.INTERNET) 
            == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_NETWORK_STATE) 
            == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Create a permission launcher for storage access
     * 
     * @param activity The activity requesting permissions
     * @param onGranted Callback when permission is granted
     * @param onDenied Callback when permission is denied
     * @return ActivityResultLauncher for permission requests
     */
    public static ActivityResultLauncher<String> createStoragePermissionLauncher(
            AppCompatActivity activity, 
            Runnable onGranted, 
            Runnable onDenied) {
        
        return activity.registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    onGranted.run();
                } else {
                    Toast.makeText(activity, 
                        "Storage permission required to access files", 
                        Toast.LENGTH_LONG).show();
                    if (onDenied != null) {
                        onDenied.run();
                    }
                }
            }
        );
    }

    /**
     * Create a permission launcher for network access
     * 
     * @param activity The activity requesting permissions
     * @param onGranted Callback when permission is granted
     * @param onDenied Callback when permission is denied
     * @return ActivityResultLauncher for permission requests
     */
    public static ActivityResultLauncher<String> createNetworkPermissionLauncher(
            AppCompatActivity activity, 
            Runnable onGranted, 
            Runnable onDenied) {
        
        return activity.registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    onGranted.run();
                } else {
                    Toast.makeText(activity, 
                        "Network permission required for scanning", 
                        Toast.LENGTH_LONG).show();
                    if (onDenied != null) {
                        onDenied.run();
                    }
                }
            }
        );
    }

    /**
     * Request storage permission if not already granted
     * 
     * @param activity The activity requesting permissions
     * @param launcher The permission launcher
     * @param onGranted Callback when permission is granted
     */
    public static void requestStoragePermissionIfNeeded(
            AppCompatActivity activity, 
            ActivityResultLauncher<String> launcher, 
            Runnable onGranted) {
        
        if (!hasStoragePermission(activity)) {
            launcher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
        } else {
            onGranted.run();
        }
    }

    /**
     * Request network permission if not already granted
     * 
     * @param activity The activity requesting permissions
     * @param launcher The permission launcher
     * @param onGranted Callback when permission is granted
     */
    public static void requestNetworkPermissionIfNeeded(
            AppCompatActivity activity, 
            ActivityResultLauncher<String> launcher, 
            Runnable onGranted) {
        
        if (!hasNetworkPermission(activity)) {
            launcher.launch(Manifest.permission.INTERNET);
        } else {
            onGranted.run();
        }
    }

    /**
     * Show a permission explanation dialog
     * 
     * @param activity The activity showing the dialog
     * @param title Dialog title
     * @param message Dialog message
     * @param onPositive Callback when user clicks positive button
     */
    public static void showPermissionExplanationDialog(
            AppCompatActivity activity, 
            String title, 
            String message, 
            Runnable onPositive) {
        
        new androidx.appcompat.app.AlertDialog.Builder(activity)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Grant Permission", (dialog, which) -> {
                if (onPositive != null) {
                    onPositive.run();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
} 