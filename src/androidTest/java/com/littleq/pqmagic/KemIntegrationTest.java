package com.littleq.pqmagic;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.littleq.pqmagic.base.BasePQMagicTest;
import com.littleq.pqmagic.kem.KemProvider;
import com.littleq.pqmagic.kem.KemAlgorithm;
import com.littleq.pqmagic.kem.KemKeyPair;
import com.littleq.pqmagic.kem.EncapsulationResult;
import com.littleq.pqmagic.exception.KemException;
import com.littleq.pqmagic.exception.AlgorithmNotSupportedException;
import com.littleq.pqmagic.exception.PQMagicException;
import com.littleq.pqmagic.utils.CryptoConstants;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

/**
 * Integration tests for KEM (Key Encapsulation Mechanism) operations using the new architecture.
 * Tests all available KEM algorithms through the KemProvider interface.
 */
@RunWith(AndroidJUnit4.class)
public class KemIntegrationTest extends BasePQMagicTest {
    
    @Test
    public void testKemProviderAccess() {
        printTestHeader("KEM Provider Access");
        
        try {
            KemProvider kemProvider = PQMagic.getKemProvider();
            assertNotNull("KEM provider should not be null", kemProvider);
            
            String[] algorithms = kemProvider.getAvailableAlgorithms();
            assertNotNull("Available algorithms should not be null", algorithms);
            assertTrue("Should have available algorithms", algorithms.length > 0);
            
            System.out.println("KEM Provider available with " + algorithms.length + " algorithms");
            printTestResult("KEM Provider Access", true);
            
        } catch (PQMagicException e) {
            fail("Failed to access KEM provider: " + e.getMessage());
        }
    }
    
    @Test
    public void testMlKem512FullCycle() {
        testKemAlgorithmFullCycle(CryptoConstants.KemAlgorithms.ML_KEM_512);
    }
    
    @Test
    public void testMlKem768FullCycle() {
        testKemAlgorithmFullCycle(CryptoConstants.KemAlgorithms.ML_KEM_768);
    }
    
    @Test
    public void testMlKem1024FullCycle() {
        testKemAlgorithmFullCycle(CryptoConstants.KemAlgorithms.ML_KEM_1024);
    }
    
    @Test
    public void testKyber512FullCycle() {
        testKemAlgorithmFullCycle(CryptoConstants.KemAlgorithms.KYBER_512);
    }
    
    @Test
    public void testKyber768FullCycle() {
        testKemAlgorithmFullCycle(CryptoConstants.KemAlgorithms.KYBER_768);
    }
    
    @Test
    public void testKyber1024FullCycle() {
        testKemAlgorithmFullCycle(CryptoConstants.KemAlgorithms.KYBER_1024);
    }
    
