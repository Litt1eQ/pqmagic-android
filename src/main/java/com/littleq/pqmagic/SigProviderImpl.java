package com.littleq.pqmagic;

import com.littleq.pqmagic.core.PQMagicCore;
import com.littleq.pqmagic.sig.SigProvider;
import com.littleq.pqmagic.sig.SigAlgorithm;
import com.littleq.pqmagic.sig.SigKeyPair;
import com.littleq.pqmagic.sig.SignatureResult;
import com.littleq.pqmagic.exception.SigException;
import com.littleq.pqmagic.exception.AlgorithmNotSupportedException;
import com.littleq.pqmagic.exception.PQMagicException;
import com.littleq.pqmagic.utils.CryptoConstants;

import java.nio.charset.StandardCharsets;

/**
 * Implementation of SigProvider interface.
 * This class handles all digital signature operations.
 */
class SigProviderImpl implements SigProvider {
    
    private final PQMagicCore core;
    
    public SigProviderImpl(PQMagicCore core) {
        this.core = core;
    }
    
    @Override
    public SigAlgorithm getAlgorithmInfo(String algorithmName) 
            throws AlgorithmNotSupportedException, PQMagicException {
        
        validateAlgorithmName(algorithmName);
        
        if (!core.isSignatureAlgorithmEnabled(algorithmName)) {
            throw new AlgorithmNotSupportedException(algorithmName, 
                    AlgorithmNotSupportedException.AlgorithmType.SIGNATURE);
        }
        
        try {
            SigAlgorithmInfo info = nativeGetSigInfo(algorithmName);
            if (info == null) {
                throw new AlgorithmNotSupportedException(algorithmName, 
                        AlgorithmNotSupportedException.AlgorithmType.SIGNATURE, 
                        "No information available");
            }
            return new SigAlgorithmImpl(info);
            
        } catch (Exception e) {
            if (e instanceof AlgorithmNotSupportedException) {
                throw e;
            }
            throw new PQMagicException(PQMagicException.ErrorCode.NATIVE_OPERATION_FAILED,
                                     "Failed to get signature algorithm info", e);
        }
    }
    
    @Override
    public SigKeyPair generateKeyPair(String algorithmName) 
            throws AlgorithmNotSupportedException, SigException, PQMagicException {
        
        validateAlgorithmName(algorithmName);
        
        if (!core.isSignatureAlgorithmEnabled(algorithmName)) {
            throw new AlgorithmNotSupportedException(algorithmName, 
                    AlgorithmNotSupportedException.AlgorithmType.SIGNATURE);
        }
        
        try {
            byte[][] keyPair = nativeSigGenerateKeyPair(algorithmName);
            if (keyPair == null || keyPair.length != 2 || 
                keyPair[0] == null || keyPair[1] == null) {
                throw new SigException(SigException.SigErrorCode.KEY_GENERATION_FAILED, 
                                     "Native key generation returned invalid result");
            }
            
            return new SigKeyPair(keyPair[0], keyPair[1], algorithmName);
            
        } catch (Exception e) {
            if (e instanceof AlgorithmNotSupportedException || e instanceof SigException) {
                throw e;
            }
            throw new SigException(SigException.SigErrorCode.KEY_GENERATION_FAILED, 
                                 "Native key generation failed", e);
        }
    }
    
    @Override
    public SignatureResult sign(String algorithmName, byte[] message, byte[] privateKey) 
            throws AlgorithmNotSupportedException, SigException, PQMagicException {
        
        return signWithContext(algorithmName, message, privateKey, null);
    }
    
