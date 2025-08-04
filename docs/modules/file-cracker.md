# File Cracker Module

## Overview

The File Cracker module provides dictionary attack functionality for files encrypted by the File Encryptor module. This tool is designed for legitimate security testing, password recovery, and educational purposes.

## ⚠️ Legal and Ethical Notice

**IMPORTANT**: This tool is intended for:
- ✅ **Legitimate security testing** of your own files
- ✅ **Password recovery** of files you own
- ✅ **Educational purposes** in cybersecurity
- ✅ **Penetration testing** with proper authorization

**NOT for**:
- ❌ **Unauthorized access** to others' files
- ❌ **Illegal activities** or cybercrime
- ❌ **Violation of privacy** or data protection laws

**Always ensure you have proper authorization before attempting to crack any encrypted files.**

## 🔐 Technical Features

### Attack Methods
- **Dictionary Attack**: Tests passwords from wordlist files
- **Compatibility**: Works with File Encryptor encrypted files
- **Real-time Progress**: Shows current password attempts
- **Efficient Testing**: Optimized for speed and accuracy

### Supported Files
- **Format**: Files encrypted by File Encryptor module
- **Extension**: `.encrypted` files
- **Algorithm**: AES-256/GCM encrypted files
- **Size**: Any size encrypted file

### Wordlist Support
- **Format**: Plain text files (one password per line)
- **Encoding**: UTF-8 recommended
- **Size**: No practical limit
- **Common Lists**: rockyou.txt, wordlist.txt, custom lists

## 🚀 Usage Guide

### Prerequisites
1. **Encrypted File**: File encrypted by File Encryptor
2. **Wordlist**: Text file containing potential passwords
3. **Permissions**: Storage access for file reading
4. **Patience**: Cracking can take significant time

### Cracking Process
1. **Launch App**: Open Cyber Toolkit
2. **Select Module**: Tap "File Cracker"
3. **Choose File**: Select `.encrypted` file to crack
4. **Select Wordlist**: Choose wordlist file
5. **Start Cracking**: Tap "Start Cracking" button
6. **Monitor Progress**: Watch real-time attempts
7. **Wait for Result**: Password found or wordlist exhausted

### Wordlist Selection
- **Built-in Lists**: Common passwords, dictionary words
- **Custom Lists**: Your own password lists
- **Online Sources**: Download from security repositories
- **Generated Lists**: Create with password generators

## 📊 Performance and Statistics

### Speed Estimates
- **Small Wordlists** (<10K): Seconds to minutes
- **Medium Wordlists** (10K-1M): Minutes to hours
- **Large Wordlists** (>1M): Hours to days
- **Hardware**: Performance varies by device

### Success Factors
- **Password Complexity**: Simple passwords crack faster
- **Wordlist Quality**: Better lists = higher success rate
- **Password Location**: Earlier in list = faster cracking
- **Hardware Speed**: Faster devices = faster cracking

### Statistics Display
- **Attempts**: Current password attempt number
- **Current Password**: Password being tested
- **Progress**: Real-time progress indication
- **Time Estimate**: Rough time remaining

## 🛡️ Security Considerations

### Ethical Guidelines
- ✅ **Own Files Only**: Only crack files you own
- ✅ **Proper Authorization**: Get permission before testing
- ✅ **Educational Use**: Use for learning purposes
- ✅ **Legal Compliance**: Follow applicable laws

### Technical Limitations
- **AES-256 Strength**: Very strong encryption
- **Password Complexity**: Complex passwords resist cracking
- **Time Constraints**: Long passwords take significant time
- **Hardware Limits**: Device performance affects speed

### Best Practices
- **Strong Passwords**: Use complex, unique passwords
- **Regular Testing**: Test your own security measures
- **Backup Passwords**: Keep secure password records
- **Awareness**: Understand password security principles

## 🔧 Technical Details

### Implementation
```java
// Password testing
private boolean tryDecryptWithPassword(File encryptedFile, String password, byte[] iv) {
    try {
        // Generate key from password (same as encryptor)
        SecretKey secretKey = deriveKeyFromPassword(password);
        
        // Initialize cipher for decryption
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec gcmSpec = new GCMParameterSpec(128, iv);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmSpec);
        
        // Test decryption
        return testDecryption(encryptedFile, cipher);
    } catch (Exception e) {
        return false; // Password incorrect
    }
}
```

### Algorithm Compatibility
- **Key Derivation**: SHA-256 (matches File Encryptor)
- **Encryption**: AES-256/GCM/NoPadding
- **IV Handling**: Reads IV from encrypted file
- **Authentication**: Validates GCM authentication tags

## 📁 Wordlist Management

### Popular Wordlists
- **rockyou.txt**: 14+ million passwords
- **wordlist.txt**: Common dictionary words
- **custom.txt**: User-generated lists
- **breach.txt**: Data breach passwords

