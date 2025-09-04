package com.littleq.pqmagic.exception;

/**
 * Exception thrown when a requested cryptographic algorithm is not supported or disabled.
 */
public class AlgorithmNotSupportedException extends PQMagicException {
    
    private final String algorithmName;
    private final AlgorithmType algorithmType;
    
    public enum AlgorithmType {
        KEM, SIGNATURE, UNKNOWN
    }
    
    public AlgorithmNotSupportedException(String algorithmName, AlgorithmType algorithmType) {
        super(ErrorCode.ALGORITHM_NOT_SUPPORTED, 
              String.format("%s algorithm '%s' is not supported", 
                          algorithmType.name().toLowerCase(), algorithmName));
        this.algorithmName = algorithmName;
        this.algorithmType = algorithmType;
    }
    
    public AlgorithmNotSupportedException(String algorithmName, AlgorithmType algorithmType, String reason) {
        super(ErrorCode.ALGORITHM_NOT_SUPPORTED, 
              String.format("%s algorithm '%s' is not supported: %s", 
                          algorithmType.name().toLowerCase(), algorithmName, reason));
        this.algorithmName = algorithmName;
        this.algorithmType = algorithmType;
    }
    
    public AlgorithmNotSupportedException(String algorithmName, AlgorithmType algorithmType, Throwable cause) {
        super(ErrorCode.ALGORITHM_NOT_SUPPORTED, 
              String.format("%s algorithm '%s' is not supported", 
                          algorithmType.name().toLowerCase(), algorithmName), cause);
        this.algorithmName = algorithmName;
        this.algorithmType = algorithmType;
    }
    
    public String getAlgorithmName() {
        return algorithmName;
    }
    
    public AlgorithmType getAlgorithmType() {
        return algorithmType;
    }
}