    @Override
    public SignatureResult signWithContext(String algorithmName, byte[] message, 
                                          byte[] privateKey, String context) 
            throws AlgorithmNotSupportedException, SigException, PQMagicException {
        
        validateAlgorithmName(algorithmName);
        validateMessage(message);
        validatePrivateKey(privateKey);
        
        if (!core.isSignatureAlgorithmEnabled(algorithmName)) {
            throw new AlgorithmNotSupportedException(algorithmName, 
                    AlgorithmNotSupportedException.AlgorithmType.SIGNATURE);
        }
        
        // Check context support and validate context
        boolean supportsContext = nativeSigSupportsContext(algorithmName);
        if (context != null && !context.isEmpty() && !supportsContext) {
            throw new SigException(SigException.SigErrorCode.CONTEXT_TOO_LONG, 
                                 "Algorithm does not support context strings");
        }
        
        if (context != null && context.getBytes(StandardCharsets.UTF_8).length > 
            CryptoConstants.Config.DEFAULT_MAX_CONTEXT_LENGTH) {
            throw new SigException(SigException.SigErrorCode.CONTEXT_TOO_LONG, 
                                 "Context string too long");
        }
        
        try {
            byte[] signature;
            if (context != null && !context.isEmpty() && supportsContext) {
                signature = nativeSigSignWithContext(algorithmName, message, 
                                                   context.getBytes(StandardCharsets.UTF_8), privateKey);
            } else {
                signature = nativeSigSign(algorithmName, message, privateKey);
            }
            
            if (signature == null) {
                throw new SigException(SigException.SigErrorCode.SIGNING_FAILED, 
                                     "Native signing returned null");
            }
            
            return new SignatureResult(signature, algorithmName, context);
            
        } catch (Exception e) {
            if (e instanceof AlgorithmNotSupportedException || e instanceof SigException) {
                throw e;
            }
            throw new SigException(SigException.SigErrorCode.SIGNING_FAILED, 
                                 "Native signing failed", e);
        }
    }
    
    @Override
    public boolean verify(String algorithmName, byte[] message, byte[] signature, byte[] publicKey) 
            throws AlgorithmNotSupportedException, SigException, PQMagicException {
        
        return verifyWithContext(algorithmName, message, signature, publicKey, null);
    }
    
    @Override
    public boolean verifyWithContext(String algorithmName, byte[] message, byte[] signature, 
                                   byte[] publicKey, String context) 
            throws AlgorithmNotSupportedException, SigException, PQMagicException {
        
        validateAlgorithmName(algorithmName);
        validateMessage(message);
        validateSignature(signature);
        validatePublicKey(publicKey);
        
        if (!core.isSignatureAlgorithmEnabled(algorithmName)) {
            throw new AlgorithmNotSupportedException(algorithmName, 
                    AlgorithmNotSupportedException.AlgorithmType.SIGNATURE);
        }
        
        // Check context support
        boolean supportsContext = nativeSigSupportsContext(algorithmName);
        if (context != null && !context.isEmpty() && !supportsContext) {
            throw new SigException(SigException.SigErrorCode.CONTEXT_TOO_LONG, 
                                 "Algorithm does not support context strings");
        }
        
        try {
            if (context != null && !context.isEmpty() && supportsContext) {
                return nativeSigVerifyWithContext(algorithmName, message, signature, 
                                                context.getBytes(StandardCharsets.UTF_8), publicKey);
            } else {
                return nativeSigVerify(algorithmName, message, signature, publicKey);
            }
            
        } catch (Exception e) {
            if (e instanceof AlgorithmNotSupportedException || e instanceof SigException) {
                throw e;
            }
            throw new SigException(SigException.SigErrorCode.VERIFICATION_FAILED, 
                                 "Native verification failed", e);
        }
    }
    
    @Override
    public String[] getAvailableAlgorithms() throws PQMagicException {
        return core.getAvailableSignatureAlgorithms();
    }
    
    @Override
    public boolean isAlgorithmEnabled(String algorithmName) throws PQMagicException {
        return core.isSignatureAlgorithmEnabled(algorithmName);
    }
    
    // Validation methods
    private void validateAlgorithmName(String algorithmName) throws PQMagicException {
        if (algorithmName == null || algorithmName.trim().isEmpty()) {
            throw new PQMagicException(PQMagicException.ErrorCode.INVALID_PARAMETER,
                                     "Algorithm name cannot be null or empty");
        }
    }
    
