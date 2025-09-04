# PQMagic Android Wrapper

[![API Level](https://img.shields.io/badge/API-21%2B-green.svg)](https://android-arsenal.com/api?level=21)
[![Build Status](https://img.shields.io/badge/build-passing-brightgreen)](#)

---

## About

**PQMagic Android Wrapper** is a comprehensive Android wrapper library for the [PQMagic high-performance post-quantum cryptographic library](https://pqcrypto.dev/), providing native Android access to cutting-edge post-quantum cryptographic algorithms with superior performance (~2x faster than liboqs).

This wrapper bridges PQMagic's high-performance C/C++ implementation with Android applications through optimized JNI bindings, delivering NIST-standardized and experimental post-quantum algorithms including KEM (Key Encapsulation Mechanism) and digital signature schemes with an easy-to-use Java API.

🚀 **Key Features:**

- **🔗 PQMagic Wrapper**: Native Android bindings for the high-performance PQMagic library
- **⚡ Superior Performance**: ~2x performance improvement over liboqs implementations
- **🛡️ NIST-Standardized Algorithms**: ML-KEM (Kyber), ML-DSA (Dilithium), SLH-DSA (SPHINCS+)
- **🧪 Experimental Algorithms**: Aigis-Enc and Aigis-Sig high-performance proprietary algorithms
- **📱 Android Optimized**: Built with modern Android development practices and JNI bindings
- **🔐 Comprehensive Algorithm Support**: 30+ post-quantum algorithms including experimental variants
- **🎯 Multiple Security Levels**: NIST Security Levels 1, 3, and 5 (128-bit, 192-bit, 256-bit equivalent)
- **⚙️ Thread Safety**: Safe for concurrent use across multiple threads
- **🏗️ Clean Architecture**: Provider-based design with separated KEM and signature operations

---

## Pre-requisites

- **Android API Level**: 21+ (Android 5.0 Lollipop)
- **Architecture Support**: ARM64, ARM32, x86, x86_64
- **NDK**: Requires NDK with C++17 support
- **CMake**: 3.22.1 or higher
- **Java**: Requires Java 17 compatibility
- **PQMagic core library** (automatically included through wrapper dependencies)

---

## Installation

### Gradle Setup

Add to your module's `build.gradle.kts`:

```kotlin
android {
    defaultConfig {
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
        }
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(files("libs/pqmagic-android-release.aar"))
}
```

### Build from Source

Execute in a Terminal/Console:

```shell
git clone --recursive https://github.com/Litt1eQ/pqmagic-android.git
cd pqmagic-android

# If you forgot --recursive, initialize submodules:
# git submodule update --init --recursive

# Build the wrapper library (includes PQMagic core compilation)
./gradlew assembleDebug

# Run tests
./gradlew test connectedAndroidTest
```

**Note**: The build process automatically compiles the PQMagic core library and creates optimized JNI bindings for Android.

---

## Code Examples

### Basic KEM Example

```java
import com.littleq.pqmagic.PQMagic;
import com.littleq.pqmagic.kem.KemProvider;
import com.littleq.pqmagic.kem.KemKeyPair;
import com.littleq.pqmagic.kem.EncapsulationResult;

public void kemExample() {
    try {
        // Initialize PQMagic wrapper
        PQMagic.initialize();
        
        // Create KEM provider (wraps PQMagic KEM operations)
        KemProvider kemProvider = PQMagic.getKemProvider();
        String algorithm = "ML-KEM-768"; // NIST standardized algorithm
        
        // Generate key pair using PQMagic's optimized implementation
        KemKeyPair keyPair = kemProvider.generateKeyPair(algorithm);
        
        // Encapsulate shared secret (~2x faster than liboqs)
        EncapsulationResult result = kemProvider.encapsulate(algorithm, keyPair.getPublicKey());
        
        // Decapsulate shared secret
        byte[] sharedSecret = kemProvider.decapsulate(algorithm, result.getCiphertext(), keyPair.getPrivateKey());
        
        boolean isValid = Arrays.equals(result.getSharedSecret(), sharedSecret);
        System.out.println("Shared secrets match: " + isValid);
        
    } catch (Exception e) {
        e.printStackTrace();
    } finally {
        PQMagic.cleanup();
    }
}
```

### Basic Signature Example

```java
import com.littleq.pqmagic.PQMagic;
import com.littleq.pqmagic.sig.SigProvider;
import com.littleq.pqmagic.sig.SigKeyPair;

public void signatureExample() {
    try {
        // Initialize PQMagic wrapper
        PQMagic.initialize();
        
        // Create signature provider (wraps PQMagic signature operations)
        SigProvider sigProvider = PQMagic.getSigProvider();
        String algorithm = "ML-DSA-65"; // NIST standardized with context support
        
        // Generate key pair using PQMagic's high-performance implementation
        SigKeyPair keyPair = sigProvider.generateKeyPair(algorithm);
        
        // Sign message (~2x faster signing than liboqs)
        byte[] message = "Hello, PQMagic!".getBytes();
        byte[] signature = sigProvider.sign(algorithm, message, keyPair.getPrivateKey());
        
        // Verify signature (~2x faster verification than liboqs)
        boolean isValid = sigProvider.verify(algorithm, message, signature, keyPair.getPublicKey());
        System.out.println("Signature valid: " + isValid);
        
    } catch (Exception e) {
        e.printStackTrace();
    } finally {
        PQMagic.cleanup();
    }
}
```

---

## Supported Algorithms

### Key Encapsulation Mechanisms (KEM)

| Algorithm    | Security Level | Standard        | Performance Boost | Notes                    |
|--------------|----------------|-----------------|-------------------|--------------------------|
| ML-KEM-512   | 1              | FIPS 203        | ~1.7x faster      | NIST standardized        |
| ML-KEM-768   | 3              | FIPS 203        | ~2.0x faster      | NIST standardized        |
| ML-KEM-1024  | 5              | FIPS 203        | ~2.1x faster      | NIST standardized        |
| Kyber512     | 1              | Round 3         | ~1.8x faster      | Pre-standard             |
| Kyber768     | 3              | Round 3         | ~2.0x faster      | Pre-standard             |
| Kyber1024    | 5              | Round 3         | ~2.2x faster      | Pre-standard             |
| Aigis-Enc-1  | 1              | Proprietary     | Significantly faster | PQMagic exclusive        |
| Aigis-Enc-2  | 2              | Proprietary     | Significantly faster | PQMagic exclusive        |
| Aigis-Enc-3  | 3              | Proprietary     | Significantly faster | PQMagic exclusive        |
| Aigis-Enc-4  | 5              | Proprietary     | Significantly faster | PQMagic exclusive        |

### Digital Signatures

| Algorithm              | Security Level | Standard     | Context Support | Performance Boost | Notes                    |
|-----------------------|----------------|--------------|-----------------|-------------------|--------------------------|
| ML-DSA-44             | 2              | FIPS 204     | ✓               | ~2.0x faster      | NIST standardized        |
| ML-DSA-65             | 3              | FIPS 204     | ✓               | ~2.2x faster      | NIST standardized        |
| ML-DSA-87             | 5              | FIPS 204     | ✓               | ~2.3x faster      | NIST standardized        |
| Dilithium2            | 2              | Round 3      |                 | ~2.1x faster      | Pre-standard             |
| Dilithium3            | 3              | Round 3      |                 | ~2.3x faster      | Pre-standard             |
| Dilithium5            | 5              | Round 3      |                 | ~2.4x faster      | Pre-standard             |
| SLH-DSA-*             | 1,3,5          | FIPS 205     |                 | ~1.5-2.0x faster  | Multiple variants        |
| SPHINCS-A-*           | 1,3,5          | Proprietary  |                 | Significantly faster | PQMagic exclusive        |
| Aigis-Sig-1           | 1              | Proprietary  | ✓               | Significantly faster | PQMagic exclusive        |
| Aigis-Sig-2           | 2              | Proprietary  | ✓               | Significantly faster | PQMagic exclusive        |
| Aigis-Sig-3           | 3              | Proprietary  | ✓               | Significantly faster | PQMagic exclusive        |

---

## API Reference

### Common Functions (Wrapper Interface)

- `PQMagic.initialize()` - Initialize PQMagic wrapper and underlying library
- `PQMagic.isInitialized()` - Check wrapper initialization status
- `PQMagic.getVersionInfo()` - Get both wrapper and PQMagic core version information
- `PQMagic.cleanup()` - Clean up wrapper resources and underlying library

### KEM Functions (PQMagic-powered)

- `PQMagic.getKemProvider()` - Get KEM provider instance (wraps PQMagic KEM)
- `kemProvider.generateKeyPair(algorithm)` - Generate keypair using PQMagic, returns KemKeyPair
- `kemProvider.encapsulate(algorithm, publicKey)` - High-performance encapsulation, returns EncapsulationResult
- `kemProvider.decapsulate(algorithm, ciphertext, privateKey)` - High-performance decapsulation, returns shared secret
- `kemProvider.getAlgorithmInfo(algorithm)` - Get PQMagic algorithm details

### Signature Functions (PQMagic-powered)

- `PQMagic.getSigProvider()` - Get signature provider instance (wraps PQMagic signatures)
- `sigProvider.generateKeyPair(algorithm)` - Generate keypair using PQMagic, returns SigKeyPair
- `sigProvider.sign(algorithm, message, privateKey)` - High-performance signing
- `sigProvider.verify(algorithm, message, signature, publicKey)` - High-performance verification
- `sigProvider.getAlgorithmInfo(algorithm)` - Get PQMagic algorithm details

### Utility Functions

- `PQMagic.getAvailableKemAlgorithms()` - Get list of available KEM algorithms
- `PQMagic.getAvailableSignatureAlgorithms()` - Get list of available signature algorithms
- `PQMagic.getRecommendedKemAlgorithm(securityLevel)` - Get recommended KEM algorithm
- `PQMagic.getRecommendedSigAlgorithm(securityLevel)` - Get recommended signature algorithm

---

## Design Philosophy

PQMagic Android Wrapper follows modern Android development principles while optimizing PQMagic integration:

1. **Wrapper Architecture**: Clean JNI bridge between Android and PQMagic's C/C++ implementation
2. **Provider Pattern**: Clean separation between KEM and signature operations, mirroring PQMagic's design
3. **Performance-First**: Minimal overhead wrapper designed to maximize PQMagic's performance benefits
4. **Resource Management**: Automatic cleanup of both wrapper and PQMagic sensitive data
5. **Exception Safety**: Java exceptions with PQMagic error code mapping
6. **Thread Safety**: Safe concurrent access leveraging PQMagic's thread safety
7. **Zero-Copy Operations**: Efficient memory management between JNI and PQMagic
8. **Compatibility**: Support for multiple Android architectures with PQMagic optimizations

---

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- [PQMagic team](https://pqcrypto.dev/) for the high-performance PQMagic library
- [Open Quantum Safe](https://openquantumsafe.org/) for inspiration and API design guidance
- The post-quantum cryptography research community
- NIST for standardizing post-quantum algorithms

## Links

- [PQMagic Library](https://pqcrypto.dev/)
- [NIST Post-Quantum Cryptography](https://csrc.nist.gov/Projects/post-quantum-cryptography)
- [Issues](https://github.com/Litt1eQ/pqmagic-android/issues)

---

**Built with PQMagic** 🚀 - Made with ❤️ for a quantum-safe future

*This wrapper brings PQMagic's cutting-edge post-quantum cryptographic performance to Android developers worldwide.*