package com.littleq.pqmagic.utils;

import com.littleq.pqmagic.exception.AlgorithmNotSupportedException;

/**
 * Utility class for security level operations and algorithm recommendations.
 */
public final class SecurityLevelUtils {
    
    private SecurityLevelUtils() {
        // Utility class - prevent instantiation
    }
    
    /**
     * Get recommended KEM algorithm for a given security level.
     * 
     * @param securityLevel the desired security level (1, 3, or 5)
     * @return the recommended KEM algorithm name
     * @throws IllegalArgumentException if security level is invalid
     */
    public static String getRecommendedKemAlgorithm(int securityLevel) {
        switch (securityLevel) {
            case CryptoConstants.SecurityLevels.LEVEL_1:
                return CryptoConstants.KemAlgorithms.ML_KEM_512;
            case CryptoConstants.SecurityLevels.LEVEL_3:
                return CryptoConstants.KemAlgorithms.ML_KEM_768;
            case CryptoConstants.SecurityLevels.LEVEL_5:
                return CryptoConstants.KemAlgorithms.ML_KEM_1024;
            default:
                throw new IllegalArgumentException("Invalid security level: " + securityLevel + 
                                                 ". Supported levels are 1, 3, and 5.");
        }
    }
    
    /**
     * Get recommended signature algorithm for a given security level.
     * 
     * @param securityLevel the desired security level (2, 3, or 5)
     * @return the recommended signature algorithm name
     * @throws IllegalArgumentException if security level is invalid
     */
    public static String getRecommendedSigAlgorithm(int securityLevel) {
        switch (securityLevel) {
            case CryptoConstants.SecurityLevels.LEVEL_2:
                return CryptoConstants.SigAlgorithms.ML_DSA_44;
            case CryptoConstants.SecurityLevels.LEVEL_3:
                return CryptoConstants.SigAlgorithms.ML_DSA_65;
            case CryptoConstants.SecurityLevels.LEVEL_5:
                return CryptoConstants.SigAlgorithms.ML_DSA_87;
            default:
                throw new IllegalArgumentException("Invalid security level: " + securityLevel + 
                                                 ". Supported levels are 2, 3, and 5.");
        }
    }
    
    /**
     * Get the security level for a KEM algorithm.
     * 
     * @param algorithmName the algorithm name
     * @return the security level
     * @throws AlgorithmNotSupportedException if the algorithm is not recognized
     */
    public static int getKemSecurityLevel(String algorithmName) throws AlgorithmNotSupportedException {
        if (algorithmName == null) {
            throw new AlgorithmNotSupportedException("null", AlgorithmNotSupportedException.AlgorithmType.KEM);
        }
        
        // ML-KEM algorithms
        if (CryptoConstants.KemAlgorithms.ML_KEM_512.equals(algorithmName) ||
            CryptoConstants.KemAlgorithms.KYBER_512.equals(algorithmName)) {
            return CryptoConstants.SecurityLevels.LEVEL_1;
        }
        if (CryptoConstants.KemAlgorithms.ML_KEM_768.equals(algorithmName) ||
            CryptoConstants.KemAlgorithms.KYBER_768.equals(algorithmName)) {
            return CryptoConstants.SecurityLevels.LEVEL_3;
        }
        if (CryptoConstants.KemAlgorithms.ML_KEM_1024.equals(algorithmName) ||
            CryptoConstants.KemAlgorithms.KYBER_1024.equals(algorithmName)) {
            return CryptoConstants.SecurityLevels.LEVEL_5;
        }
        
        // AIGIS-ENC algorithms (security levels vary)
        if (CryptoConstants.KemAlgorithms.AIGIS_ENC_1.equals(algorithmName)) {
            return CryptoConstants.SecurityLevels.LEVEL_1;
        }
        if (CryptoConstants.KemAlgorithms.AIGIS_ENC_2.equals(algorithmName)) {
            return CryptoConstants.SecurityLevels.LEVEL_3;
        }
        if (CryptoConstants.KemAlgorithms.AIGIS_ENC_3.equals(algorithmName) ||
            CryptoConstants.KemAlgorithms.AIGIS_ENC_4.equals(algorithmName)) {
            return CryptoConstants.SecurityLevels.LEVEL_5;
        }
        
        throw new AlgorithmNotSupportedException(algorithmName, AlgorithmNotSupportedException.AlgorithmType.KEM);
    }
    