    private void validateMessage(byte[] message) throws SigException {
        if (message == null) {
            throw new SigException(SigException.SigErrorCode.SIGNING_FAILED, 
                                 "Message cannot be null");
        }
        if (message.length > CryptoConstants.Config.DEFAULT_MAX_MESSAGE_LENGTH) {
            throw new SigException(SigException.SigErrorCode.MESSAGE_TOO_LONG, 
                                 "Message too long");
        }
    }
    
    private void validatePrivateKey(byte[] privateKey) throws SigException {
        if (privateKey == null || privateKey.length == 0) {
            throw new SigException(SigException.SigErrorCode.INVALID_PRIVATE_KEY, 
                                 "Private key cannot be null or empty");
        }
    }
    
    private void validatePublicKey(byte[] publicKey) throws SigException {
        if (publicKey == null || publicKey.length == 0) {
            throw new SigException(SigException.SigErrorCode.INVALID_PUBLIC_KEY, 
                                 "Public key cannot be null or empty");
        }
    }
    
    private void validateSignature(byte[] signature) throws SigException {
        if (signature == null || signature.length == 0) {
            throw new SigException(SigException.SigErrorCode.INVALID_SIGNATURE, 
                                 "Signature cannot be null or empty");
        }
    }
    
    // Native methods
    private static native SigAlgorithmInfo nativeGetSigInfo(String algorithmName);
    private static native byte[][] nativeSigGenerateKeyPair(String algorithmName);
    private static native byte[] nativeSigSign(String algorithmName, byte[] message, byte[] privateKey);
    private static native byte[] nativeSigSignWithContext(String algorithmName, byte[] message, 
                                                        byte[] context, byte[] privateKey);
    private static native boolean nativeSigVerify(String algorithmName, byte[] message, 
                                                byte[] signature, byte[] publicKey);
    private static native boolean nativeSigVerifyWithContext(String algorithmName, byte[] message, 
                                                           byte[] signature, byte[] context, byte[] publicKey);
    private static native boolean nativeSigSupportsContext(String algorithmName);
    
    // Helper classes for native data exchange
    public static class SigAlgorithmInfo {
        public final String name;
        public final String version;
        public final int nistLevel;
        public final boolean eufCma;
        public final boolean sufCma;
        public final boolean contextSupport;
        public final int publicKeyLength;
        public final int secretKeyLength;
        public final int signatureLength;
        public final int maxContextLength;
        public final boolean preHashSafe;
        
        public SigAlgorithmInfo(String name, String version, int nistLevel, boolean eufCma,
                               boolean sufCma, boolean contextSupport, int publicKeyLength,
                               int secretKeyLength, int signatureLength, int maxContextLength,
                               boolean preHashSafe) {
            this.name = name;
            this.version = version;
            this.nistLevel = nistLevel;
            this.eufCma = eufCma;
            this.sufCma = sufCma;
            this.contextSupport = contextSupport;
            this.publicKeyLength = publicKeyLength;
            this.secretKeyLength = secretKeyLength;
            this.signatureLength = signatureLength;
            this.maxContextLength = maxContextLength;
            this.preHashSafe = preHashSafe;
        }
    }
    
    // Implementation of SigAlgorithm interface
    private static class SigAlgorithmImpl implements SigAlgorithm {
        private final SigAlgorithmInfo info;
        
        public SigAlgorithmImpl(SigAlgorithmInfo info) {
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
                return PQMagic.isSignatureAlgorithmEnabled(info.name);
            } catch (Exception e) {
                return false;
            }
        }
        
        @Override
        public String getInfo() {
            return String.format("Signature Algorithm: %s v%s, NIST Level %d, " +
                               "EUF-CMA: %s, Context: %s, Key sizes: pub=%d, sec=%d, sig=%d bytes", 
                               info.name, info.version, info.nistLevel, info.eufCma,
                               info.contextSupport, info.publicKeyLength, info.secretKeyLength,
                               info.signatureLength);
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
        public int getSignatureLength() {
            return info.signatureLength;
        }
        
        @Override
        public int getMaxContextLength() {
            return info.maxContextLength;
        }
        
        @Override
        public boolean supportsContext() {
            return info.contextSupport;
        }
        
        @Override
        public boolean isPreHashSafe() {
            return info.preHashSafe;
        }
    }
}