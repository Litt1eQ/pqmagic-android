package com.littleq.pqmagic;

import com.littleq.pqmagic.core.PQMagicCore;
import com.littleq.pqmagic.exception.CryptoInitializationException;
import com.littleq.pqmagic.exception.PQMagicException;

/**
 * Implementation of PqMagicCore interface.
 * This class handles the native library initialization and basic operations.
 */
class PQMagicCoreImpl implements PQMagicCore {
    
    private volatile boolean initialized = false;
    
    @Override
    public void initialize() throws CryptoInitializationException {
        if (initialized) {
            return; // Already initialized
        }
        
        try {
            boolean success = nativeInitialize();
            if (!success) {
                throw new CryptoInitializationException("Native library initialization failed");
            }
            initialized = true;
            
        } catch (UnsatisfiedLinkError e) {
            throw new CryptoInitializationException("Failed to load native library", e);
        } catch (Exception e) {
            throw new CryptoInitializationException("Unexpected error during initialization", e);
        }
    }
    
    @Override
    public boolean isInitialized() {
        return initialized;
    }
    
    @Override
    public String getVersionInfo() throws PQMagicException {
        checkInitialized();
        try {
            return nativeGetVersionInfo();
        } catch (Exception e) {
            throw new PQMagicException(PQMagicException.ErrorCode.NATIVE_OPERATION_FAILED,
                                     "Failed to get version info", e);
        }
    }
    
    @Override
    public void cleanup() {
        if (initialized) {
            try {
                nativeCleanup();
            } catch (Exception e) {
                // Ignore cleanup exceptions
            }
            initialized = false;
        }
    }
    
    @Override
    public String[] getAvailableKemAlgorithms() throws PQMagicException {
        checkInitialized();
        try {
            return nativeGetAvailableKemAlgorithms();
        } catch (Exception e) {
            throw new PQMagicException(PQMagicException.ErrorCode.NATIVE_OPERATION_FAILED,
                                     "Failed to get available KEM algorithms", e);
        }
    }
    
    @Override
    public String[] getAvailableSignatureAlgorithms() throws PQMagicException {
        checkInitialized();
        try {
            return nativeGetAvailableSignatureAlgorithms();
        } catch (Exception e) {
            throw new PQMagicException(PQMagicException.ErrorCode.NATIVE_OPERATION_FAILED,
                                     "Failed to get available signature algorithms", e);
        }
    }
    
    @Override
    public boolean isKemAlgorithmEnabled(String algorithmName) throws PQMagicException {
        checkInitialized();
        if (algorithmName == null) {
            throw new PQMagicException(PQMagicException.ErrorCode.INVALID_PARAMETER,
                                     "Algorithm name cannot be null");
        }
        
        try {
            return nativeIsKemAlgorithmEnabled(algorithmName);
        } catch (Exception e) {
            throw new PQMagicException(PQMagicException.ErrorCode.NATIVE_OPERATION_FAILED,
                                     "Failed to check KEM algorithm status", e);
        }
    }
    
    @Override
    public boolean isSignatureAlgorithmEnabled(String algorithmName) throws PQMagicException {
        checkInitialized();
        if (algorithmName == null) {
            throw new PQMagicException(PQMagicException.ErrorCode.INVALID_PARAMETER,
                                     "Algorithm name cannot be null");
        }
        
        try {
            return nativeIsSignatureAlgorithmEnabled(algorithmName);
        } catch (Exception e) {
            throw new PQMagicException(PQMagicException.ErrorCode.NATIVE_OPERATION_FAILED,
                                     "Failed to check signature algorithm status", e);
        }
    }
    
    /**
     * Check if the core is initialized and throw exception if not.
     */
    private void checkInitialized() throws PQMagicException {
        if (!initialized) {
            throw new PQMagicException(PQMagicException.ErrorCode.LIBRARY_NOT_INITIALIZED);
        }
    }
    
    // Native methods
    private static native boolean nativeInitialize();
    private static native void nativeCleanup();
    private static native String nativeGetVersionInfo();
    private static native String[] nativeGetAvailableKemAlgorithms();
    private static native String[] nativeGetAvailableSignatureAlgorithms();
    private static native boolean nativeIsKemAlgorithmEnabled(String algorithmName);
    private static native boolean nativeIsSignatureAlgorithmEnabled(String algorithmName);
}