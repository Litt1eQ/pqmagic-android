package com.littleq.pqmagic.core;

/**
 * Base interface for all cryptographic algorithms in PQMagic.
 */
public interface CryptoAlgorithm {
    
    /**
     * Get the algorithm name.
     * @return The algorithm name
     */
    String getName();
    
    /**
     * Get the algorithm version.
     * @return The algorithm version
     */
    String getVersion();
    
    /**
     * Get the NIST security level.
     * @return The NIST security level (1, 3, or 5)
     */
    int getNistLevel();
    
    /**
     * Check if the algorithm is enabled.
     * @return true if the algorithm is enabled, false otherwise
     */
    boolean isEnabled();
    
    /**
     * Get additional algorithm-specific information.
     * @return Algorithm information as a formatted string
     */
    String getInfo();
}