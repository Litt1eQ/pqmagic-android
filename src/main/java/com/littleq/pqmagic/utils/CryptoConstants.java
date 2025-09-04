package com.littleq.pqmagic.utils;

/**
 * Constants and configurations for PQMagic cryptographic operations.
 */
public final class CryptoConstants {
    
    private CryptoConstants() {
        // Utility class - prevent instantiation
    }
    
    /**
     * KEM algorithm names as defined in the PQMagic library.
     */
    public static final class KemAlgorithms {
        private KemAlgorithms() {}
        
        // ML-KEM (NIST standard)
        public static final String ML_KEM_512 = "ML-KEM-512";
        public static final String ML_KEM_768 = "ML-KEM-768";
        public static final String ML_KEM_1024 = "ML-KEM-1024";
        
        // Kyber (original)
        public static final String KYBER_512 = "Kyber512";
        public static final String KYBER_768 = "Kyber768";
        public static final String KYBER_1024 = "Kyber1024";
        
        // AIGIS-ENC algorithms
        public static final String AIGIS_ENC_1 = "AIGIS-ENC-1";
        public static final String AIGIS_ENC_2 = "AIGIS-ENC-2";
        public static final String AIGIS_ENC_3 = "AIGIS-ENC-3";
        public static final String AIGIS_ENC_4 = "AIGIS-ENC-4";
    }
    
    /**
     * Signature algorithm names as defined in the PQMagic library.
     */
    public static final class SigAlgorithms {
        private SigAlgorithms() {}
        
        // ML-DSA (NIST standard)
        public static final String ML_DSA_44 = "ML-DSA-44";
        public static final String ML_DSA_65 = "ML-DSA-65";
        public static final String ML_DSA_87 = "ML-DSA-87";
        
        // Dilithium (original)
        public static final String DILITHIUM_2 = "Dilithium2";
        public static final String DILITHIUM_3 = "Dilithium3";
        public static final String DILITHIUM_5 = "Dilithium5";
        
        // SLH-DSA (SPHINCS+ NIST standard)
        public static final String SLH_DSA_SHA2_128F = "SLH-DSA-SHA2-128f";
        public static final String SLH_DSA_SHA2_128S = "SLH-DSA-SHA2-128s";
        public static final String SLH_DSA_SHA2_192F = "SLH-DSA-SHA2-192f";
        public static final String SLH_DSA_SHA2_192S = "SLH-DSA-SHA2-192s";
        public static final String SLH_DSA_SHA2_256F = "SLH-DSA-SHA2-256f";
        public static final String SLH_DSA_SHA2_256S = "SLH-DSA-SHA2-256s";
        public static final String SLH_DSA_SHAKE_128F = "SLH-DSA-SHAKE-128f";
        public static final String SLH_DSA_SHAKE_128S = "SLH-DSA-SHAKE-128s";
        public static final String SLH_DSA_SHAKE_192F = "SLH-DSA-SHAKE-192f";
        public static final String SLH_DSA_SHAKE_192S = "SLH-DSA-SHAKE-192s";
        public static final String SLH_DSA_SHAKE_256F = "SLH-DSA-SHAKE-256f";
        public static final String SLH_DSA_SHAKE_256S = "SLH-DSA-SHAKE-256s";
        public static final String SLH_DSA_SM3_128F = "SLH-DSA-SM3-128f";
        public static final String SLH_DSA_SM3_128S = "SLH-DSA-SM3-128s";
        
        // SPHINCS-Alpha
        public static final String SPHINCS_A_SHA2_128F = "SPHINCS-A-SHA2-128f";
        public static final String SPHINCS_A_SHA2_128S = "SPHINCS-A-SHA2-128s";
        public static final String SPHINCS_A_SHA2_192F = "SPHINCS-A-SHA2-192f";
        public static final String SPHINCS_A_SHA2_192S = "SPHINCS-A-SHA2-192s";
        public static final String SPHINCS_A_SHA2_256F = "SPHINCS-A-SHA2-256f";
        public static final String SPHINCS_A_SHA2_256S = "SPHINCS-A-SHA2-256s";
        public static final String SPHINCS_A_SHAKE_128F = "SPHINCS-A-SHAKE-128f";
        public static final String SPHINCS_A_SHAKE_128S = "SPHINCS-A-SHAKE-128s";
        public static final String SPHINCS_A_SHAKE_192F = "SPHINCS-A-SHAKE-192f";
        public static final String SPHINCS_A_SHAKE_192S = "SPHINCS-A-SHAKE-192s";
        public static final String SPHINCS_A_SHAKE_256F = "SPHINCS-A-SHAKE-256f";
        public static final String SPHINCS_A_SHAKE_256S = "SPHINCS-A-SHAKE-256s";
        public static final String SPHINCS_A_SM3_128F = "SPHINCS-A-SM3-128f";
        public static final String SPHINCS_A_SM3_128S = "SPHINCS-A-SM3-128s";
        
        // AIGIS-SIG algorithms
        public static final String AIGIS_SIG_1 = "AIGIS-SIG-1";
        public static final String AIGIS_SIG_2 = "AIGIS-SIG-2";
        public static final String AIGIS_SIG_3 = "AIGIS-SIG-3";
    }
    
    /**
     * Security levels defined by NIST for post-quantum cryptography.
     */
    public static final class SecurityLevels {
        private SecurityLevels() {}
        
        /** Category 1: Same security as AES-128 */
        public static final int LEVEL_1 = 1;
        
        /** Category 2: Same security as SHA-256/SHA3-256 */
        public static final int LEVEL_2 = 2;
        
        /** Category 3: Same security as AES-192 */
        public static final int LEVEL_3 = 3;
        
        /** Category 4: Same security as SHA-384/SHA3-384 */
        public static final int LEVEL_4 = 4;
        
        /** Category 5: Same security as AES-256 */
        public static final int LEVEL_5 = 5;
    }
    
    /**
     * Configuration constants.
     */
    public static final class Config {
        private Config() {}
        
        /** Default maximum message length for signature operations */
        public static final int DEFAULT_MAX_MESSAGE_LENGTH = 1024 * 1024; // 1MB
        
        /** Default maximum context string length */
        public static final int DEFAULT_MAX_CONTEXT_LENGTH = 255;
        
        /** Default key generation timeout in milliseconds */
        public static final int DEFAULT_KEY_GEN_TIMEOUT_MS = 30000; // 30 seconds
    }
}