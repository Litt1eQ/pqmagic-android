package com.littleq.pqmagic.exception;

/**
 * Base exception for all PQMagic operations.
 * This is the root of the PQMagic exception hierarchy.
 */
public class PQMagicException extends Exception {
    
    private final ErrorCode errorCode;
    
    public enum ErrorCode {
        UNKNOWN_ERROR(0, "Unknown error"),
        LIBRARY_NOT_INITIALIZED(1, "PQMagic library not initialized"),
        INVALID_PARAMETER(2, "Invalid parameter provided"),
        MEMORY_ALLOCATION_FAILED(3, "Memory allocation failed"),
        ALGORITHM_NOT_SUPPORTED(4, "Algorithm not supported"),
        ALGORITHM_DISABLED(5, "Algorithm is disabled"),
        NATIVE_OPERATION_FAILED(6, "Native operation failed");
        
        private final int code;
        private final String description;
        
        ErrorCode(int code, String description) {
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
    
    public PQMagicException(String message) {
        super(message);
        this.errorCode = ErrorCode.UNKNOWN_ERROR;
    }
    
    public PQMagicException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = ErrorCode.UNKNOWN_ERROR;
    }
    
    public PQMagicException(ErrorCode errorCode) {
        super(errorCode.getDescription());
        this.errorCode = errorCode;
    }
    
    public PQMagicException(ErrorCode errorCode, String additionalMessage) {
        super(errorCode.getDescription() + ": " + additionalMessage);
        this.errorCode = errorCode;
    }
    
    public PQMagicException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getDescription(), cause);
        this.errorCode = errorCode;
    }
    
    public PQMagicException(ErrorCode errorCode, String additionalMessage, Throwable cause) {
        super(errorCode.getDescription() + ": " + additionalMessage, cause);
        this.errorCode = errorCode;
    }
    
    public ErrorCode getErrorCode() {
        return errorCode;
    }
    
    public int getErrorCodeValue() {
        return errorCode.getCode();
    }
}