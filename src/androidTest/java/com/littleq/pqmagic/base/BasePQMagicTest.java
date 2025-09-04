package com.littleq.pqmagic.base;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.littleq.pqmagic.PQMagic;
import com.littleq.pqmagic.exception.PQMagicException;
import com.littleq.pqmagic.exception.CryptoInitializationException;

import org.junit.After;
import org.junit.Before;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

/**
 * Base test class for PQMagic integration tests.
 * Handles library initialization and cleanup.
 */
@RunWith(AndroidJUnit4.class)
public abstract class BasePQMagicTest {
    
    protected static final String LOG_TAG = "PqMagicTest";
    
    @Before
    public void setUp() throws Exception {
        try {
            // Initialize the library before each test
            PQMagic.initialize();
            assertTrue("Library should be initialized after setup", PQMagic.isInitialized());
            
            System.out.println("=== Test Setup Complete ===");
            System.out.println("PQMagic Version: " + PQMagic.getVersionInfo());
            
        } catch (CryptoInitializationException e) {
            fail("Failed to initialize PQMagic library: " + e.getMessage());
        }
    }
    
    @After
    public void tearDown() throws Exception {
        // Clean up after each test
        PQMagic.cleanup();
        System.out.println("=== Test Cleanup Complete ===");
    }
    
    /**
     * Helper method to safely get available KEM algorithms.
     */
    protected String[] getAvailableKemAlgorithms() {
        try {
            return PQMagic.getAvailableKemAlgorithms();
        } catch (PQMagicException e) {
            fail("Failed to get available KEM algorithms: " + e.getMessage());
            return new String[0];
        }
    }
    
    /**
     * Helper method to safely get available signature algorithms.
     */
    protected String[] getAvailableSignatureAlgorithms() {
        try {
            return PQMagic.getAvailableSignatureAlgorithms();
        } catch (PQMagicException e) {
            fail("Failed to get available signature algorithms: " + e.getMessage());
            return new String[0];
        }
    }
    
    /**
     * Helper method to check if a KEM algorithm is enabled.
     */
    protected boolean isKemAlgorithmEnabled(String algorithmName) {
        try {
            return PQMagic.isKemAlgorithmEnabled(algorithmName);
        } catch (PQMagicException e) {
            System.err.println("Failed to check KEM algorithm status: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Helper method to check if a signature algorithm is enabled.
     */
    protected boolean isSignatureAlgorithmEnabled(String algorithmName) {
        try {
            return PQMagic.isSignatureAlgorithmEnabled(algorithmName);
        } catch (PQMagicException e) {
            System.err.println("Failed to check signature algorithm status: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Helper method to print test section header.
     */
    protected void printTestHeader(String testName) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("TEST: " + testName);
        System.out.println("=".repeat(50));
    }
    
    /**
     * Helper method to print test result.
     */
    protected void printTestResult(String testName, boolean success) {
        System.out.println("Result: " + testName + " - " + (success ? "PASSED ✅" : "FAILED ❌"));
    }
    
    /**
     * Helper method to print algorithm info.
     */
    protected void printAlgorithmInfo(String algorithmName, String type, boolean enabled) {
        System.out.printf("  - %s (%s): %s%n", 
                         algorithmName, type, enabled ? "ENABLED" : "DISABLED");
    }
}