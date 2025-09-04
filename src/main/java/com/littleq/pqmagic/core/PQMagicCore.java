package com.littleq.pqmagic.core;

import com.littleq.pqmagic.exception.CryptoInitializationException;
import com.littleq.pqmagic.exception.PQMagicException;

/**
 * Core interface for PQMagic library operations.
 * This interface provides the main entry point for library initialization and basic operations.
 */
public interface PQMagicCore {
    
    /**
     * Initialize the PQMagic library.
     * This must be called before any other operations.
     * 
     * @throws CryptoInitializationException if initialization fails
     */
    void initialize() throws CryptoInitializationException;
    
    /**
     * Check if the library is initialized.
     * 
     * @return true if the library is initialized, false otherwise
     */
    boolean isInitialized();
    
    /**
     * Get the library version information.
     * 
     * @return version information string
     * @throws PQMagicException if the library is not initialized
     */
    String getVersionInfo() throws PQMagicException;
    
    /**
     * Cleanup library resources.
     * Should be called when the library is no longer needed.
     */
    void cleanup();
    
    /**
     * Get all available KEM algorithm names.
     * 
     * @return array of KEM algorithm names
     * @throws PQMagicException if the library is not initialized
     */
    String[] getAvailableKemAlgorithms() throws PQMagicException;
    
    /**
     * Get all available signature algorithm names.
     * 
     * @return array of signature algorithm names
     * @throws PQMagicException if the library is not initialized
     */
    String[] getAvailableSignatureAlgorithms() throws PQMagicException;
    
    /**
     * Check if a KEM algorithm is enabled.
     * 
     * @param algorithmName the algorithm name to check
     * @return true if the algorithm is enabled, false otherwise
     * @throws PQMagicException if the library is not initialized
     */
    boolean isKemAlgorithmEnabled(String algorithmName) throws PQMagicException;
    
    /**
     * Check if a signature algorithm is enabled.
     * 
     * @param algorithmName the algorithm name to check
     * @return true if the algorithm is enabled, false otherwise
     * @throws PQMagicException if the library is not initialized
     */
    boolean isSignatureAlgorithmEnabled(String algorithmName) throws PQMagicException;
}