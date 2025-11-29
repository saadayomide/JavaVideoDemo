package com.demo;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                         PythonBridgeTest.java                             ║
 * ║                                                                           ║
 * ║  JUnit 5 Test Suite for Java-Python Integration                           ║
 * ║                                                                           ║
 * ║  This test class verifies:                                                ║
 * ║    1. Python detection and execution                                      ║
 * ║    2. Command-line argument passing                                       ║
 * ║    3. Stdin data streaming                                                ║
 * ║    4. JSON file exchange                                                  ║
 * ║    5. ML model predictions                                                ║
 * ║    6. Text analysis functionality                                         ║
 * ║    7. Error handling                                                      ║
 * ║                                                                           ║
 * ║  RUN WITH: mvn test                                                       ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 * 
 * @author Your Name
 * @version 2.0
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Java-Python Integration Tests")
public class PythonBridgeTest {
    
    // =========================================================================
    // TEST CONFIGURATION
    // =========================================================================
    
    private static PythonBridge pythonBridge;
    private static String scriptsDir;
    
    /**
     * Setup before all tests - initialize PythonBridge
     */
    @BeforeAll
    static void setup() {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("         JAVA-PYTHON INTEGRATION TEST SUITE");
        System.out.println("═".repeat(60));
        
        String projectDir = System.getProperty("user.dir");
        scriptsDir = projectDir + File.separator + "python_scripts";
        
        System.out.println("\n[SETUP] Project Dir: " + projectDir);
        System.out.println("[SETUP] Scripts Dir: " + scriptsDir);
        
        pythonBridge = new PythonBridge(scriptsDir);
        
        System.out.println("[SETUP] Python Path: " + pythonBridge.getPythonPath());
        System.out.println("[SETUP] ✓ Initialization complete\n");
    }
    
    /**
     * Cleanup after all tests
     */
    @AfterAll
    static void teardown() {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("              ALL TESTS COMPLETED");
        System.out.println("═".repeat(60) + "\n");
    }
    
    // =========================================================================
    // TEST GROUP 1: PYTHON BRIDGE BASICS
    // =========================================================================
    
    @Nested
    @DisplayName("Python Bridge Basics")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class PythonBridgeBasicsTests {
        
        @Test
        @Order(1)
        @DisplayName("Should detect Python installation")
        void testPythonDetection() {
            String pythonPath = pythonBridge.getPythonPath();
            
            assertNotNull(pythonPath, "Python path should not be null");
            assertFalse(pythonPath.isEmpty(), "Python path should not be empty");
            
            System.out.println("  ✓ Python detected at: " + pythonPath);
        }
        
        @Test
        @Order(2)
        @DisplayName("Should get Python version")
        void testPythonVersion() {
            String version = pythonBridge.getPythonVersion();
            
            assertNotNull(version, "Python version should not be null");
            assertTrue(version.contains("Python"), 
                "Version should contain 'Python', got: " + version);
            
            System.out.println("  ✓ Python version: " + version);
        }
        
        @Test
        @Order(3)
        @DisplayName("Should verify scikit-learn is installed")
        void testSklearnInstalled() {
            boolean installed = pythonBridge.isPackageInstalled("sklearn");
            
            assertTrue(installed, 
                "scikit-learn should be installed. Run: pip install scikit-learn");
            
            System.out.println("  ✓ scikit-learn is installed");
        }
    }
    
    // =========================================================================
    // TEST GROUP 2: IRIS ML MODEL
    // =========================================================================
    