    @Test
    public void testAllAvailableKemAlgorithms() {
        printTestHeader("All Available KEM Algorithms");
        
        try {
            KemProvider kemProvider = PQMagic.getKemProvider();
            String[] kemAlgorithms = kemProvider.getAvailableAlgorithms();
            
            int testedCount = 0;
            int enabledCount = 0;
            
            for (String algorithm : kemAlgorithms) {
                System.out.println("Testing KEM algorithm: " + algorithm);
                
                if (kemProvider.isAlgorithmEnabled(algorithm)) {
                    enabledCount++;
                    
                    try {
                        testKemAlgorithmBasic(kemProvider, algorithm);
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
            
            System.out.println("KEM Algorithm Test Summary:");
            System.out.println("  Total algorithms: " + kemAlgorithms.length);
            System.out.println("  Enabled algorithms: " + enabledCount);
            System.out.println("  Successfully tested: " + testedCount);
            
            assertTrue("Should have at least one enabled KEM algorithm", enabledCount > 0);
            assertEquals("All enabled algorithms should pass tests", enabledCount, testedCount);
            
            printTestResult("All Available KEM Algorithms", true);
            
        } catch (PQMagicException e) {
            fail("Failed to test KEM algorithms: " + e.getMessage());
        }
    }
    
    @Test
    public void testKemAlgorithmInformation() {
        printTestHeader("KEM Algorithm Information");
        
        String[] testAlgorithms = {
            CryptoConstants.KemAlgorithms.ML_KEM_512,
            CryptoConstants.KemAlgorithms.ML_KEM_768,
            CryptoConstants.KemAlgorithms.ML_KEM_1024,
            CryptoConstants.KemAlgorithms.KYBER_512,
            CryptoConstants.KemAlgorithms.KYBER_768,
            CryptoConstants.KemAlgorithms.KYBER_1024
        };
        
        try {
            KemProvider kemProvider = PQMagic.getKemProvider();
            
            for (String algorithmName : testAlgorithms) {
                if (!kemProvider.isAlgorithmEnabled(algorithmName)) {
                    System.out.println("Skipping disabled algorithm: " + algorithmName);
                    continue;
                }
                
                System.out.println("Testing KEM info for: " + algorithmName);
                
                KemAlgorithm algorithm = kemProvider.getAlgorithmInfo(algorithmName);
                assertNotNull("Algorithm info should not be null for " + algorithmName, algorithm);
                
                assertEquals("Algorithm name should match", algorithmName, algorithm.getName());
                assertNotNull("Version should not be null", algorithm.getVersion());
                assertTrue("NIST level should be positive", algorithm.getNistLevel() > 0);
                assertTrue("Public key length should be positive", algorithm.getPublicKeyLength() > 0);
                assertTrue("Secret key length should be positive", algorithm.getSecretKeyLength() > 0);
                assertTrue("Ciphertext length should be positive", algorithm.getCiphertextLength() > 0);
                assertTrue("Shared secret length should be positive", algorithm.getSharedSecretLength() > 0);
                
                System.out.printf("  Algorithm: %s%n", algorithm.getName());
                System.out.printf("  Version: %s%n", algorithm.getVersion());
                System.out.printf("  NIST Level: %d%n", algorithm.getNistLevel());
                System.out.printf("  IND-CCA Security: %s%n", algorithm.hasIndCcaSecurity());
                System.out.printf("  Key Sizes: Public=%d, Secret=%d bytes%n", 
                                 algorithm.getPublicKeyLength(), algorithm.getSecretKeyLength());
                System.out.printf("  Ciphertext Size: %d bytes%n", algorithm.getCiphertextLength());
                System.out.printf("  Shared Secret Size: %d bytes%n", algorithm.getSharedSecretLength());
                System.out.printf("  Info: %s%n", algorithm.getInfo());
            }
            
            printTestResult("KEM Algorithm Information", true);
            
        } catch (Exception e) {
            fail("Failed to get algorithm information: " + e.getMessage());
        }
    }
    
    @Test
    public void testKemErrorHandling() {
        printTestHeader("KEM Error Handling");
        
        try {
            KemProvider kemProvider = PQMagic.getKemProvider();
            
            // Test invalid algorithm
            try {
                kemProvider.generateKeyPair("InvalidKemAlgorithm");
                fail("Should throw exception for invalid algorithm");
            } catch (AlgorithmNotSupportedException e) {
                System.out.println("✅ Correctly threw exception for invalid algorithm: " + e.getMessage());
            }
            
            // Test with valid algorithm but invalid parameters
            String validAlgorithm = CryptoConstants.KemAlgorithms.ML_KEM_768;
            if (kemProvider.isAlgorithmEnabled(validAlgorithm)) {
                try {
                    // Test encapsulation with wrong public key size
                    byte[] wrongSizeKey = new byte[10]; // Too small
                    kemProvider.encapsulate(validAlgorithm, wrongSizeKey);
                    // May succeed or fail depending on implementation
                    System.out.println("Encapsulation with wrong key size: handled gracefully");
                } catch (KemException e) {
                    System.out.println("✅ Correctly threw KemException for wrong key size: " + e.getMessage());
                }
                
                try {
                    // Test decapsulation with wrong sizes
                    kemProvider.decapsulate(validAlgorithm, new byte[10], new byte[10]);
                    // May succeed or fail depending on implementation
                    System.out.println("Decapsulation with wrong sizes: handled gracefully");
                } catch (KemException e) {
                    System.out.println("✅ Correctly threw KemException for wrong sizes: " + e.getMessage());
                }
            }
            
            printTestResult("KEM Error Handling", true);
            
        } catch (PQMagicException e) {
            fail("Unexpected error in error handling test: " + e.getMessage());
        }
    }
    
    /**
     * Performs a complete KEM algorithm test cycle using the new architecture.
     */
    private void testKemAlgorithmFullCycle(String algorithmName) {
        try {
            KemProvider kemProvider = PQMagic.getKemProvider();
            
            if (!kemProvider.isAlgorithmEnabled(algorithmName)) {
                System.out.println("Skipping disabled algorithm: " + algorithmName);
                return;
            }
            
            printTestHeader("Full Cycle Test for " + algorithmName);
            
            // Get algorithm info
            KemAlgorithm algorithmInfo = kemProvider.getAlgorithmInfo(algorithmName);
            assertNotNull("Algorithm info should be available", algorithmInfo);
            
            // Generate key pair
            KemKeyPair keyPair = kemProvider.generateKeyPair(algorithmName);
            assertNotNull("Key pair generation should succeed", keyPair);
            
            // Verify key sizes
            assertEquals("Public key size should match", 
                        algorithmInfo.getPublicKeyLength(), keyPair.getPublicKeyLength());
            assertEquals("Private key size should match", 
                        algorithmInfo.getSecretKeyLength(), keyPair.getPrivateKeyLength());
            
            // Perform encapsulation
            EncapsulationResult encapResult = kemProvider.encapsulate(algorithmName, keyPair.getPublicKey());
            assertNotNull("Encapsulation should succeed", encapResult);
            
            // Verify encapsulation result sizes
            assertEquals("Ciphertext size should match", 
                        algorithmInfo.getCiphertextLength(), encapResult.getCiphertextLength());
            assertEquals("Shared secret size should match", 
                        algorithmInfo.getSharedSecretLength(), encapResult.getSharedSecretLength());
            
            // Perform decapsulation
            byte[] decapsulatedSecret = kemProvider.decapsulate(algorithmName, 
                                                              encapResult.getCiphertext(), 
                                                              keyPair.getPrivateKey());
            assertNotNull("Decapsulation should succeed", decapsulatedSecret);
            assertEquals("Decapsulated secret size should match", 
                        algorithmInfo.getSharedSecretLength(), decapsulatedSecret.length);
            
            // Verify shared secrets match
            assertArrayEquals("Encapsulated and decapsulated secrets should match", 
                             encapResult.getSharedSecret(), decapsulatedSecret);
            
            System.out.println("  ✅ Full cycle test passed for " + algorithmName);
            printTestResult("Full Cycle Test for " + algorithmName, true);
            
        } catch (Exception e) {
            fail("Full cycle test failed for " + algorithmName + ": " + e.getMessage());
        }
    }
    
    /**
     * Performs basic KEM algorithm test using the new architecture.
     */
    private void testKemAlgorithmBasic(KemProvider kemProvider, String algorithmName) throws Exception {
        KemKeyPair keyPair = kemProvider.generateKeyPair(algorithmName);
        assertNotNull("Key generation should succeed for " + algorithmName, keyPair);
        
        EncapsulationResult encapResult = kemProvider.encapsulate(algorithmName, keyPair.getPublicKey());
        assertNotNull("Encapsulation should succeed for " + algorithmName, encapResult);
        
        byte[] decapsulatedSecret = kemProvider.decapsulate(algorithmName, 
                                                          encapResult.getCiphertext(), 
                                                          keyPair.getPrivateKey());
        assertNotNull("Decapsulation should succeed for " + algorithmName, decapsulatedSecret);
        
        assertArrayEquals("Secrets should match for " + algorithmName, 
                         encapResult.getSharedSecret(), decapsulatedSecret);
    }
}