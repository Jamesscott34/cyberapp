# Cyber Toolkit Documentation

Welcome to the comprehensive documentation for the Cyber Toolkit Android application. This documentation provides detailed information about each module, security considerations, and usage guidelines.

## 📚 Documentation Structure

```
docs/
├── README.md                    # This file - Documentation index
├── modules/
│   ├── file-encryptor.md       # File Encryptor module documentation
│   └── file-cracker.md         # File Cracker module documentation
├── security/
│   ├── encryption-standards.md # Encryption security standards
│   └── best-practices.md       # Security best practices
└── development/
    ├── architecture.md         # Application architecture
    └── contributing.md        # Development guidelines
```

## 🔐 Available Modules

### 1. File Encryptor
- **Purpose**: Secure AES-256 encryption for files
- **Features**: Military-grade encryption, authenticated encryption, large file support
- **Documentation**: [File Encryptor Guide](modules/file-encryptor.md)

### 2. File Cracker
- **Purpose**: Dictionary attack tool for encrypted files
- **Features**: Dictionary attacks, wordlist support, real-time progress
- **Documentation**: [File Cracker Guide](modules/file-cracker.md)

## 🛡️ Security Documentation

### Encryption Standards
- **Algorithm**: AES-256/GCM/NoPadding
- **Key Derivation**: SHA-256 password hashing
- **Authentication**: GCM mode with 128-bit tags
- **Documentation**: [Encryption Standards](security/encryption-standards.md)

### Security Best Practices
- **Input Validation**: Comprehensive file and input checking
- **Error Handling**: Secure error messages
- **Memory Management**: Streaming operations for large files
- **Documentation**: [Security Best Practices](security/best-practices.md)

## 🏗️ Development Documentation

### Architecture
- **Clean Architecture**: Separation of concerns
- **Modular Design**: Isolated module packages
- **Documentation**: [Architecture Guide](development/architecture.md)

### Contributing
- **Code Standards**: Java coding conventions
- **Documentation**: Comprehensive JavaDocs
- **Testing**: Security and functionality testing
- **Documentation**: [Contributing Guidelines](development/contributing.md)

## 🚀 Quick Start

1. **Installation**: Build and install the APK on your Android device
2. **Permissions**: Grant storage permissions when prompted
3. **Usage**: Select a module from the main screen
4. **Security**: Follow the security guidelines in each module

## 📋 Module Status

| Module | Status | Version | Documentation |
|--------|--------|---------|---------------|
| File Encryptor | ✅ Complete | 1.0 | [View](modules/file-encryptor.md) |
| File Cracker | ✅ Complete | 1.0 | [View](modules/file-cracker.md) |
| Hash Generator | 🔄 Planned | - | - |
| Password Tester | 🔄 Planned | - | - |
| Network Scanner | 🔄 Planned | - | - |

## 🔧 Technical Requirements

- **Android**: API level 27+ (Android 8.1+)
- **Java**: Version 11 or later
- **Storage**: Read/Write external storage permissions
- **Memory**: Minimum 2GB RAM recommended for large files

## 📄 License

This project is developed for educational and cybersecurity research purposes. Use responsibly and in accordance with applicable laws and regulations.

## 🤝 Support

For questions, issues, or contributions:
- Review the module-specific documentation
- Check the security guidelines
- Follow the contributing guidelines

---

**Note**: This documentation is continuously updated as new modules are developed. Check back regularly for the latest information. 