    /**
     * Get the security level for a signature algorithm.
     * 
     * @param algorithmName the algorithm name
     * @return the security level
     * @throws AlgorithmNotSupportedException if the algorithm is not recognized
     */
    public static int getSigSecurityLevel(String algorithmName) throws AlgorithmNotSupportedException {
        if (algorithmName == null) {
            throw new AlgorithmNotSupportedException("null", AlgorithmNotSupportedException.AlgorithmType.SIGNATURE);
        }
        
        // ML-DSA algorithms
        if (CryptoConstants.SigAlgorithms.ML_DSA_44.equals(algorithmName) ||
            CryptoConstants.SigAlgorithms.DILITHIUM_2.equals(algorithmName)) {
            return CryptoConstants.SecurityLevels.LEVEL_2;
        }
        if (CryptoConstants.SigAlgorithms.ML_DSA_65.equals(algorithmName) ||
            CryptoConstants.SigAlgorithms.DILITHIUM_3.equals(algorithmName)) {
            return CryptoConstants.SecurityLevels.LEVEL_3;
        }
        if (CryptoConstants.SigAlgorithms.ML_DSA_87.equals(algorithmName) ||
            CryptoConstants.SigAlgorithms.DILITHIUM_5.equals(algorithmName)) {
            return CryptoConstants.SecurityLevels.LEVEL_5;
        }
        
        // SLH-DSA algorithms
        if (algorithmName.contains("128")) {
            return CryptoConstants.SecurityLevels.LEVEL_1;
        }
        if (algorithmName.contains("192")) {
            return CryptoConstants.SecurityLevels.LEVEL_3;
        }
        if (algorithmName.contains("256")) {
            return CryptoConstants.SecurityLevels.LEVEL_5;
        }
        
        // AIGIS-SIG algorithms
        if (CryptoConstants.SigAlgorithms.AIGIS_SIG_1.equals(algorithmName)) {
            return CryptoConstants.SecurityLevels.LEVEL_2;
        }
        if (CryptoConstants.SigAlgorithms.AIGIS_SIG_2.equals(algorithmName)) {
            return CryptoConstants.SecurityLevels.LEVEL_3;
        }
        if (CryptoConstants.SigAlgorithms.AIGIS_SIG_3.equals(algorithmName)) {
            return CryptoConstants.SecurityLevels.LEVEL_5;
        }
        
        throw new AlgorithmNotSupportedException(algorithmName, AlgorithmNotSupportedException.AlgorithmType.SIGNATURE);
    }
    
    /**
     * Check if two algorithms have compatible security levels for hybrid usage.
     * 
     * @param kemAlgorithm the KEM algorithm name
     * @param sigAlgorithm the signature algorithm name
     * @return true if the algorithms have compatible security levels
     */
    public static boolean areAlgorithmsCompatible(String kemAlgorithm, String sigAlgorithm) {
        try {
            int kemLevel = getKemSecurityLevel(kemAlgorithm);
            int sigLevel = getSigSecurityLevel(sigAlgorithm);
            
            // Consider algorithms compatible if their security levels are within 1 level
            return Math.abs(kemLevel - sigLevel) <= 1;
            
        } catch (AlgorithmNotSupportedException e) {
            return false;
        }
    }
    
    /**
     * Get a description of what a security level means.
     * 
     * @param securityLevel the security level
     * @return a description of the security level
     */
    public static String getSecurityLevelDescription(int securityLevel) {
        switch (securityLevel) {
            case CryptoConstants.SecurityLevels.LEVEL_1:
                return "Security equivalent to AES-128 (128-bit security)";
            case CryptoConstants.SecurityLevels.LEVEL_2:
                return "Security equivalent to SHA-256/SHA3-256";
            case CryptoConstants.SecurityLevels.LEVEL_3:
                return "Security equivalent to AES-192 (192-bit security)";
            case CryptoConstants.SecurityLevels.LEVEL_4:
                return "Security equivalent to SHA-384/SHA3-384";
            case CryptoConstants.SecurityLevels.LEVEL_5:
                return "Security equivalent to AES-256 (256-bit security)";
            default:
                return "Unknown security level: " + securityLevel;
        }
    }
}