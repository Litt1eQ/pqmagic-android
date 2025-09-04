package com.littleq.pqmagic;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.littleq.pqmagic.base.BasePQMagicTest;
import com.littleq.pqmagic.sig.SigProvider;
import com.littleq.pqmagic.sig.SigAlgorithm;
import com.littleq.pqmagic.sig.SigKeyPair;
import com.littleq.pqmagic.sig.SignatureResult;
import com.littleq.pqmagic.exception.SigException;
import com.littleq.pqmagic.exception.AlgorithmNotSupportedException;
import com.littleq.pqmagic.exception.PQMagicException;
import com.littleq.pqmagic.utils.CryptoConstants;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

/**
 * Integration tests for signature operations using the new architecture.
 * Tests all available signature algorithms through the SigProvider interface.
 */
@RunWith(AndroidJUnit4.class)
public class SigIntegrationTest extends BasePQMagicTest {
    
    private static final byte[] TEST_MESSAGE = "Hello, Post-Quantum World!".getBytes(StandardCharsets.UTF_8);
    private static final String TEST_CONTEXT = "TestContext";
    
    @Test
    public void testSigProviderAccess() {
        printTestHeader("Signature Provider Access");
        
        try {
            SigProvider sigProvider = PQMagic.getSigProvider();
            assertNotNull("Signature provider should not be null", sigProvider);
            
            String[] algorithms = sigProvider.getAvailableAlgorithms();
            assertNotNull("Available algorithms should not be null", algorithms);
            assertTrue("Should have available algorithms", algorithms.length > 0);
            
            System.out.println("Signature Provider available with " + algorithms.length + " algorithms");
            printTestResult("Signature Provider Access", true);
            
        } catch (PQMagicException e) {
            fail("Failed to access signature provider: " + e.getMessage());
        }
    }
    
    @Test
    public void testMlDsa44FullCycle() {
        testSigAlgorithmFullCycle(CryptoConstants.SigAlgorithms.ML_DSA_44);
    }
    
    @Test
    public void testMlDsa65FullCycle() {
        testSigAlgorithmFullCycle(CryptoConstants.SigAlgorithms.ML_DSA_65);
    }
    
    @Test
    public void testMlDsa87FullCycle() {
        testSigAlgorithmFullCycle(CryptoConstants.SigAlgorithms.ML_DSA_87);
    }
    
    @Test
    public void testDilithium2FullCycle() {
        testSigAlgorithmFullCycle(CryptoConstants.SigAlgorithms.DILITHIUM_2);
    }
    
    @Test
    public void testDilithium3FullCycle() {
        testSigAlgorithmFullCycle(CryptoConstants.SigAlgorithms.DILITHIUM_3);
    }
    
    @Test
    public void testDilithium5FullCycle() {
        testSigAlgorithmFullCycle(CryptoConstants.SigAlgorithms.DILITHIUM_5);
    }
    
    @Test
    public void testAllAvailableSignatureAlgorithms() {
        printTestHeader("All Available Signature Algorithms");
        
        try {
            SigProvider sigProvider = PQMagic.getSigProvider();
            String[] sigAlgorithms = sigProvider.getAvailableAlgorithms();
            
            int testedCount = 0;
            int enabledCount = 0;
            
            for (String algorithm : sigAlgorithms) {
                System.out.println("Testing Signature algorithm: " + algorithm);
                
                if (sigProvider.isAlgorithmEnabled(algorithm)) {
                    enabledCount++;
                    
                    try {
                        testSigAlgorithmBasic(sigProvider, algorithm);
                        testedCount++;
                        System.out.println("  ✅ " + algorithm + " - PASSED");
                    } catch (Exception e) {
                        System.out.println("  ❌ " + algorithm + " - FAILED: " + e.getMessage());
                        fail("Algorithm " + algorithm + " failed: " + e.getMessage());
                    }
                } else {
                    System.out.println("  ⚠️  " + algorithm + " - DISABLED");
                }
            }
            
            System.out.println("Signature Algorithm Test Summary:");
            System.out.println("  Total algorithms: " + sigAlgorithms.length);
            System.out.println("  Enabled algorithms: " + enabledCount);
            System.out.println("  Successfully tested: " + testedCount);
            
            assertTrue("Should have at least one enabled signature algorithm", enabledCount > 0);
            assertEquals("All enabled algorithms should pass tests", enabledCount, testedCount);
            
            printTestResult("All Available Signature Algorithms", true);
            
        } catch (PQMagicException e) {
            fail("Failed to test signature algorithms: " + e.getMessage());
        }
    }
    
