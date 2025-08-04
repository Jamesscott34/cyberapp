# Cyber Toolkit - Android Cybersecurity Application

A comprehensive, modular Android application for cybersecurity tools and utilities. Built with Java and following clean architecture principles.

## 🏗️ Project Structure

```
cyber/
├── app/
│   ├── src/main/
│   │   ├── java/com/jdscott/cyber/
│   │   │   ├── core/                    # Module-specific code
│   │   │   │   └── fileencryptor/       # File Encryptor module
│   │   │   │       ├── FileEncryptorActivity.java
│   │   │   │       └── CryptoUtils.java
│   │   │   └── MainActivity.java        # App entry point
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml
│   │   │   │   └── fileencryptor/
│   │   │   │       └── activity_file_encryptor.xml
│   │   │   ├── drawable/                # Icons and graphics
│   │   │   ├── values/
│   │   │   │   ├── colors.xml
│   │   │   │   └── strings.xml
│   │   │   └── xml/                     # Backup rules
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── gradle/
└── README.md
```

## 🔐 Module 1: File Encryptor

### Overview
The File Encryptor module provides secure AES-256 encryption and decryption for files using authenticated encryption (AES/GCM/NoPadding).

### Features
- **AES-256 Encryption**: Military-grade encryption with GCM mode
- **Authenticated Encryption**: Prevents tampering and ensures integrity
- **Secure Key Derivation**: SHA-256 based password-to-key conversion
- **Large File Support**: Streaming encryption for files of any size
- **Modern UI**: Material Design 3 interface with progress indication
- **Error Handling**: Comprehensive validation and user feedback

### Security Implementation

#### Encryption Process
1. **Password Hashing**: User password is hashed using SHA-256
2. **Key Generation**: 256-bit AES key derived from hashed password
3. **IV Generation**: Cryptographically secure random 12-byte IV
4. **GCM Mode**: Authenticated encryption with 128-bit authentication tag
5. **File Structure**: `[IV (12 bytes)] + [Encrypted Data] + [Auth Tag (16 bytes)]`

#### Technical Specifications
- **Algorithm**: AES-256/GCM/NoPadding
- **Key Size**: 256 bits
- **IV Size**: 12 bytes (96 bits)
- **Authentication Tag**: 128 bits
- **Buffer Size**: 8KB for streaming operations

### File Structure

#### Java Classes
- **`FileEncryptorActivity.java`**: Main UI controller with comprehensive JavaDocs
- **`CryptoUtils.java`**: Core encryption/decryption logic with security features

#### Layout Files
- **`activity_file_encryptor.xml`**: Modern Material Design 3 interface
- **`activity_main.xml`**: Simple launcher interface

#### Resources
- **Icons**: Custom vector drawables for encryption, files, and UI elements
- **Colors**: Consistent color scheme with primary blue theme
- **Strings**: Localized text resources for all UI elements

### Permissions Required
```xml
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" 
    android:maxSdkVersion="28" />
```

### Usage Instructions

1. **Launch App**: Open Cyber Toolkit from launcher
2. **Select Module**: Tap "File Encryptor" button
3. **Choose File**: Select file to encrypt/decrypt
4. **Enter Password**: Provide strong password (min 8 characters)
5. **Encrypt/Decrypt**: Tap appropriate action button
6. **Monitor Progress**: Watch progress bar and status updates

### Security Considerations

#### Best Practices Implemented
- ✅ **Authenticated Encryption**: GCM mode prevents tampering
- ✅ **Secure Random IV**: Each file gets unique random IV
- ✅ **Password Validation**: Minimum 8-character requirement
- ✅ **Input Validation**: Comprehensive file and input checking
- ✅ **Error Handling**: Secure error messages without information leakage
- ✅ **Memory Management**: Streaming operations for large files

