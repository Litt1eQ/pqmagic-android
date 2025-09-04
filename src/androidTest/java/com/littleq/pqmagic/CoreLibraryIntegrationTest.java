package com.littleq.pqmagic;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.littleq.pqmagic.base.BasePQMagicTest;
import com.littleq.pqmagic.core.PQMagicCore;
import com.littleq.pqmagic.utils.SecurityLevelUtils;
import com.littleq.pqmagic.utils.CryptoConstants;
import com.littleq.pqmagic.exception.PQMagicException;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

/**
 * Integration tests for core PQMagic library functionality.
 * Tests library initialization, algorithm enumeration, and basic operations.
 */
@RunWith(AndroidJUnit4.class)
public class CoreLibraryIntegrationTest extends BasePQMagicTest {
    
    @Test
    public void testLibraryInitialization() {
        printTestHeader("Library Initialization");
        
        // Test that library is properly initialized (done in setUp)
        assertTrue("Library should be initialized", PQMagic.isInitialized());
        
        // Test version info retrieval
        try {
            String version = PQMagic.getVersionInfo();
            assertNotNull("Version should not be null", version);
            assertFalse("Version should not be empty", version.trim().isEmpty());
            System.out.println("Library Version: " + version);
            
        } catch (PQMagicException e) {
            fail("Failed to get version info: " + e.getMessage());
        }
        
        printTestResult("Library Initialization", true);
    }
    
    @Test
    public void testCoreInterfaceAccess() {
        printTestHeader("Core Interface Access");
        
        try {
            PQMagicCore core = PQMagic.getCore();
            assertNotNull("Core interface should not be null", core);
            assertTrue("Core should report as initialized", core.isInitialized());
            
            String version = core.getVersionInfo();
            assertNotNull("Core version should not be null", version);
            
            printTestResult("Core Interface Access", true);
            
        } catch (PQMagicException e) {
            fail("Failed to access core interface: " + e.getMessage());
        }
    }
    
    @Test
    public void testKemAlgorithmEnumeration() {
        printTestHeader("KEM Algorithm Enumeration");
        
        String[] kemAlgorithms = getAvailableKemAlgorithms();
        assertNotNull("KEM algorithms should not be null", kemAlgorithms);
        assertTrue("Should have KEM algorithms available", kemAlgorithms.length > 0);
        
        System.out.println("Available KEM Algorithms (" + kemAlgorithms.length + "):");
        
        int enabledCount = 0;
        for (String algorithm : kemAlgorithms) {
            boolean enabled = isKemAlgorithmEnabled(algorithm);
            if (enabled) enabledCount++;
            printAlgorithmInfo(algorithm, "KEM", enabled);
        }
        
        assertTrue("Should have at least one enabled KEM algorithm", enabledCount > 0);
        
        // Verify some expected algorithms are present
        boolean foundMlKem = false;
        for (String alg : kemAlgorithms) {
            if (alg.startsWith("ML-KEM")) {
                foundMlKem = true;
                break;
            }
        }
        assertTrue("Should have ML-KEM algorithms", foundMlKem);
        
        System.out.println("Total KEM algorithms: " + kemAlgorithms.length + ", Enabled: " + enabledCount);
        printTestResult("KEM Algorithm Enumeration", true);
    }
    
    @Test
    public void testSignatureAlgorithmEnumeration() {
        printTestHeader("Signature Algorithm Enumeration");
        
        String[] sigAlgorithms = getAvailableSignatureAlgorithms();
        assertNotNull("Signature algorithms should not be null", sigAlgorithms);
        assertTrue("Should have signature algorithms available", sigAlgorithms.length > 0);
        
        System.out.println("Available Signature Algorithms (" + sigAlgorithms.length + "):");
        
        int enabledCount = 0;
        for (String algorithm : sigAlgorithms) {
            boolean enabled = isSignatureAlgorithmEnabled(algorithm);
            if (enabled) enabledCount++;
            printAlgorithmInfo(algorithm, "SIGNATURE", enabled);
        }
        
        assertTrue("Should have at least one enabled signature algorithm", enabledCount > 0);
        
        // Verify some expected algorithms are present
        boolean foundMlDsa = false;
        for (String alg : sigAlgorithms) {
            if (alg.startsWith("ML-DSA")) {
                foundMlDsa = true;
                break;
            }
        }
        assertTrue("Should have ML-DSA algorithms", foundMlDsa);
        
        System.out.println("Total signature algorithms: " + sigAlgorithms.length + ", Enabled: " + enabledCount);
        printTestResult("Signature Algorithm Enumeration", true);
    }
    
