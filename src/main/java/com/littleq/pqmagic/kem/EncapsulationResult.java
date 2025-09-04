package com.littleq.pqmagic.kem;

import java.util.Arrays;

/**
 * Represents the result of a KEM encapsulation operation.
 * Contains the ciphertext and shared secret.
 */
public final class EncapsulationResult {
    
    private final byte[] ciphertext;
    private final byte[] sharedSecret;
    private final String algorithmName;
    
    /**
     * Create a new encapsulation result.
     * 
     * @param ciphertext the ciphertext bytes (will be copied)
     * @param sharedSecret the shared secret bytes (will be copied)
     * @param algorithmName the algorithm name
     * @throws IllegalArgumentException if parameters are null or empty
     */
    public EncapsulationResult(byte[] ciphertext, byte[] sharedSecret, String algorithmName) {
        if (ciphertext == null || ciphertext.length == 0) {
            throw new IllegalArgumentException("Ciphertext cannot be null or empty");
        }
        if (sharedSecret == null || sharedSecret.length == 0) {
            throw new IllegalArgumentException("Shared secret cannot be null or empty");
        }
        if (algorithmName == null || algorithmName.trim().isEmpty()) {
            throw new IllegalArgumentException("Algorithm name cannot be null or empty");
        }
        
        // Defensive copying
        this.ciphertext = Arrays.copyOf(ciphertext, ciphertext.length);
        this.sharedSecret = Arrays.copyOf(sharedSecret, sharedSecret.length);
        this.algorithmName = algorithmName;
    }
    
    /**
     * Get the ciphertext.
     * 
     * @return a copy of the ciphertext bytes
     */
    public byte[] getCiphertext() {
        return Arrays.copyOf(ciphertext, ciphertext.length);
    }
    
    /**
     * Get the shared secret.
     * 
     * @return a copy of the shared secret bytes
     */
    public byte[] getSharedSecret() {
        return Arrays.copyOf(sharedSecret, sharedSecret.length);
    }
    
    /**
     * Get the algorithm name.
     * 
     * @return the algorithm name
     */
    public String getAlgorithmName() {
        return algorithmName;
    }
    
    /**
     * Get the ciphertext length.
     * 
     * @return the ciphertext length in bytes
     */
    public int getCiphertextLength() {
        return ciphertext.length;
    }
    
    /**
     * Get the shared secret length.
     * 
     * @return the shared secret length in bytes
     */
    public int getSharedSecretLength() {
        return sharedSecret.length;
    }
    
    /**
     * Clear the sensitive data from memory.
     * This should be called when the result is no longer needed.
     */
    public void clear() {
        Arrays.fill(ciphertext, (byte) 0);
        Arrays.fill(sharedSecret, (byte) 0);
    }
    
    @Override
    public String toString() {
        return String.format("EncapsulationResult{algorithm='%s', ciphertextLength=%d, sharedSecretLength=%d}", 
                           algorithmName, ciphertext.length, sharedSecret.length);
    }
    
    @Override
    protected void finalize() throws Throwable {
        try {
            clear();
        } finally {
            super.finalize();
        }
    }
}