    @Nested
    @DisplayName("Iris ML Model Tests")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class IrisMLModelTests {
        
        @Test
        @Order(1)
        @DisplayName("Should train the ML model successfully")
        void testModelTraining() {
            PythonResult result = pythonBridge.executeScript("train_model.py");
            
            assertTrue(result.isSuccess(), 
                "Training should succeed. Error: " + result.getStderr());
            
            // Verify model file was created
            File modelFile = new File(scriptsDir + File.separator + "iris_model.pkl");
            assertTrue(modelFile.exists(), "Model file should be created");
            
            System.out.println("  ✓ Model trained and saved successfully");
        }
        
        @Test
        @Order(2)
        @DisplayName("Should predict Setosa for small petal measurements")
        void testPredictionSetosa() {
            PythonResult result = pythonBridge.executeScript(
                "predict.py", "5.1", "3.5", "1.4", "0.2"
            );
            
            assertTrue(result.isSuccess(), "Prediction should succeed");
            assertTrue(result.getStdout().contains("setosa"), 
                "Should predict Setosa for small petals");
            
            System.out.println("  ✓ Correctly predicted Setosa");
        }
        
        @Test
        @Order(3)
        @DisplayName("Should predict Versicolor for medium petal measurements")
        void testPredictionVersicolor() {
            PythonResult result = pythonBridge.executeScript(
                "predict.py", "6.4", "3.2", "4.5", "1.5"
            );
            
            assertTrue(result.isSuccess(), "Prediction should succeed");
            assertTrue(result.getStdout().contains("versicolor"), 
                "Should predict Versicolor for medium petals");
            
            System.out.println("  ✓ Correctly predicted Versicolor");
        }
        
        @Test
        @Order(4)
        @DisplayName("Should predict Virginica for large petal measurements")
        void testPredictionVirginica() {
            PythonResult result = pythonBridge.executeScript(
                "predict.py", "7.7", "3.0", "6.1", "2.3"
            );
            
            assertTrue(result.isSuccess(), "Prediction should succeed");
            assertTrue(result.getStdout().contains("virginica"), 
                "Should predict Virginica for large petals");
            
            System.out.println("  ✓ Correctly predicted Virginica");
        }
        
        @ParameterizedTest
        @Order(5)
        @DisplayName("Should predict correct species for various measurements")
        @CsvSource({
            "4.9, 3.0, 1.4, 0.2, setosa",
            "5.7, 2.8, 4.1, 1.3, versicolor",
            "6.3, 3.3, 6.0, 2.5, virginica"
        })
        void testParameterizedPredictions(double sepalL, double sepalW, 
                                          double petalL, double petalW, 
                                          String expectedClass) {
            PythonResult result = pythonBridge.executeScript(
                "predict.py",
                String.valueOf(sepalL),
                String.valueOf(sepalW),
                String.valueOf(petalL),
                String.valueOf(petalW)
            );
            
            assertTrue(result.isSuccess(), "Prediction should succeed");
            assertTrue(result.getStdout().toLowerCase().contains(expectedClass), 
                "Should predict " + expectedClass);
            
            System.out.println("  ✓ Parameterized test passed for " + expectedClass);
        }
        
        @Test
        @Order(6)
        @DisplayName("Should handle invalid prediction input gracefully")
        void testInvalidPredictionInput() {
            PythonResult result = pythonBridge.executeScript(
                "predict.py", "abc", "def", "ghi", "jkl"
            );
            
            // Should return error in JSON or have non-zero exit code
            assertTrue(
                result.getStdout().contains("error") || result.getExitCode() != 0,
                "Should handle invalid input gracefully"
            );
            
            System.out.println("  ✓ Invalid input handled correctly");
        }
    }
    
    // =========================================================================
    // TEST GROUP 3: TEXT ANALYSIS
    // =========================================================================
    
    @Nested
    @DisplayName("Text Analysis Tests")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class TextAnalysisTests {
        
        @Test
        @Order(1)
        @DisplayName("Should analyze basic text successfully")
        void testBasicTextAnalysis() {
            String text = "Hello world. This is a test sentence.";
            
            PythonResult result = pythonBridge.executeScript("text_analyzer.py", text);
            
            assertTrue(result.isSuccess(), "Analysis should succeed");
            assertTrue(result.getStdout().contains("\"words\":"), 
                "Should contain word count");
            assertTrue(result.getStdout().contains("\"sentences\":"), 
                "Should contain sentence count");
            
            System.out.println("  ✓ Basic text analysis successful");
        }
        
        @Test
        @Order(2)
        @DisplayName("Should detect positive sentiment")
        void testPositiveSentiment() {
            String positiveText = "This is amazing wonderful excellent fantastic great!";
            
            PythonResult result = pythonBridge.executeScript("text_analyzer.py", positiveText);
            
            assertTrue(result.isSuccess(), "Analysis should succeed");
            assertTrue(result.getStdout().contains("\"label\": \"positive\""), 
                "Should detect positive sentiment");
            
            System.out.println("  ✓ Positive sentiment detected correctly");
        }
        
        @Test
        @Order(3)
        @DisplayName("Should detect negative sentiment")
        void testNegativeSentiment() {
            String negativeText = "This is terrible horrible awful bad disappointing!";
            
            PythonResult result = pythonBridge.executeScript("text_analyzer.py", negativeText);
            
            assertTrue(result.isSuccess(), "Analysis should succeed");
            assertTrue(result.getStdout().contains("\"label\": \"negative\""), 
                "Should detect negative sentiment");
            
            System.out.println("  ✓ Negative sentiment detected correctly");
        }
        
        @Test
        @Order(4)
        @DisplayName("Should handle empty text input")
        void testEmptyTextInput() {
            PythonResult result = pythonBridge.executeScript("text_analyzer.py", "");
            
            // Should handle gracefully - either error status or exit code
            assertTrue(
                result.getStdout().contains("error") || 
                result.getStdout().contains("Empty") ||
                result.getExitCode() != 0,
                "Should handle empty input gracefully"
            );
            
            System.out.println("  ✓ Empty input handled correctly");
        }
    }
    