    @Test
    public void testAlgorithmRecommendations() {
        printTestHeader("Algorithm Recommendations");
        
        // Test KEM algorithm recommendations
        String kemLevel1 = PQMagic.getRecommendedKemAlgorithm(CryptoConstants.SecurityLevels.LEVEL_1);
        String kemLevel3 = PQMagic.getRecommendedKemAlgorithm(CryptoConstants.SecurityLevels.LEVEL_3);
        String kemLevel5 = PQMagic.getRecommendedKemAlgorithm(CryptoConstants.SecurityLevels.LEVEL_5);
        
        assertNotNull("Level 1 KEM recommendation should not be null", kemLevel1);
        assertNotNull("Level 3 KEM recommendation should not be null", kemLevel3);
        assertNotNull("Level 5 KEM recommendation should not be null", kemLevel5);
        
        System.out.println("Recommended KEM algorithms:");
        System.out.println("  Level 1: " + kemLevel1);
        System.out.println("  Level 3: " + kemLevel3);
        System.out.println("  Level 5: " + kemLevel5);
        
        // Test signature algorithm recommendations
        String sigLevel2 = PQMagic.getRecommendedSigAlgorithm(CryptoConstants.SecurityLevels.LEVEL_2);
        String sigLevel3 = PQMagic.getRecommendedSigAlgorithm(CryptoConstants.SecurityLevels.LEVEL_3);
        String sigLevel5 = PQMagic.getRecommendedSigAlgorithm(CryptoConstants.SecurityLevels.LEVEL_5);
        
        assertNotNull("Level 2 Signature recommendation should not be null", sigLevel2);
        assertNotNull("Level 3 Signature recommendation should not be null", sigLevel3);
        assertNotNull("Level 5 Signature recommendation should not be null", sigLevel5);
        
        System.out.println("Recommended Signature algorithms:");
        System.out.println("  Level 2: " + sigLevel2);
        System.out.println("  Level 3: " + sigLevel3);
        System.out.println("  Level 5: " + sigLevel5);
        
        // Verify these algorithms are enabled
        assertTrue("Recommended KEM level 1 should be enabled", isKemAlgorithmEnabled(kemLevel1));
        assertTrue("Recommended KEM level 3 should be enabled", isKemAlgorithmEnabled(kemLevel3));
        assertTrue("Recommended KEM level 5 should be enabled", isKemAlgorithmEnabled(kemLevel5));
        
        assertTrue("Recommended Signature level 2 should be enabled", isSignatureAlgorithmEnabled(sigLevel2));
        assertTrue("Recommended Signature level 3 should be enabled", isSignatureAlgorithmEnabled(sigLevel3));
        assertTrue("Recommended Signature level 5 should be enabled", isSignatureAlgorithmEnabled(sigLevel5));
        
        printTestResult("Algorithm Recommendations", true);
    }
    
    @Test
    public void testSecurityLevelUtils() {
        printTestHeader("Security Level Utilities");
        
        // Test security level descriptions
        for (int level = 1; level <= 5; level++) {
            String description = SecurityLevelUtils.getSecurityLevelDescription(level);
            assertNotNull("Level " + level + " description should not be null", description);
            assertFalse("Level " + level + " description should not be empty", description.trim().isEmpty());
            System.out.println("Security Level " + level + ": " + description);
        }
        
        // Test algorithm compatibility
        String mlKem768 = CryptoConstants.KemAlgorithms.ML_KEM_768;
        String mlDsa65 = CryptoConstants.SigAlgorithms.ML_DSA_65;
        
        boolean compatible = SecurityLevelUtils.areAlgorithmsCompatible(mlKem768, mlDsa65);
        assertTrue("ML-KEM-768 and ML-DSA-65 should be compatible", compatible);
        
        System.out.println("Algorithm compatibility: " + mlKem768 + " + " + mlDsa65 + " = " + 
                          (compatible ? "Compatible" : "Incompatible"));
        
        printTestResult("Security Level Utilities", true);
    }
    
    @Test
    public void testCleanupAndReinitialization() {
        printTestHeader("Cleanup and Reinitialization");
        
        // Test cleanup
        PQMagic.cleanup();
        assertFalse("Library should not be initialized after cleanup", PQMagic.isInitialized());
        
        // Test reinitialization
        try {
            PQMagic.initialize();
            assertTrue("Library should be initialized after reinitialize", PQMagic.isInitialized());
            
            // Verify functionality still works
            String version = PQMagic.getVersionInfo();
            assertNotNull("Version should still be available after reinit", version);
            
            System.out.println("Successfully cleaned up and reinitialized library");
            
        } catch (Exception e) {
            fail("Failed to reinitialize library: " + e.getMessage());
        }
        
        printTestResult("Cleanup and Reinitialization", true);
    }
}