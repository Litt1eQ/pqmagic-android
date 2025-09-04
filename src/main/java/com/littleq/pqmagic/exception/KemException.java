package com.littleq.pqmagic.exception;

/**
 * Base exception for KEM (Key Encapsulation Mechanism) operations.
 */
public class KemException extends PQMagicException {
    
    public enum KemErrorCode {
        KEY_GENERATION_FAILED(100, "KEM key generation failed"),
        ENCAPSULATION_FAILED(101, "KEM encapsulation failed"),
        DECAPSULATION_FAILED(102, "KEM decapsulation failed"),
        INVALID_PUBLIC_KEY(103, "Invalid KEM public key"),
        INVALID_PRIVATE_KEY(104, "Invalid KEM private key"),
        INVALID_CIPHERTEXT(105, "Invalid KEM ciphertext"),
        KEY_SIZE_MISMATCH(106, "KEM key size mismatch"),
        CIPHERTEXT_SIZE_MISMATCH(107, "KEM ciphertext size mismatch");
        
        private final int code;
        private final String description;
        
        KemErrorCode(int code, String description) {
            this.code = code;
            this.description = description;
        }
        
        public int getCode() {
            return code;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    private final KemErrorCode kemErrorCode;
    
    public KemException(String message) {
        super(message);
        this.kemErrorCode = null;
    }
    
    public KemException(String message, Throwable cause) {
        super(message, cause);
        this.kemErrorCode = null;
    }
    
    public KemException(KemErrorCode kemErrorCode) {
        super(kemErrorCode.getDescription());
        this.kemErrorCode = kemErrorCode;
    }
    
    public KemException(KemErrorCode kemErrorCode, String additionalMessage) {
        super(kemErrorCode.getDescription() + ": " + additionalMessage);
        this.kemErrorCode = kemErrorCode;
    }
    
    public KemException(KemErrorCode kemErrorCode, Throwable cause) {
        super(kemErrorCode.getDescription(), cause);
        this.kemErrorCode = kemErrorCode;
    }
    
    public KemException(KemErrorCode kemErrorCode, String additionalMessage, Throwable cause) {
        super(kemErrorCode.getDescription() + ": " + additionalMessage, cause);
        this.kemErrorCode = kemErrorCode;
    }
    
    public KemErrorCode getKemErrorCode() {
        return kemErrorCode;
    }
    
    public int getKemErrorCodeValue() {
        return kemErrorCode != null ? kemErrorCode.getCode() : -1;
    }
}