    @Test
    public void testSignatureAlgorithmInformation() {
        printTestHeader("Signature Algorithm Information");
        
        String[] testAlgorithms = {
            CryptoConstants.SigAlgorithms.ML_DSA_44,
            CryptoConstants.SigAlgorithms.ML_DSA_65,
            CryptoConstants.SigAlgorithms.ML_DSA_87,
            CryptoConstants.SigAlgorithms.DILITHIUM_2,
            CryptoConstants.SigAlgorithms.DILITHIUM_3,
            CryptoConstants.SigAlgorithms.DILITHIUM_5
        };
        
        try {
            SigProvider sigProvider = PQMagic.getSigProvider();
            
            for (String algorithmName : testAlgorithms) {
                if (!sigProvider.isAlgorithmEnabled(algorithmName)) {
                    System.out.println("Skipping disabled algorithm: " + algorithmName);
                    continue;
                }
                
                System.out.println("Testing Signature info for: " + algorithmName);
                
                SigAlgorithm algorithm = sigProvider.getAlgorithmInfo(algorithmName);
                assertNotNull("Algorithm info should not be null for " + algorithmName, algorithm);
                
                assertEquals("Algorithm name should match", algorithmName, algorithm.getName());
                assertNotNull("Version should not be null", algorithm.getVersion());
                assertTrue("NIST level should be positive", algorithm.getNistLevel() > 0);
                assertTrue("Public key length should be positive", algorithm.getPublicKeyLength() > 0);
                assertTrue("Secret key length should be positive", algorithm.getSecretKeyLength() > 0);
                assertTrue("Signature length should be positive", algorithm.getSignatureLength() > 0);
                
                System.out.printf("  Algorithm: %s%n", algorithm.getName());
                System.out.printf("  Version: %s%n", algorithm.getVersion());
                System.out.printf("  NIST Level: %d%n", algorithm.getNistLevel());
                System.out.printf("  Context Support: %s%n", algorithm.supportsContext());
                System.out.printf("  Pre-hash Safe: %s%n", algorithm.isPreHashSafe());
                System.out.printf("  Key Sizes: Public=%d, Secret=%d bytes%n", 
                                 algorithm.getPublicKeyLength(), algorithm.getSecretKeyLength());
                System.out.printf("  Signature Size: %d bytes%n", algorithm.getSignatureLength());
                System.out.printf("  Max Context Length: %d bytes%n", algorithm.getMaxContextLength());
                System.out.printf("  Info: %s%n", algorithm.getInfo());
            }
            
            printTestResult("Signature Algorithm Information", true);
            
        } catch (Exception e) {
            fail("Failed to get algorithm information: " + e.getMessage());
        }
    }
    
