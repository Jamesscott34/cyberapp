# Cyber Toolkit - Android Cybersecurity Application

A comprehensive, modular Android application for cybersecurity tools and utilities. Built with Java and following clean architecture principles.

## 🏗️ Project Structure

```
cyber/
├── app/
│   ├── src/main/
│   │   ├── java/com/jdscott/cyber/
│   │   │   ├── core/                    # Module-specific code
│   │   │   │   ├── fileencryptor/       # File Encryptor module
│   │   │   │   │   ├── FileEncryptorActivity.java
│   │   │   │   │   └── CryptoUtils.java
│   │   │   │   └── filecracker/         # File Cracker module
│   │   │   │       ├── FileCrackerActivity.java
│   │   │   │       └── CrackerEngine.java
│   │   │   └── MainActivity.java        # App entry point
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml
│   │   │   │   ├── fileencryptor/
│   │   │   │   │   └── activity_file_encryptor.xml
│   │   │   │   └── filecracker/
│   │   │   │       └── activity_file_cracker.xml
│   │   │   ├── drawable/                # Icons and graphics
│   │   │   ├── values/
│   │   │   │   ├── colors.xml
│   │   │   │   └── strings.xml
│   │   │   └── xml/                     # Backup rules
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── docs/                                # Comprehensive documentation
│   ├── README.md                        # Documentation index
│   └── modules/
│       ├── file-encryptor.md            # File Encryptor guide
│       └── file-cracker.md              # File Cracker guide
├── gradle/
└── README.md
```

## 🔐 Available Modules

### Module 1: File Encryptor
- **Purpose**: Secure AES-256 encryption for files
- **Features**: Military-grade encryption, authenticated encryption, large file support
- **Status**: ✅ Complete (v1.0)
- **Documentation**: [📖 File Encryptor Guide](docs/modules/file-encryptor.md)

### Module 2: File Cracker
- **Purpose**: Dictionary attack tool for encrypted files
- **Features**: Dictionary attacks, wordlist support, real-time progress
- **Status**: ✅ Complete (v1.0)
- **Documentation**: [📖 File Cracker Guide](docs/modules/file-cracker.md)

## 📚 Documentation

### Comprehensive Guides
- **[📖 Documentation Index](docs/README.md)** - Complete documentation structure
- **[🔐 File Encryptor Guide](docs/modules/file-encryptor.md)** - Detailed encryption module documentation
- **[🔓 File Cracker Guide](docs/modules/file-cracker.md)** - Dictionary attack module documentation

### Quick Start
1. **Installation**: Build and install the APK on your Android device
2. **Permissions**: Grant storage permissions when prompted
3. **Usage**: Select a module from the main screen
4. **Security**: Follow the security guidelines in each module

## 🛡️ Security Features

### File Encryptor
- **AES-256/GCM**: Military-grade authenticated encryption
- **Secure Key Derivation**: SHA-256 password hashing
- **Random IV**: Cryptographically secure initialization vectors
- **File Integrity**: GCM authentication prevents tampering
- **Large File Support**: Streaming encryption for files of any size

### File Cracker
- **Dictionary Attacks**: Test passwords from wordlist files
- **Real-time Progress**: Live password attempt display
- **Efficient Testing**: Optimized for speed and accuracy
- **Ethical Guidelines**: Built-in legal and ethical warnings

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

### Running the Modules
1. **File Encryptor**: Launch app → Tap "File Encryptor" → Select file → Enter password → Encrypt/Decrypt
2. **File Cracker**: Launch app → Tap "File Cracker" → Select encrypted file → Choose wordlist → Start cracking

## 📋 Module Status

| Module | Status | Version | Documentation |
|--------|--------|---------|---------------|
| File Encryptor | ✅ Complete | 1.0 | [📖 View](docs/modules/file-encryptor.md) |
| File Cracker | ✅ Complete | 1.0 | [📖 View](docs/modules/file-cracker.md) |
| Hash Generator | 🔄 Planned | - | - |
| Password Tester | 🔄 Planned | - | - |
| Network Scanner | 🔄 Planned | - | - |

## 🔧 Technical Requirements

- **Android**: API level 27+ (Android 8.1+)
- **Java**: Version 11 or later
- **Storage**: Read/Write external storage permissions
- **Memory**: Minimum 2GB RAM recommended for large files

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

## 🤝 Support

For questions, issues, or contributions:
- Review the [📖 comprehensive documentation](docs/README.md)
- Check the [🔐 security guidelines](docs/modules/file-encryptor.md#security-considerations)
- Follow the [📝 development guidelines](docs/README.md#development-documentation)

---

**Note**: This toolkit is continuously expanding with new cybersecurity modules. Check back regularly for updates and new features. 