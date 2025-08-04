package com.jdscott.cyber.core.payload;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * PayloadProcessor - Core payload processing engine
 *
 * This class provides various payload obfuscation and encoding techniques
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
 *
 * @author Cyber Toolkit Team
 * @version 1.0
 * @since 2024
 */
public class PayloadProcessor {

    /**
     * Process payload based on operation and output format
     */
    public String processPayload(String input, String key, String operation, String outputFormat) {
        String processed = performOperation(input, key, operation);
        return formatOutput(processed, outputFormat);
    }

    /**
     * Perform the selected operation on the input
     */
    private String performOperation(String input, String key, String operation) {
        switch (operation) {
            case "Base64 Encode":
                return base64Encode(input);
            case "Base64 Decode":
                return base64Decode(input);
            case "XOR Encrypt":
                return xorEncrypt(input, key);
            case "XOR Decrypt":
                return xorDecrypt(input, key);
            case "URL Encode":
                return urlEncode(input);
            case "URL Decode":
                return urlDecode(input);
            case "Hex Encode":
                return hexEncode(input);
            case "Hex Decode":
                return hexDecode(input);
            case "ROT13 Encode":
                return rot13Encode(input);
            case "ROT13 Decode":
                return rot13Decode(input);
            case "Custom Obfuscate":
                return customObfuscate(input, key);
            default:
                throw new IllegalArgumentException("Unknown operation: " + operation);
        }
    }

    /**
     * Format output based on selected format
     */
    private String formatOutput(String input, String format) {
        switch (format) {
            case "Text Output":
                return input;
            case "Hex Output":
                return hexEncode(input);
            case "Base64 Output":
                return base64Encode(input);
            case "URL Encoded":
                return urlEncode(input);
            case "C Style String":
                return formatCString(input);
            case "Python String":
                return formatPythonString(input);
            case "JavaScript String":
                return formatJavaScriptString(input);
            default:
                return input;
        }
    }

    /**
     * Base64 encoding
     */
    private String base64Encode(String input) {
        try {
            byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
            return Base64.getEncoder().encodeToString(bytes);
        } catch (Exception e) {
            throw new RuntimeException("Base64 encoding failed: " + e.getMessage());
        }
    }

    /**
     * Base64 decoding
     */
    private String base64Decode(String input) {
        try {
            byte[] bytes = Base64.getDecoder().decode(input);
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Base64 decoding failed: " + e.getMessage());
        }
    }

    /**
     * XOR encryption
     */
    private String xorEncrypt(String input, String key) {
        if (key == null || key.isEmpty()) {
            key = "default";
        }
        
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char inputChar = input.charAt(i);
            char keyChar = key.charAt(i % key.length());
            char encrypted = (char) (inputChar ^ keyChar);
            result.append(encrypted);
        }
        return result.toString();
    }

    /**
     * XOR decryption (same as encryption)
     */
    private String xorDecrypt(String input, String key) {
        return xorEncrypt(input, key); // XOR is symmetric
    }

    /**
     * URL encoding
     */
    private String urlEncode(String input) {
        try {
            return URLEncoder.encode(input, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("URL encoding failed: " + e.getMessage());
        }
    }

    /**
     * URL decoding
     */
    private String urlDecode(String input) {
        try {
            return URLDecoder.decode(input, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("URL decoding failed: " + e.getMessage());
        }
    }

    /**
     * Hex encoding
     */
    private String hexEncode(String input) {
        StringBuilder result = new StringBuilder();
        for (char c : input.toCharArray()) {
            result.append(String.format("%02x", (int) c));
        }
        return result.toString();
    }

    /**
     * Hex decoding
     */
    private String hexDecode(String input) {
        try {
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < input.length(); i += 2) {
                String hex = input.substring(i, Math.min(i + 2, input.length()));
                int decimal = Integer.parseInt(hex, 16);
                result.append((char) decimal);
            }
            return result.toString();
        } catch (Exception e) {
            throw new RuntimeException("Hex decoding failed: " + e.getMessage());
        }
    }

    /**
     * ROT13 encoding
     */
    private String rot13Encode(String input) {
        StringBuilder result = new StringBuilder();
        for (char c : input.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                result.append((char) (((c - base + 13) % 26) + base));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    /**
     * ROT13 decoding (same as encoding)
     */
    private String rot13Decode(String input) {
        return rot13Encode(input); // ROT13 is symmetric
    }

    /**
     * Custom obfuscation with key
     */
    private String customObfuscate(String input, String key) {
        if (key == null || key.isEmpty()) {
            key = "obfuscate";
        }
        
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char inputChar = input.charAt(i);
            char keyChar = key.charAt(i % key.length());
            char obfuscated = (char) ((inputChar + keyChar) % 256);
            result.append(obfuscated);
        }
        return result.toString();
    }

    /**
     * Format as C-style string
     */
    private String formatCString(String input) {
        StringBuilder result = new StringBuilder("\"");
        for (char c : input.toCharArray()) {
            if (c == '"' || c == '\\') {
                result.append("\\").append(c);
            } else if (c < 32 || c > 126) {
                result.append(String.format("\\x%02x", (int) c));
            } else {
                result.append(c);
            }
        }
        result.append("\"");
        return result.toString();
    }

    /**
     * Format as Python string
     */
    private String formatPythonString(String input) {
        StringBuilder result = new StringBuilder("'");
        for (char c : input.toCharArray()) {
            if (c == '\'') {
                result.append("\\'");
            } else if (c < 32 || c > 126) {
                result.append(String.format("\\x%02x", (int) c));
            } else {
                result.append(c);
            }
        }
        result.append("'");
        return result.toString();
    }

    /**
     * Format as JavaScript string
     */
    private String formatJavaScriptString(String input) {
        StringBuilder result = new StringBuilder("\"");
        for (char c : input.toCharArray()) {
            if (c == '"' || c == '\\') {
                result.append("\\").append(c);
            } else if (c < 32 || c > 126) {
                result.append(String.format("\\x%02x", (int) c));
            } else {
                result.append(c);
            }
        }
        result.append("\"");
        return result.toString();
    }
} 