package com.littleq.pqmagic.sig;

import java.util.Arrays;

/**
 * Represents the result of a signature operation.
 * Contains the signature bytes and metadata.
 */
public final class SignatureResult {
    
    private final byte[] signature;
    private final String algorithmName;
    private final String context;
    
    /**
     * Create a new signature result.
     * 
     * @param signature the signature bytes (will be copied)
     * @param algorithmName the algorithm name
     * @param context the context string (can be null)
     * @throws IllegalArgumentException if signature or algorithm name are null/empty
     */
    public SignatureResult(byte[] signature, String algorithmName, String context) {
        if (signature == null || signature.length == 0) {
            throw new IllegalArgumentException("Signature cannot be null or empty");
        }
        if (algorithmName == null || algorithmName.trim().isEmpty()) {
            throw new IllegalArgumentException("Algorithm name cannot be null or empty");
        }
        
        // Defensive copying
        this.signature = Arrays.copyOf(signature, signature.length);
        this.algorithmName = algorithmName;
        this.context = context;
    }
    
    /**
     * Create a new signature result without context.
     * 
     * @param signature the signature bytes (will be copied)
     * @param algorithmName the algorithm name
     * @throws IllegalArgumentException if signature or algorithm name are null/empty
     */
    public SignatureResult(byte[] signature, String algorithmName) {
        this(signature, algorithmName, null);
    }
    
    /**
     * Get the signature.
     * 
     * @return a copy of the signature bytes
     */
    public byte[] getSignature() {
        return Arrays.copyOf(signature, signature.length);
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
     * Get the context string.
     * 
     * @return the context string, or null if no context was used
     */
    public String getContext() {
        return context;
    }
    
    /**
     * Check if a context was used.
     * 
     * @return true if context is present, false otherwise
     */
    public boolean hasContext() {
        return context != null && !context.isEmpty();
    }
    
    /**
     * Get the signature length.
     * 
     * @return the signature length in bytes
     */
    public int getSignatureLength() {
        return signature.length;
    }
    
    /**
     * Clear the signature data from memory.
     * This should be called when the result is no longer needed.
     */
    public void clear() {
        Arrays.fill(signature, (byte) 0);
    }
    
    @Override
    public String toString() {
        return String.format("SignatureResult{algorithm='%s', signatureLength=%d, hasContext=%s}", 
                           algorithmName, signature.length, hasContext());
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