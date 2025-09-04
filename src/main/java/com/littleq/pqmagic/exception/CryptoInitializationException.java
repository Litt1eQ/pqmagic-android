package com.littleq.pqmagic.exception;

/**
 * Exception thrown when the PQMagic library fails to initialize.
 */
public class CryptoInitializationException extends PQMagicException {
    
    public CryptoInitializationException(String message) {
        super(ErrorCode.LIBRARY_NOT_INITIALIZED, message);
    }
    
    public CryptoInitializationException(String message, Throwable cause) {
        super(ErrorCode.LIBRARY_NOT_INITIALIZED, message, cause);
    }
    
    public CryptoInitializationException(Throwable cause) {
        super(ErrorCode.LIBRARY_NOT_INITIALIZED, cause);
    }
}