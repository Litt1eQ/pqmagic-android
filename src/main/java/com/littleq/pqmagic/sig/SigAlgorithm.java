package com.littleq.pqmagic.sig;

import com.littleq.pqmagic.core.CryptoAlgorithm;

/**
 * Interface for digital signature algorithms.
 */
public interface SigAlgorithm extends CryptoAlgorithm {
    
    /**
     * Get the public key length in bytes.
     * @return public key length
     */
    int getPublicKeyLength();
    
    /**
     * Get the secret key length in bytes.
     * @return secret key length
     */
    int getSecretKeyLength();
    
    /**
     * Get the signature length in bytes.
     * @return signature length
     */
    int getSignatureLength();
    
    /**
     * Get the maximum context string length for context-aware algorithms.
     * @return maximum context string length, or 0 if context is not supported
     */
    int getMaxContextLength();
    
    /**
     * Check if the algorithm supports context strings.
     * @return true if context is supported, false otherwise
     */
    boolean supportsContext();
    
    /**
     * Check if the algorithm is pre-hash safe (can sign pre-hashed messages).
     * @return true if pre-hash safe, false otherwise
     */
    boolean isPreHashSafe();
}