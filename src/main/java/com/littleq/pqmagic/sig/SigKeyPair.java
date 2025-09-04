package com.littleq.pqmagic.sig;

import java.util.Arrays;

/**
 * Represents a signature key pair containing public and private keys.
 * This class ensures defensive copying to prevent external modification of key material.
 */
public final class SigKeyPair {
    
    private final byte[] publicKey;
    private final byte[] privateKey;
    private final String algorithmName;
    
    /**
     * Create a new signature key pair.
     * 
     * @param publicKey the public key bytes (will be copied)
     * @param privateKey the private key bytes (will be copied)
     * @param algorithmName the algorithm name
     * @throws IllegalArgumentException if keys are null or empty
     */
    public SigKeyPair(byte[] publicKey, byte[] privateKey, String algorithmName) {
        if (publicKey == null || publicKey.length == 0) {
            throw new IllegalArgumentException("Public key cannot be null or empty");
        }
        if (privateKey == null || privateKey.length == 0) {
            throw new IllegalArgumentException("Private key cannot be null or empty");
        }
        if (algorithmName == null || algorithmName.trim().isEmpty()) {
            throw new IllegalArgumentException("Algorithm name cannot be null or empty");
        }
        
        // Defensive copying
        this.publicKey = Arrays.copyOf(publicKey, publicKey.length);
        this.privateKey = Arrays.copyOf(privateKey, privateKey.length);
        this.algorithmName = algorithmName;
    }
    
    /**
     * Get the public key.
     * 
     * @return a copy of the public key bytes
     */
    public byte[] getPublicKey() {
        return Arrays.copyOf(publicKey, publicKey.length);
    }
    
    /**
     * Get the private key.
     * 
     * @return a copy of the private key bytes
     */
    public byte[] getPrivateKey() {
        return Arrays.copyOf(privateKey, privateKey.length);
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
     * Get the public key length.
     * 
     * @return the public key length in bytes
     */
    public int getPublicKeyLength() {
        return publicKey.length;
    }
    
    /**
     * Get the private key length.
     * 
     * @return the private key length in bytes
     */
    public int getPrivateKeyLength() {
        return privateKey.length;
    }
    
    /**
     * Clear the key material from memory.
     * This should be called when the key pair is no longer needed.
     */
    public void clear() {
        Arrays.fill(publicKey, (byte) 0);
        Arrays.fill(privateKey, (byte) 0);
    }
    
    @Override
    public String toString() {
        return String.format("SigKeyPair{algorithm='%s', publicKeyLength=%d, privateKeyLength=%d}", 
                           algorithmName, publicKey.length, privateKey.length);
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