#### Security Features
- **No Cloud Dependencies**: All operations performed locally
- **Offline Capable**: Works without internet connection
- **File Integrity**: GCM authentication prevents file corruption
- **Password Strength**: Enforced minimum password length
- **Secure Storage**: Encrypted files stored with .encrypted extension

### Code Quality

#### Documentation Standards
- **Class-level JavaDocs**: Comprehensive documentation for all classes
- **Method-level JavaDocs**: Detailed parameter and return value documentation
- **Inline Comments**: Explanatory comments for complex logic
- **Security Comments**: Clear documentation of security measures

#### Code Organization
- **Clean Architecture**: Separation of UI, business logic, and utilities
- **Modular Design**: Each module isolated in dedicated package
- **Consistent Naming**: Clear, descriptive variable and method names
- **Error Handling**: Comprehensive exception handling and user feedback

### Dependencies

#### Core Dependencies
```kotlin
implementation("androidx.appcompat:appcompat:1.6.1")
implementation("com.google.android.material:material:1.11.0")
implementation("androidx.constraintlayout:constraintlayout:2.1.4")
```

#### Security Dependencies
- **Java Cryptography**: Built-in Java security APIs
- **SecureRandom**: Cryptographically secure random number generation
- **MessageDigest**: SHA-256 hashing for key derivation

### Testing Considerations

#### Manual Testing Checklist
- [ ] File selection works correctly
- [ ] Password validation enforces minimum length
- [ ] Encryption creates .encrypted files
- [ ] Decryption restores original files
- [ ] Progress indication works for large files
- [ ] Error handling displays appropriate messages
- [ ] UI remains responsive during operations

#### Security Testing
- [ ] Encrypted files cannot be opened without password
- [ ] Different passwords produce different encrypted files
- [ ] File integrity maintained through GCM authentication
- [ ] No sensitive data leaked in error messages

### Future Enhancements

#### Planned Features
- **File Size Limits**: Configurable maximum file size
- **Encryption Algorithms**: Support for additional algorithms (ChaCha20, etc.)
- **Key Management**: Secure key storage and retrieval
- **Batch Operations**: Encrypt/decrypt multiple files
- **Compression**: Optional file compression before encryption

#### Technical Improvements
- **Performance**: Optimize for very large files (>1GB)
- **Memory Usage**: Reduce memory footprint for large operations
- **UI Enhancements**: File preview and metadata display
- **Accessibility**: Screen reader support and accessibility features

## 🚀 Getting Started

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK 27+ (API level 27)
- Java 11 or later

### Building the Project
1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Build and run on device/emulator

### Running the File Encryptor
1. Launch the app
2. Tap "File Encryptor" button
3. Grant storage permissions when prompted
4. Select a file to encrypt/decrypt
5. Enter a strong password
6. Tap Encrypt or Decrypt button

## 📝 Development Notes

### Code Style
- Follow Android Java coding conventions
- Use comprehensive JavaDocs for all public methods
- Include inline comments for complex logic
- Maintain consistent indentation and formatting

### Security Guidelines
- Never log sensitive information
- Validate all user inputs
- Use secure random number generation
- Implement proper error handling
- Follow OWASP mobile security guidelines

### Performance Considerations
- Use streaming operations for large files
- Implement progress callbacks for user feedback
- Handle memory efficiently for large operations
- Consider background processing for very large files

## 🔧 Troubleshooting

### Common Issues
1. **Permission Denied**: Ensure storage permissions are granted
2. **File Not Found**: Check file path and accessibility
3. **Encryption Failed**: Verify file is not corrupted and has write permissions
4. **Decryption Failed**: Ensure correct password and file format

### Debug Information
- Check logcat for detailed error messages
- Verify file permissions and accessibility
- Test with small files first
- Ensure sufficient storage space

## 📄 License

This project is developed for educational and cybersecurity research purposes. Use responsibly and in accordance with applicable laws and regulations.

---

**Note**: This module is part of a larger cybersecurity toolkit. Additional modules will be implemented following the same architectural patterns and security standards. 