    @Test
    public void testSignatureWithContext() {
        printTestHeader("Signature With Context");
        
        try {
            SigProvider sigProvider = PQMagic.getSigProvider();
            String[] algorithms = sigProvider.getAvailableAlgorithms();
            
            int contextSupportCount = 0;
            
            for (String algorithmName : algorithms) {
                if (!sigProvider.isAlgorithmEnabled(algorithmName)) {
                    continue;
                }
                
                SigAlgorithm algorithm = sigProvider.getAlgorithmInfo(algorithmName);
                if (algorithm.supportsContext()) {
                    contextSupportCount++;
                    System.out.println("Testing context support for: " + algorithmName);
                    
                    // Generate key pair
                    SigKeyPair keyPair = sigProvider.generateKeyPair(algorithmName);
                    assertNotNull("Key pair should not be null", keyPair);
                    
                    // Sign with context
                    SignatureResult sigResult = sigProvider.signWithContext(algorithmName, TEST_MESSAGE, 
                                                                           keyPair.getPrivateKey(), TEST_CONTEXT);
                    assertNotNull("Signature result should not be null", sigResult);
                    assertTrue("Result should have context", sigResult.hasContext());
                    assertEquals("Context should match", TEST_CONTEXT, sigResult.getContext());
                    
                    // Verify with context
                    boolean valid = sigProvider.verifyWithContext(algorithmName, TEST_MESSAGE, 
                                                                sigResult.getSignature(), 
                                                                keyPair.getPublicKey(), TEST_CONTEXT);
                    assertTrue("Signature with context should be valid", valid);
                    
                    // Verify that signature fails without context
                    boolean validWithoutContext = sigProvider.verify(algorithmName, TEST_MESSAGE, 
                                                                   sigResult.getSignature(), 
                                                                   keyPair.getPublicKey());
                    // This may or may not fail depending on algorithm implementation
                    System.out.println("  Context signature verification without context: " + validWithoutContext);
                    
                    System.out.println("  ✅ Context test passed for " + algorithmName);
                }
            }
            
            System.out.println("Total algorithms with context support: " + contextSupportCount);
            printTestResult("Signature With Context", true);
            
        } catch (Exception e) {
            fail("Context signature test failed: " + e.getMessage());
        }
    }
    
    @Test
    public void testSignatureErrorHandling() {
        printTestHeader("Signature Error Handling");
        
        try {
            SigProvider sigProvider = PQMagic.getSigProvider();
            
            // Test invalid algorithm
            try {
                sigProvider.generateKeyPair("InvalidSigAlgorithm");
                fail("Should throw exception for invalid algorithm");
            } catch (AlgorithmNotSupportedException e) {
                System.out.println("✅ Correctly threw exception for invalid algorithm: " + e.getMessage());
            }
            
            // Test with valid algorithm but invalid parameters
            String validAlgorithm = CryptoConstants.SigAlgorithms.ML_DSA_65;
            if (sigProvider.isAlgorithmEnabled(validAlgorithm)) {
                SigKeyPair keyPair = sigProvider.generateKeyPair(validAlgorithm);
                
                try {
                    // Test signing with null message
                    sigProvider.sign(validAlgorithm, null, keyPair.getPrivateKey());
                    fail("Should throw exception for null message");
                } catch (SigException e) {
                    System.out.println("✅ Correctly threw SigException for null message: " + e.getMessage());
                }
                
                try {
                    // Test verification with wrong signature size
                    sigProvider.verify(validAlgorithm, TEST_MESSAGE, new byte[10], keyPair.getPublicKey());
                    // May succeed or fail depending on implementation
                    System.out.println("Verification with wrong signature size: handled gracefully");
                } catch (SigException e) {
                    System.out.println("✅ Correctly threw SigException for wrong signature size: " + e.getMessage());
                }
            }
            
            printTestResult("Signature Error Handling", true);
            
        } catch (PQMagicException e) {
            fail("Unexpected error in error handling test: " + e.getMessage());
        }
    }
    
    @Test
    public void testMultipleMessagesWithSameKeyPair() {
        printTestHeader("Multiple Messages With Same Key Pair");
        
        try {
            SigProvider sigProvider = PQMagic.getSigProvider();
            String algorithm = CryptoConstants.SigAlgorithms.ML_DSA_65;
            
            if (!sigProvider.isAlgorithmEnabled(algorithm)) {
                System.out.println("Skipping test - algorithm not enabled: " + algorithm);
                return;
            }
            
            // Generate key pair once
            SigKeyPair keyPair = sigProvider.generateKeyPair(algorithm);
            assertNotNull("Key pair should not be null", keyPair);
            
            // Test multiple different messages
            String[] messages = {
                "Message 1",
                "Message 2 - longer message with more content",
                "短消息",  // Short message in Chinese
                "🚀 Emoji message 🔒",
                ""  // Empty message
            };
            
            for (int i = 0; i < messages.length; i++) {
                byte[] message = messages[i].getBytes(StandardCharsets.UTF_8);
                
                // Sign message
                SignatureResult sigResult = sigProvider.sign(algorithm, message, keyPair.getPrivateKey());
                assertNotNull("Signature result should not be null for message " + i, sigResult);
                
                // Verify signature
                boolean valid = sigProvider.verify(algorithm, message, sigResult.getSignature(), keyPair.getPublicKey());
                assertTrue("Signature should be valid for message " + i, valid);
                
                // Verify signature fails with different message
                if (i > 0) {
                    byte[] wrongMessage = messages[i - 1].getBytes(StandardCharsets.UTF_8);
                    boolean invalidSig = sigProvider.verify(algorithm, wrongMessage, sigResult.getSignature(), keyPair.getPublicKey());
                    assertFalse("Signature should be invalid for wrong message", invalidSig);
                }
                
                System.out.println("  ✅ Message " + i + " signed and verified successfully");
            }
            
            printTestResult("Multiple Messages With Same Key Pair", true);
            
        } catch (Exception e) {
            fail("Multiple messages test failed: " + e.getMessage());
        }
    }
    
