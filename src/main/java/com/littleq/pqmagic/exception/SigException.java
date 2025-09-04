package com.littleq.pqmagic.exception;

/**
 * Base exception for digital signature operations.
 */
public class SigException extends PQMagicException {
    
    public enum SigErrorCode {
        KEY_GENERATION_FAILED(200, "Signature key generation failed"),
        SIGNING_FAILED(201, "Message signing failed"),
        VERIFICATION_FAILED(202, "Signature verification failed"),
        INVALID_PUBLIC_KEY(203, "Invalid signature public key"),
        INVALID_PRIVATE_KEY(204, "Invalid signature private key"),
        INVALID_SIGNATURE(205, "Invalid signature"),
        MESSAGE_TOO_LONG(206, "Message too long for signature algorithm"),
        KEY_SIZE_MISMATCH(207, "Signature key size mismatch"),
        SIGNATURE_SIZE_MISMATCH(208, "Signature size mismatch"),
        CONTEXT_TOO_LONG(209, "Context string too long");
        
        private final int code;
        private final String description;
        
        SigErrorCode(int code, String description) {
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
    
    private final SigErrorCode sigErrorCode;
    
    public SigException(String message) {
        super(message);
        this.sigErrorCode = null;
    }
    
    public SigException(String message, Throwable cause) {
        super(message, cause);
        this.sigErrorCode = null;
    }
    
    public SigException(SigErrorCode sigErrorCode) {
        super(sigErrorCode.getDescription());
        this.sigErrorCode = sigErrorCode;
    }
    
    public SigException(SigErrorCode sigErrorCode, String additionalMessage) {
        super(sigErrorCode.getDescription() + ": " + additionalMessage);
        this.sigErrorCode = sigErrorCode;
    }
    
    public SigException(SigErrorCode sigErrorCode, Throwable cause) {
        super(sigErrorCode.getDescription(), cause);
        this.sigErrorCode = sigErrorCode;
    }
    
    public SigException(SigErrorCode sigErrorCode, String additionalMessage, Throwable cause) {
        super(sigErrorCode.getDescription() + ": " + additionalMessage, cause);
        this.sigErrorCode = sigErrorCode;
    }
    
    public SigErrorCode getSigErrorCode() {
        return sigErrorCode;
    }
    
    public int getSigErrorCodeValue() {
        return sigErrorCode != null ? sigErrorCode.getCode() : -1;
    }
}