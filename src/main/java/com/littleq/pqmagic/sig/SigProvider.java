package com.littleq.pqmagic.sig;

import com.littleq.pqmagic.exception.SigException;
import com.littleq.pqmagic.exception.AlgorithmNotSupportedException;
import com.littleq.pqmagic.exception.PQMagicException;

/**
 * Provider interface for digital signature operations.
 * This interface defines all signature-related operations in a unified way.
 */
public interface SigProvider {
    
    /**
     * Get information about a signature algorithm.
     * 
     * @param algorithmName the algorithm name
     * @return signature algorithm information
     * @throws AlgorithmNotSupportedException if the algorithm is not supported
     * @throws PQMagicException if the library is not initialized or other error occurs
     */
    SigAlgorithm getAlgorithmInfo(String algorithmName) 
            throws AlgorithmNotSupportedException, PQMagicException;
    
    /**
     * Generate a new signature key pair.
     * 
     * @param algorithmName the algorithm name
     * @return a new key pair
     * @throws AlgorithmNotSupportedException if the algorithm is not supported
     * @throws SigException if key generation fails
     * @throws PQMagicException if the library is not initialized or other error occurs
     */
    SigKeyPair generateKeyPair(String algorithmName) 
            throws AlgorithmNotSupportedException, SigException, PQMagicException;
    
    /**
     * Sign a message using the given private key.
     * 
     * @param algorithmName the algorithm name
     * @param message the message to sign
     * @param privateKey the private key bytes
     * @return signature result
     * @throws AlgorithmNotSupportedException if the algorithm is not supported
     * @throws SigException if signing fails
     * @throws PQMagicException if the library is not initialized or other error occurs
     */
    SignatureResult sign(String algorithmName, byte[] message, byte[] privateKey) 
            throws AlgorithmNotSupportedException, SigException, PQMagicException;
    
    /**
     * Sign a message using the given private key with context.
     * 
     * @param algorithmName the algorithm name
     * @param message the message to sign
     * @param privateKey the private key bytes
     * @param context the context string
     * @return signature result
     * @throws AlgorithmNotSupportedException if the algorithm is not supported
     * @throws SigException if signing fails or context is not supported
     * @throws PQMagicException if the library is not initialized or other error occurs
     */
    SignatureResult signWithContext(String algorithmName, byte[] message, byte[] privateKey, String context) 
            throws AlgorithmNotSupportedException, SigException, PQMagicException;
    
    /**
     * Verify a signature using the given public key.
     * 
     * @param algorithmName the algorithm name
     * @param message the original message
     * @param signature the signature bytes
     * @param publicKey the public key bytes
     * @return true if signature is valid, false otherwise
     * @throws AlgorithmNotSupportedException if the algorithm is not supported
     * @throws SigException if verification fails due to invalid parameters
     * @throws PQMagicException if the library is not initialized or other error occurs
     */
    boolean verify(String algorithmName, byte[] message, byte[] signature, byte[] publicKey) 
            throws AlgorithmNotSupportedException, SigException, PQMagicException;
    
    /**
     * Verify a signature using the given public key with context.
     * 
     * @param algorithmName the algorithm name
     * @param message the original message
     * @param signature the signature bytes
     * @param publicKey the public key bytes
     * @param context the context string
     * @return true if signature is valid, false otherwise
     * @throws AlgorithmNotSupportedException if the algorithm is not supported
     * @throws SigException if verification fails due to invalid parameters or context not supported
     * @throws PQMagicException if the library is not initialized or other error occurs
     */
    boolean verifyWithContext(String algorithmName, byte[] message, byte[] signature, byte[] publicKey, String context) 
            throws AlgorithmNotSupportedException, SigException, PQMagicException;
    
    /**
     * Get all available signature algorithms.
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