    // =========================================================================
    // TEST GROUP 4: DATA EXCHANGE METHODS
    // =========================================================================
    
    @Nested
    @DisplayName("Data Exchange Methods Tests")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class DataExchangeTests {
        
        @Test
        @Order(1)
        @DisplayName("Should pass data via command-line arguments")
        void testCommandLineArgs() {
            PythonResult result = pythonBridge.executeScript(
                "predict.py", "5.0", "3.0", "1.5", "0.3"
            );
            
            assertTrue(result.isSuccess(), "Command-line args should work");
            assertTrue(result.getStdout().contains("\"status\": \"success\""), 
                "Should return success status");
            
            System.out.println("  ✓ Command-line argument passing works");
        }
        
        @Test
        @Order(2)
        @DisplayName("Should pass data via stdin")
        void testStdinDataPassing() {
            String inputText = "Testing stdin data passing with Python integration.";
            
            PythonResult result = pythonBridge.executeWithStdin("text_analyzer.py", inputText);
            
            assertTrue(result.isSuccess(), "Stdin passing should work");
            assertTrue(result.getStdout().contains("\"words\":"), 
                "Should analyze text from stdin");
            
            System.out.println("  ✓ Stdin data passing works");
        }
        
        @Test
        @Order(3)
        @DisplayName("Should exchange data via JSON files")
        void testJsonFileExchange() {
            String jsonInput = "{\"text\": \"Testing JSON file exchange method.\"}";
            
            PythonResult result = pythonBridge.executeWithJsonFile("text_analyzer.py", jsonInput);
            
            assertTrue(result.isSuccess(), "JSON file exchange should work");
            
            // Check if output file was created
            File outputFile = new File(scriptsDir + File.separator + "output_data.json");
            assertTrue(outputFile.exists(), "Output JSON file should be created");
            
            // Cleanup
            outputFile.delete();
            new File(scriptsDir + File.separator + "input_data.json").delete();
            
            System.out.println("  ✓ JSON file exchange works");
        }
    }
    
    // =========================================================================
    // TEST GROUP 5: ERROR HANDLING
    // =========================================================================
    
    @Nested
    @DisplayName("Error Handling Tests")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class ErrorHandlingTests {
        
        @Test
        @Order(1)
        @DisplayName("Should handle non-existent script")
        void testNonExistentScript() {
            PythonResult result = pythonBridge.executeScript("non_existent_script.py");
            
            assertFalse(result.isSuccess(), 
                "Should fail for non-existent script");
            
            System.out.println("  ✓ Non-existent script handled correctly");
        }
        
        @Test
        @Order(2)
        @DisplayName("Should handle wrong number of arguments")
        void testWrongArgumentCount() {
            // predict.py expects 4 arguments, we send 1
            PythonResult result = pythonBridge.executeScript("predict.py", "only_one_arg");
            
            assertTrue(
                result.getStdout().contains("error") || result.getExitCode() != 0,
                "Should handle wrong argument count"
            );
            
            System.out.println("  ✓ Wrong argument count handled correctly");
        }
    }
    
    // =========================================================================
    // TEST GROUP 6: PYTHONRESULT CLASS
    // =========================================================================
    
    @Nested
    @DisplayName("PythonResult Class Tests")
    class PythonResultTests {
        
        @Test
        @DisplayName("Should correctly identify successful result")
        void testSuccessfulResult() {
            PythonResult result = new PythonResult("output", "", 0);
            
            assertTrue(result.isSuccess(), "Exit code 0 should be success");
            assertEquals("output", result.getStdout());
            assertEquals("", result.getStderr());
            assertEquals(0, result.getExitCode());
        }
        
        @Test
        @DisplayName("Should correctly identify failed result")
        void testFailedResult() {
            PythonResult result = new PythonResult("", "error message", 1);
            
            assertFalse(result.isSuccess(), "Exit code 1 should be failure");
            assertEquals("", result.getStdout());
            assertEquals("error message", result.getStderr());
            assertEquals(1, result.getExitCode());
        }
        
        @Test
        @DisplayName("Should have proper toString output")
        void testToString() {
            PythonResult result = new PythonResult("test", "err", 0);
            String str = result.toString();
            
            assertTrue(str.contains("exitCode=0"));
            assertTrue(str.contains("stdout='test'"));
            assertTrue(str.contains("stderr='err'"));
        }
    }
}

