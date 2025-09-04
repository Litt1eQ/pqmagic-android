package com.littleq.pqmagic;

import com.littleq.pqmagic.core.PQMagicCore;
import com.littleq.pqmagic.exception.CryptoInitializationException;
import com.littleq.pqmagic.exception.PQMagicException;
import com.littleq.pqmagic.kem.KemProvider;
import com.littleq.pqmagic.sig.SigProvider;
import com.littleq.pqmagic.utils.SecurityLevelUtils;

/**
 * Main facade for PQMagic Android library.
 * 
 * This class provides the primary interface for post-quantum cryptographic operations,
 * including KEM (Key Encapsulation Mechanism) and digital signature algorithms.
 * 
 * The library follows a clean architecture with separated concerns:
 * - Core library management
 * - KEM operations via KemProvider
 * - Signature operations via SigProvider
 * - Utility functions and algorithm recommendations
 * 
 * Usage:
 * 1. Initialize the library: PQMagic.initialize()
 * 2. Get providers: PQMagic.getKemProvider(), PQMagic.getSigProvider()
 * 3. Use providers for cryptographic operations
 * 4. Clean up: PQMagic.cleanup()
 */
public final class PQMagic {
    
    static {
        System.loadLibrary("pqmagic");
    }
    
    private static volatile boolean initialized = false;
    private static volatile PQMagicCore core = null;
    private static volatile KemProvider kemProvider = null;
    private static volatile SigProvider sigProvider = null;
    
    // Prevent instantiation
    private PQMagic() {}
    
    /**
     * Initialize the PQMagic library.
     * This must be called before any cryptographic operations.
     * 
     * @throws CryptoInitializationException if initialization fails
     */
    public static synchronized void initialize() throws CryptoInitializationException {
        if (initialized) {
            return; // Already initialized
        }
        
        try {
            core = new PQMagicCoreImpl();
            core.initialize();
            
            kemProvider = new KemProviderImpl(core);
            sigProvider = new SigProviderImpl(core);
            
            initialized = true;
            
        } catch (Exception e) {
            cleanup();
            throw new CryptoInitializationException("Failed to initialize PQMagic library", e);
        }
    }
    
    /**
     * Check if the library is initialized.
     * 
     * @return true if initialized, false otherwise
     */
    public static boolean isInitialized() {
        return initialized && core != null && core.isInitialized();
    }
    
    /**
     * Get the library version information.
     * 
     * @return version information string
     * @throws PQMagicException if the library is not initialized
     */
    public static String getVersionInfo() throws PQMagicException {
        ensureInitialized();
        return core.getVersionInfo();
    }
    
    /**
     * Get the KEM provider for KEM operations.
     * 
     * @return KEM provider instance
     * @throws PQMagicException if the library is not initialized
     */
    public static KemProvider getKemProvider() throws PQMagicException {
        ensureInitialized();
        return kemProvider;
    }
    
    /**
     * Get the signature provider for signature operations.
     * 
     * @return signature provider instance
     * @throws PQMagicException if the library is not initialized
     */
    public static SigProvider getSigProvider() throws PQMagicException {
        ensureInitialized();
        return sigProvider;
    }
    
    /**
     * Get the core library interface.
     * 
     * @return core library interface
     * @throws PQMagicException if the library is not initialized
     */
    public static PQMagicCore getCore() throws PQMagicException {
        ensureInitialized();
        return core;
    }
    
    /**
     * Get all available KEM algorithm names.
     * 
     * @return array of KEM algorithm names
     * @throws PQMagicException if the library is not initialized
     */
    public static String[] getAvailableKemAlgorithms() throws PQMagicException {
        ensureInitialized();
        return core.getAvailableKemAlgorithms();
    }
    
    /**
     * Get all available signature algorithm names.
     * 
     * @return array of signature algorithm names
     * @throws PQMagicException if the library is not initialized
     */
    public static String[] getAvailableSignatureAlgorithms() throws PQMagicException {
        ensureInitialized();
        return core.getAvailableSignatureAlgorithms();
    }
    
    /**
     * Check if a KEM algorithm is enabled.
     * 
     * @param algorithmName the algorithm name to check
     * @return true if the algorithm is enabled, false otherwise
     * @throws PQMagicException if the library is not initialized
     */
    public static boolean isKemAlgorithmEnabled(String algorithmName) throws PQMagicException {
        ensureInitialized();
        return core.isKemAlgorithmEnabled(algorithmName);
    }
    
    /**
     * Check if a signature algorithm is enabled.
     * 
     * @param algorithmName the algorithm name to check
     * @return true if the algorithm is enabled, false otherwise
     * @throws PQMagicException if the library is not initialized
     */
    public static boolean isSignatureAlgorithmEnabled(String algorithmName) throws PQMagicException {
        ensureInitialized();
        return core.isSignatureAlgorithmEnabled(algorithmName);
    }
    
    /**
     * Get recommended KEM algorithm for a given security level.
     * 
     * @param securityLevel the desired security level (1, 3, or 5)
     * @return the recommended KEM algorithm name
     * @throws IllegalArgumentException if security level is invalid
     */
    public static String getRecommendedKemAlgorithm(int securityLevel) {
        return SecurityLevelUtils.getRecommendedKemAlgorithm(securityLevel);
    }
    
    /**
     * Get recommended signature algorithm for a given security level.
     * 
     * @param securityLevel the desired security level (2, 3, or 5)
     * @return the recommended signature algorithm name
     * @throws IllegalArgumentException if security level is invalid
     */
    public static String getRecommendedSigAlgorithm(int securityLevel) {
        return SecurityLevelUtils.getRecommendedSigAlgorithm(securityLevel);
    }
    
    /**
     * Clean up library resources.
     * Should be called when the library is no longer needed.
     * After calling this method, initialize() must be called again before using the library.
     */
    public static synchronized void cleanup() {
        initialized = false;
        
        if (core != null) {
            try {
                core.cleanup();
            } catch (Exception e) {
                // Ignore cleanup exceptions
            }
            core = null;
        }
        
        kemProvider = null;
        sigProvider = null;
    }
    
    /**
     * Ensure the library is initialized, throwing an exception if not.
     * 
     * @throws PQMagicException if the library is not initialized
     */
    private static void ensureInitialized() throws PQMagicException {
        if (!initialized || core == null) {
            throw new PQMagicException(PQMagicException.ErrorCode.LIBRARY_NOT_INITIALIZED);
        }
    }
}