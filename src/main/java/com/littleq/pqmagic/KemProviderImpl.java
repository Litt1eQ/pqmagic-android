package com.littleq.pqmagic;

import com.littleq.pqmagic.core.PQMagicCore;
import com.littleq.pqmagic.kem.KemProvider;
import com.littleq.pqmagic.kem.KemAlgorithm;
import com.littleq.pqmagic.kem.KemKeyPair;
import com.littleq.pqmagic.kem.EncapsulationResult;
import com.littleq.pqmagic.exception.KemException;
import com.littleq.pqmagic.exception.AlgorithmNotSupportedException;
import com.littleq.pqmagic.exception.PQMagicException;

/**
 * Implementation of KemProvider interface.
 * This class handles all KEM (Key Encapsulation Mechanism) operations.
 */
class KemProviderImpl implements KemProvider {
    
    private final PQMagicCore core;
    
    public KemProviderImpl(PQMagicCore core) {
        this.core = core;
    }
    
    @Override
    public KemAlgorithm getAlgorithmInfo(String algorithmName) 
            throws AlgorithmNotSupportedException, PQMagicException {
        
        validateAlgorithmName(algorithmName);
        
        if (!core.isKemAlgorithmEnabled(algorithmName)) {
            throw new AlgorithmNotSupportedException(algorithmName, 
                    AlgorithmNotSupportedException.AlgorithmType.KEM);
        }
        
        try {
            KemAlgorithmInfo info = nativeGetKemInfo(algorithmName);
            if (info == null) {
                throw new AlgorithmNotSupportedException(algorithmName, 
                        AlgorithmNotSupportedException.AlgorithmType.KEM, 
                        "No information available");
            }
            return new KemAlgorithmImpl(info);
            
        } catch (Exception e) {
            if (e instanceof AlgorithmNotSupportedException) {
                throw e;
            }
            throw new PQMagicException(PQMagicException.ErrorCode.NATIVE_OPERATION_FAILED,
                                     "Failed to get KEM algorithm info", e);
        }
    }
    
    @Override
    public KemKeyPair generateKeyPair(String algorithmName) 
            throws AlgorithmNotSupportedException, KemException, PQMagicException {
        
        validateAlgorithmName(algorithmName);
        
        if (!core.isKemAlgorithmEnabled(algorithmName)) {
            throw new AlgorithmNotSupportedException(algorithmName, 
                    AlgorithmNotSupportedException.AlgorithmType.KEM);
        }
        
        try {
            byte[][] keyPair = nativeKemGenerateKeyPair(algorithmName);
            if (keyPair == null || keyPair.length != 2 || 
                keyPair[0] == null || keyPair[1] == null) {
                throw new KemException(KemException.KemErrorCode.KEY_GENERATION_FAILED, 
                                     "Native key generation returned invalid result");
            }
            
            return new KemKeyPair(keyPair[0], keyPair[1], algorithmName);
            
        } catch (Exception e) {
            if (e instanceof AlgorithmNotSupportedException || e instanceof KemException) {
                throw e;
            }
            throw new KemException(KemException.KemErrorCode.KEY_GENERATION_FAILED, 
                                 "Native key generation failed", e);
        }
    }
    
    @Override
    public EncapsulationResult encapsulate(String algorithmName, byte[] publicKey) 
            throws AlgorithmNotSupportedException, KemException, PQMagicException {
        
        validateAlgorithmName(algorithmName);
        validatePublicKey(publicKey);
        
        if (!core.isKemAlgorithmEnabled(algorithmName)) {
            throw new AlgorithmNotSupportedException(algorithmName, 
                    AlgorithmNotSupportedException.AlgorithmType.KEM);
        }
        
        try {
            byte[][] result = nativeKemEncapsulate(algorithmName, publicKey);
            if (result == null || result.length != 2 || 
                result[0] == null || result[1] == null) {
                throw new KemException(KemException.KemErrorCode.ENCAPSULATION_FAILED, 
                                     "Native encapsulation returned invalid result");
            }
            
            return new EncapsulationResult(result[0], result[1], algorithmName);
            
        } catch (Exception e) {
            if (e instanceof AlgorithmNotSupportedException || e instanceof KemException) {
                throw e;
            }
            throw new KemException(KemException.KemErrorCode.ENCAPSULATION_FAILED, 
                                 "Native encapsulation failed", e);
        }
    }
    
