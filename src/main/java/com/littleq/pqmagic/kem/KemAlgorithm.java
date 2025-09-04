package com.littleq.pqmagic.kem;

import com.littleq.pqmagic.core.CryptoAlgorithm;

/**
 * Interface for Key Encapsulation Mechanism (KEM) algorithms.
 */
public interface KemAlgorithm extends CryptoAlgorithm {
    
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
     * Get the ciphertext length in bytes.
     * @return ciphertext length
     */
    int getCiphertextLength();
    
    /**
     * Get the shared secret length in bytes.
     * @return shared secret length
     */
    int getSharedSecretLength();
    
    /**
     * Check if the algorithm provides IND-CCA security.
     * @return true if IND-CCA secure, false otherwise
     */
    boolean hasIndCcaSecurity();
}