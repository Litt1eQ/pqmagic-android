package com.littleq.pqmagic.kem;

import com.littleq.pqmagic.exception.KemException;
import com.littleq.pqmagic.exception.AlgorithmNotSupportedException;
import com.littleq.pqmagic.exception.PQMagicException;

/**
 * Provider interface for KEM operations.
 * This interface defines all KEM-related operations in a unified way.
 */
public interface KemProvider {
    
    /**
     * Get information about a KEM algorithm.
     * 
     * @param algorithmName the algorithm name
     * @return KEM algorithm information
     * @throws AlgorithmNotSupportedException if the algorithm is not supported
     * @throws PQMagicException if the library is not initialized or other error occurs
     */
    KemAlgorithm getAlgorithmInfo(String algorithmName) 
            throws AlgorithmNotSupportedException, PQMagicException;
    
    /**
     * Generate a new KEM key pair.
     * 
     * @param algorithmName the algorithm name
     * @return a new key pair
     * @throws AlgorithmNotSupportedException if the algorithm is not supported
     * @throws KemException if key generation fails
     * @throws PQMagicException if the library is not initialized or other error occurs
     */
    KemKeyPair generateKeyPair(String algorithmName) 
            throws AlgorithmNotSupportedException, KemException, PQMagicException;
    
    /**
     * Encapsulate a shared secret using the given public key.
     * 
     * @param algorithmName the algorithm name
     * @param publicKey the public key bytes
     * @return encapsulation result containing ciphertext and shared secret
     * @throws AlgorithmNotSupportedException if the algorithm is not supported
     * @throws KemException if encapsulation fails
     * @throws PQMagicException if the library is not initialized or other error occurs
     */
    EncapsulationResult encapsulate(String algorithmName, byte[] publicKey) 
            throws AlgorithmNotSupportedException, KemException, PQMagicException;
    
    /**
     * Decapsulate a shared secret using the given private key and ciphertext.
     * 
     * @param algorithmName the algorithm name
     * @param ciphertext the ciphertext bytes
     * @param privateKey the private key bytes
     * @return the decapsulated shared secret
     * @throws AlgorithmNotSupportedException if the algorithm is not supported
     * @throws KemException if decapsulation fails
     * @throws PQMagicException if the library is not initialized or other error occurs
     */
    byte[] decapsulate(String algorithmName, byte[] ciphertext, byte[] privateKey) 
            throws AlgorithmNotSupportedException, KemException, PQMagicException;
    
    /**
     * Get all available KEM algorithms.
     * 
     * @return array of algorithm names
     * @throws PQMagicException if the library is not initialized or other error occurs
     */
    String[] getAvailableAlgorithms() throws PQMagicException;
    
    /**
     * Check if an algorithm is enabled.
     * 
     * @param algorithmName the algorithm name
     * @return true if enabled, false otherwise
     * @throws PQMagicException if the library is not initialized or other error occurs
     */
    boolean isAlgorithmEnabled(String algorithmName) throws PQMagicException;
}