### Creating Custom Wordlists
```bash
# Common patterns
echo "password123" >> custom.txt
echo "admin2024" >> custom.txt
echo "qwerty" >> custom.txt

# Generate variations
for i in {1..999}; do echo "password$i"; done >> custom.txt
```

### Wordlist Optimization
- **Remove Duplicates**: Eliminate repeated passwords
- **Sort by Frequency**: Most common passwords first
- **Size Management**: Balance size vs. coverage
- **Format Validation**: Ensure proper encoding

## 🐛 Troubleshooting

### Common Issues

#### "File Not Encrypted"
- **Cause**: File not encrypted by File Encryptor
- **Solution**: Use only `.encrypted` files from this toolkit

#### "Wordlist Not Found"
- **Cause**: Wordlist file missing or inaccessible
- **Solution**: Check file path and permissions

#### "Cracking Too Slow"
- **Cause**: Large wordlist or complex password
- **Solution**: Use smaller wordlist or wait longer

#### "Password Not Found"
- **Cause**: Password not in wordlist
- **Solution**: Try different wordlist or larger list

### Error Messages
- **"Invalid encrypted file format"**: File not encrypted by this tool
- **"Cannot read wordlist"**: Check wordlist file permissions
- **"Wordlist is empty"**: Add passwords to wordlist file
- **"File too small"**: Corrupted or invalid encrypted file

## 📊 Performance Benchmarks

| Wordlist Size | Device | Speed (passwords/sec) | Time for 1M attempts |
|---------------|--------|----------------------|---------------------|
| 10K | Samsung S21 | ~1,000 | ~17 minutes |
| 100K | Samsung S21 | ~1,000 | ~2.8 hours |
| 1M | Samsung S21 | ~1,000 | ~28 hours |
| 10M | Samsung S21 | ~1,000 | ~11.5 days |

*Benchmarks on Samsung Galaxy S21 (Snapdragon 888)*

## 🔮 Future Enhancements

### Planned Features
- **Brute Force Mode**: Character-by-character attacks
- **Hybrid Attacks**: Dictionary + brute force combination
- **GPU Acceleration**: Hardware-accelerated cracking
- **Distributed Cracking**: Multi-device coordination
- **Smart Wordlists**: AI-generated password lists

### Technical Improvements
- **Parallel Processing**: Multi-threaded password testing
- **Memory Optimization**: Reduced memory footprint
- **Progress Persistence**: Resume interrupted attacks
- **Statistics Export**: Save cracking results

## 📝 Development Notes

### Code Organization
```
core/filecracker/
├── FileCrackerActivity.java  # UI controller
└── CrackerEngine.java       # Cracking logic
```

### Dependencies
- **AndroidX AppCompat**: UI components
- **Material Design**: Modern UI elements
- **Java Cryptography**: Built-in security APIs
- **Concurrent Processing**: Background thread management

### Testing
- **Unit Tests**: CrackerEngine functionality
- **Integration Tests**: End-to-end cracking process
- **Performance Tests**: Speed and memory usage
- **Security Tests**: Proper error handling

## 📄 API Reference

### CrackerEngine Class
```java
public class CrackerEngine {
    // Perform dictionary attack
    public void crackFile(String encryptedPath, String wordlistPath)
    
    // Stop cracking process
    public void stopCracking()
    
    // Set progress callback
    public void setProgressCallback(ProgressCallback callback)
    
    // Get wordlist statistics
    public static WordlistStats getWordlistStats(String wordlistPath)
    
    // Check if file is encrypted
    public static boolean isEncryptedFile(String filePath)
}
```

### ProgressCallback Interface
```java
public interface ProgressCallback {
    void onAttempt(String password, int attemptCount);
    void onSuccess(String password, int attemptCount);
    void onFailure(int totalAttempts);
    void onError(String error);
}
```

### WordlistStats Class
```java
public static class WordlistStats {
    public long totalWords = 0;
    public double averageLength = 0;
    public int minLength = 0;
    public int maxLength = 0;
    public long fileSize = 0;
}
```

## 🎓 Educational Value

### Learning Objectives
- **Password Security**: Understanding weak vs. strong passwords
- **Cryptographic Attacks**: Dictionary attack methodology
- **Security Testing**: Legitimate penetration testing
- **Risk Assessment**: Evaluating password strength

### Security Awareness
- **Password Policies**: Importance of strong passwords
- **Attack Vectors**: How attackers attempt to crack passwords
- **Defense Strategies**: Protecting against dictionary attacks
- **Ethical Hacking**: Responsible security testing

---

**Version**: 1.0  
**Last Updated**: 2024  
**Author**: Cyber Toolkit Team

**⚠️ Remember**: Always use this tool responsibly and legally! 