    @Override
    public byte[] decapsulate(String algorithmName, byte[] ciphertext, byte[] privateKey) 
            throws AlgorithmNotSupportedException, KemException, PQMagicException {
        
        validateAlgorithmName(algorithmName);
        validateCiphertext(ciphertext);
        validatePrivateKey(privateKey);
        
        if (!core.isKemAlgorithmEnabled(algorithmName)) {
            throw new AlgorithmNotSupportedException(algorithmName, 
                    AlgorithmNotSupportedException.AlgorithmType.KEM);
        }
        
        try {
            byte[] sharedSecret = nativeKemDecapsulate(algorithmName, ciphertext, privateKey);
            if (sharedSecret == null) {
                throw new KemException(KemException.KemErrorCode.DECAPSULATION_FAILED, 
                                     "Native decapsulation returned null");
            }
            
            return sharedSecret;
            
        } catch (Exception e) {
            if (e instanceof AlgorithmNotSupportedException || e instanceof KemException) {
                throw e;
            }
            throw new KemException(KemException.KemErrorCode.DECAPSULATION_FAILED, 
                                 "Native decapsulation failed", e);
        }
    }
    
    @Override
    public String[] getAvailableAlgorithms() throws PQMagicException {
        return core.getAvailableKemAlgorithms();
    }
    
    @Override
    public boolean isAlgorithmEnabled(String algorithmName) throws PQMagicException {
        return core.isKemAlgorithmEnabled(algorithmName);
    }
    
    // Validation methods
    private void validateAlgorithmName(String algorithmName) throws PQMagicException {
        if (algorithmName == null || algorithmName.trim().isEmpty()) {
            throw new PQMagicException(PQMagicException.ErrorCode.INVALID_PARAMETER,
                                     "Algorithm name cannot be null or empty");
        }
    }
    
    private void validatePublicKey(byte[] publicKey) throws KemException {
        if (publicKey == null || publicKey.length == 0) {
            throw new KemException(KemException.KemErrorCode.INVALID_PUBLIC_KEY, 
                                 "Public key cannot be null or empty");
        }
    }
    
    private void validatePrivateKey(byte[] privateKey) throws KemException {
        if (privateKey == null || privateKey.length == 0) {
            throw new KemException(KemException.KemErrorCode.INVALID_PRIVATE_KEY, 
                                 "Private key cannot be null or empty");
        }
    }
    
    private void validateCiphertext(byte[] ciphertext) throws KemException {
        if (ciphertext == null || ciphertext.length == 0) {
            throw new KemException(KemException.KemErrorCode.INVALID_CIPHERTEXT, 
                                 "Ciphertext cannot be null or empty");
        }
    }
    
    // Native methods
    private static native KemAlgorithmInfo nativeGetKemInfo(String algorithmName);
    private static native byte[][] nativeKemGenerateKeyPair(String algorithmName);
    private static native byte[][] nativeKemEncapsulate(String algorithmName, byte[] publicKey);
    private static native byte[] nativeKemDecapsulate(String algorithmName, byte[] ciphertext, byte[] privateKey);
    
    // Helper classes for native data exchange
    public static class KemAlgorithmInfo {
        public final String name;
        public final String version;
        public final int nistLevel;
        public final boolean indCca;
        public final int publicKeyLength;
        public final int secretKeyLength;
        public final int ciphertextLength;
        public final int sharedSecretLength;
        
        public KemAlgorithmInfo(String name, String version, int nistLevel, boolean indCca,
                               int publicKeyLength, int secretKeyLength, 
                               int ciphertextLength, int sharedSecretLength) {
            this.name = name;
            this.version = version;
            this.nistLevel = nistLevel;
            this.indCca = indCca;
            this.publicKeyLength = publicKeyLength;
            this.secretKeyLength = secretKeyLength;
            this.ciphertextLength = ciphertextLength;
            this.sharedSecretLength = sharedSecretLength;
        }
    }
    
    // Implementation of KemAlgorithm interface
    private static class KemAlgorithmImpl implements KemAlgorithm {
        private final KemAlgorithmInfo info;
        
        public KemAlgorithmImpl(KemAlgorithmInfo info) {
            this.info = info;
        }
        
        @Override
        public String getName() {
            return info.name;
        }
        
        @Override
        public String getVersion() {
            return info.version;
        }
        
        @Override
        public int getNistLevel() {
            return info.nistLevel;
        }
        
        @Override
        public boolean isEnabled() {
            try {
                return PQMagic.isKemAlgorithmEnabled(info.name);
            } catch (Exception e) {
                return false;
            }
        }
        
        @Override
        public String getInfo() {
            return String.format("KEM Algorithm: %s v%s, NIST Level %d, IND-CCA: %s, " +
                               "Key sizes: pub=%d, sec=%d, ct=%d, ss=%d bytes", 
                               info.name, info.version, info.nistLevel, info.indCca,
                               info.publicKeyLength, info.secretKeyLength,
                               info.ciphertextLength, info.sharedSecretLength);
        }
        
        @Override
        public int getPublicKeyLength() {
            return info.publicKeyLength;
        }
        
        @Override
        public int getSecretKeyLength() {
            return info.secretKeyLength;
        }
        
        @Override
        public int getCiphertextLength() {
            return info.ciphertextLength;
        }
        
        @Override
        public int getSharedSecretLength() {
            return info.sharedSecretLength;
        }
        
        @Override
        public boolean hasIndCcaSecurity() {
            return info.indCca;
        }
    }
}