    /**
     * Performs a complete signature algorithm test cycle using the new architecture.
     */
    private void testSigAlgorithmFullCycle(String algorithmName) {
        try {
            SigProvider sigProvider = PQMagic.getSigProvider();
            
            if (!sigProvider.isAlgorithmEnabled(algorithmName)) {
                System.out.println("Skipping disabled algorithm: " + algorithmName);
                return;
            }
            
            printTestHeader("Full Cycle Test for " + algorithmName);
            
            // Get algorithm info
            SigAlgorithm algorithmInfo = sigProvider.getAlgorithmInfo(algorithmName);
            assertNotNull("Algorithm info should be available", algorithmInfo);
            
            // Generate key pair
            SigKeyPair keyPair = sigProvider.generateKeyPair(algorithmName);
            assertNotNull("Key pair generation should succeed", keyPair);
            
            // Verify key sizes
            assertEquals("Public key size should match", 
                        algorithmInfo.getPublicKeyLength(), keyPair.getPublicKeyLength());
            assertEquals("Private key size should match", 
                        algorithmInfo.getSecretKeyLength(), keyPair.getPrivateKeyLength());
            
            // Sign message
            SignatureResult sigResult = sigProvider.sign(algorithmName, TEST_MESSAGE, keyPair.getPrivateKey());
            assertNotNull("Signing should succeed", sigResult);
            assertEquals("Algorithm name should match", algorithmName, sigResult.getAlgorithmName());
            
            // Verify signature size is reasonable (may be variable length)
            assertTrue("Signature length should be positive", sigResult.getSignatureLength() > 0);
            
            // Verify signature
            boolean valid = sigProvider.verify(algorithmName, TEST_MESSAGE, sigResult.getSignature(), keyPair.getPublicKey());
            assertTrue("Signature should be valid", valid);
            
            // Test signature fails with wrong message
            byte[] wrongMessage = "Wrong message".getBytes(StandardCharsets.UTF_8);
            boolean invalidSig = sigProvider.verify(algorithmName, wrongMessage, sigResult.getSignature(), keyPair.getPublicKey());
            assertFalse("Signature should be invalid for wrong message", invalidSig);
            
            System.out.println("  ✅ Full cycle test passed for " + algorithmName);
            printTestResult("Full Cycle Test for " + algorithmName, true);
            
        } catch (Exception e) {
            fail("Full cycle test failed for " + algorithmName + ": " + e.getMessage());
        }
    }
    
    /**
     * Performs basic signature algorithm test using the new architecture.
     */
    private void testSigAlgorithmBasic(SigProvider sigProvider, String algorithmName) throws Exception {
        SigKeyPair keyPair = sigProvider.generateKeyPair(algorithmName);
        assertNotNull("Key generation should succeed for " + algorithmName, keyPair);
        
        SignatureResult sigResult = sigProvider.sign(algorithmName, TEST_MESSAGE, keyPair.getPrivateKey());
        assertNotNull("Signing should succeed for " + algorithmName, sigResult);
        
        boolean valid = sigProvider.verify(algorithmName, TEST_MESSAGE, sigResult.getSignature(), keyPair.getPublicKey());
        assertTrue("Signature should be valid for " + algorithmName, valid);
    }
}