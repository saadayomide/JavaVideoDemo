package com.demo;

import java.util.Scanner;
import java.io.File;

/**
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                        IrisClassifierDemo.java                            ║
 * ║                                                                           ║
 * ║  MAIN APPLICATION: Demonstrates Java-Python Integration                   ║
 * ║                                                                           ║
 * ║  This program showcases multiple ways to connect Java and Python:         ║
 * ║    1. Command-line arguments - Pass simple data to Python                 ║
 * ║    2. Standard input (stdin) - Stream data to Python                      ║
 * ║    3. JSON file exchange - Complex structured data                        ║
 * ║                                                                           ║
 * ║  FEATURES DEMONSTRATED:                                                   ║
 * ║    • ML Model Integration (Iris flower classification)                    ║
 * ║    • Text Analysis (sentiment, readability, statistics)                   ║
 * ║    • Multiple data passing methods                                        ║
 * ║    • Error handling and result parsing                                    ║
 * ║                                                                           ║
 * ║  DATASET: The famous Iris dataset with 150 flower samples                 ║
 * ║    - Features: sepal length, sepal width, petal length, petal width       ║
 * ║    - Classes: Setosa, Versicolor, Virginica                               ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 * 
 * @author Your Name
 * @version 2.0
 */
public class IrisClassifierDemo {
    
    // =========================================================================
    // CONFIGURATION
    // =========================================================================
    
    /** Path to Python scripts directory - set relative to project root */
    private static String SCRIPTS_DIR;
    
    /** The PythonBridge instance used throughout the application */
    private static PythonBridge pythonBridge;
    
    // =========================================================================
    // MAIN METHOD
    // =========================================================================
    
    /**
     * Application entry point
     * 
     * FLOW:
     * 1. Initialize paths and PythonBridge
     * 2. Verify Python installation
     * 3. Check/train ML model
     * 4. Run interactive menu
     * 
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        // ─────────────────────────────────────────────────────────────────────
        // STEP 1: Initialize paths
        // System.getProperty("user.dir") returns the directory where Java runs
        // ─────────────────────────────────────────────────────────────────────
        String projectDir = System.getProperty("user.dir");
        SCRIPTS_DIR = projectDir + File.separator + "python_scripts";
        
        // ─────────────────────────────────────────────────────────────────────
        // STEP 2: Display header
        // ─────────────────────────────────────────────────────────────────────
        printHeader();
        
        // ─────────────────────────────────────────────────────────────────────
        // STEP 3: Create PythonBridge instance
        // This will auto-detect the Python installation
        // ─────────────────────────────────────────────────────────────────────
        System.out.println("\n[INIT] Creating Python Bridge...");
        pythonBridge = new PythonBridge(SCRIPTS_DIR);
        
        // ─────────────────────────────────────────────────────────────────────
        // STEP 4: Display system information
        // ─────────────────────────────────────────────────────────────────────
        System.out.println("\n┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│                    SYSTEM INFORMATION                       │");
        System.out.println("├─────────────────────────────────────────────────────────────┤");
        System.out.println("│  Python Version:  " + padRight(pythonBridge.getPythonVersion(), 40) + "│");
        System.out.println("│  Python Path:     " + padRight(pythonBridge.getPythonPath(), 40) + "│");
        System.out.println("│  Scripts Dir:     " + padRight(truncate(SCRIPTS_DIR, 38), 40) + "│");
        System.out.println("│  Java Version:    " + padRight(System.getProperty("java.version"), 40) + "│");
        System.out.println("│  OS:              " + padRight(System.getProperty("os.name"), 40) + "│");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
        
        // ─────────────────────────────────────────────────────────────────────
        // STEP 5: Check if ML model exists, train if needed
        // ─────────────────────────────────────────────────────────────────────
        File modelFile = new File(SCRIPTS_DIR + File.separator + "iris_model.pkl");
        if (!modelFile.exists()) {
            System.out.println("\n[INFO] ML Model not found. Training new model...");
            trainModel();
        } else {
            System.out.println("\n[INFO] ✓ Pre-trained ML model found");
        }
        
        // ─────────────────────────────────────────────────────────────────────
        // STEP 6: Run interactive demo
        // ─────────────────────────────────────────────────────────────────────
        runInteractiveDemo();
    }
    
    // =========================================================================
    // HEADER AND UI METHODS
    // =========================================================================
    
    /**
     * Print the application header/banner
     */
    private static void printHeader() {
        System.out.println();
        System.out.println("╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                               ║");
        System.out.println("║          JAVA-PYTHON INTEGRATION DEMONSTRATION                ║");
        System.out.println("║                                                               ║");
        System.out.println("║    Features:                                                  ║");
        System.out.println("║      • Iris Flower Classification (ML Model)                  ║");
        System.out.println("║      • Text Analysis (Sentiment & Statistics)                 ║");
        System.out.println("║      • Multiple Data Exchange Methods                         ║");
        System.out.println("║                                                               ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝");
    }
    
    // =========================================================================
    // ML MODEL TRAINING
    // =========================================================================
    
    /**
     * Train the Iris ML model by calling Python script
     * 
     * This demonstrates:
     * - Calling a Python script that has no arguments
     * - Capturing extensive stdout output
     * - Checking for success via exit code
     */
    private static void trainModel() {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("              TRAINING MACHINE LEARNING MODEL");
        System.out.println("═".repeat(60));
        
        System.out.println("\n[JAVA → PYTHON] Calling train_model.py...\n");
        
        // Execute the training script (no arguments needed)
        PythonResult result = pythonBridge.executeScript("train_model.py");
        
        if (result.isSuccess()) {
            System.out.println("\n[PYTHON OUTPUT]:");
            System.out.println(result.getStdout());
            System.out.println("\n[SUCCESS] ✓ Model trained successfully!");
        } else {
            System.out.println("[ERROR] ✗ Training failed!");
            System.out.println("Exit Code: " + result.getExitCode());
            if (!result.getStderr().isEmpty()) {
                System.out.println("Error Details:\n" + result.getStderr());
            }
        }
    }
    
    // =========================================================================
    // INTERACTIVE DEMO LOOP
    // =========================================================================
    
    /**
     * Main interactive menu loop
     * Allows user to choose different demos
     */
    private static void runInteractiveDemo() {
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            // Display menu
            System.out.println("\n" + "═".repeat(60));
            System.out.println("                      MAIN MENU");
            System.out.println("═".repeat(60));
            System.out.println();
            System.out.println("  ┌─ IRIS FLOWER CLASSIFICATION (ML) ────────────────────┐");
            System.out.println("  │  1. Classify flower (enter measurements)             │");
            System.out.println("  │  2. Classify sample flowers (pre-defined data)       │");
            System.out.println("  │  3. Re-train the ML model                            │");
            System.out.println("  └──────────────────────────────────────────────────────┘");
            System.out.println();
            System.out.println("  ┌─ TEXT ANALYSIS ──────────────────────────────────────┐");
            System.out.println("  │  4. Analyze text (enter your text)                   │");
            System.out.println("  │  5. Analyze sample text                              │");
            System.out.println("  │  6. Analyze text via JSON file exchange              │");
            System.out.println("  └──────────────────────────────────────────────────────┘");
            System.out.println();
            System.out.println("  ┌─ OTHER ──────────────────────────────────────────────┐");
            System.out.println("  │  7. Show data exchange methods comparison            │");
            System.out.println("  │  8. Exit                                             │");
            System.out.println("  └──────────────────────────────────────────────────────┘");
            System.out.print("\n  Enter choice (1-8): ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    classifyCustomFlower(scanner);
                    break;
                case "2":
                    classifySampleFlowers();
                    break;
                case "3":
                    trainModel();
                    break;
                case "4":
                    analyzeCustomText(scanner);
                    break;
                case "5":
                    analyzeSampleText();
                    break;
                case "6":
                    analyzeTextWithJsonFile();
                    break;
                case "7":
                    showDataExchangeMethods();
                    break;
                case "8":
                    System.out.println("\n" + "═".repeat(60));
                    System.out.println("  Thank you for using the Java-Python Integration Demo!");
                    System.out.println("  Demo completed successfully.");
                    System.out.println("═".repeat(60) + "\n");
                    scanner.close();
                    return;
                default:
                    System.out.println("\n  [ERROR] Invalid choice. Please enter 1-8.");
            }
        }
    }
    
    // =========================================================================
    // IRIS CLASSIFICATION METHODS
    // =========================================================================
    
    /**
     * Classify a flower with custom user measurements
     * Demonstrates: Command-line argument data passing
     */
    private static void classifyCustomFlower(Scanner scanner) {
        System.out.println("\n┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│            IRIS FLOWER CLASSIFICATION                       │");
        System.out.println("│            Enter measurements in centimeters                │");
        System.out.println("├─────────────────────────────────────────────────────────────┤");
        System.out.println("│  Typical ranges:                                            │");
        System.out.println("│    Sepal Length: 4.3 - 7.9 cm                               │");
        System.out.println("│    Sepal Width:  2.0 - 4.4 cm                               │");
        System.out.println("│    Petal Length: 1.0 - 6.9 cm                               │");
        System.out.println("│    Petal Width:  0.1 - 2.5 cm                               │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
        
        try {
            System.out.print("\n  Sepal Length (cm): ");
            double sepalLength = Double.parseDouble(scanner.nextLine().trim());
            
            System.out.print("  Sepal Width (cm):  ");
            double sepalWidth = Double.parseDouble(scanner.nextLine().trim());
            
            System.out.print("  Petal Length (cm): ");
            double petalLength = Double.parseDouble(scanner.nextLine().trim());
            
            System.out.print("  Petal Width (cm):  ");
            double petalWidth = Double.parseDouble(scanner.nextLine().trim());
            
            // Call Python for prediction
            makePrediction(sepalLength, sepalWidth, petalLength, petalWidth);
            
        } catch (NumberFormatException e) {
            System.out.println("\n  [ERROR] Invalid input! Please enter valid numbers.");
        }
    }
    
    /**
     * Classify sample flowers with pre-defined measurements
     * Demonstrates: Batch predictions with multiple Python calls
     */
    private static void classifySampleFlowers() {
        System.out.println("\n┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│                  SAMPLE FLOWER DATA                         │");
        System.out.println("│          Testing 3 flowers with known species               │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
        
        // Sample data representing typical measurements for each species
        double[][] samples = {
            {5.1, 3.5, 1.4, 0.2},  // Typical Setosa measurements
            {6.4, 3.2, 4.5, 1.5},  // Typical Versicolor measurements
            {7.7, 3.0, 6.1, 2.3}   // Typical Virginica measurements
        };
        
        String[] sampleDescriptions = {
            "Sample 1: Small petals → Expected: Setosa",
            "Sample 2: Medium petals → Expected: Versicolor", 
            "Sample 3: Large petals → Expected: Virginica"
        };
        
        for (int i = 0; i < samples.length; i++) {
            System.out.println("\n" + "─".repeat(60));
            System.out.println("  " + sampleDescriptions[i]);
            System.out.printf("  Measurements: Sepal(%.1f × %.1f cm), Petal(%.1f × %.1f cm)\n",
                samples[i][0], samples[i][1], samples[i][2], samples[i][3]);
            
            makePrediction(samples[i][0], samples[i][1], samples[i][2], samples[i][3]);
        }
    }
    
    /**
     * Make a prediction by calling the Python ML model
     * 
     * DATA FLOW:
     *   Java (4 doubles) → Command-line args → Python → JSON stdout → Java
     * 
     * @param sepalLength Sepal length in cm
     * @param sepalWidth Sepal width in cm
     * @param petalLength Petal length in cm
     * @param petalWidth Petal width in cm
     */
    private static void makePrediction(double sepalLength, double sepalWidth, 
                                        double petalLength, double petalWidth) {
        
        System.out.println("\n  [JAVA → PYTHON] Sending measurements to ML model...");
        
        // ─────────────────────────────────────────────────────────────────────
        // Execute Python prediction script with measurements as arguments
        // The Python script receives these via sys.argv[1], sys.argv[2], etc.
        // ─────────────────────────────────────────────────────────────────────
        PythonResult result = pythonBridge.executeScript(
            "predict.py",
            String.valueOf(sepalLength),
            String.valueOf(sepalWidth),
            String.valueOf(petalLength),
            String.valueOf(petalWidth)
        );
        
        if (result.isSuccess()) {
            System.out.println("  [PYTHON → JAVA] Received prediction!\n");
            displayPredictionResult(result.getStdout());
        } else {
            System.out.println("\n  [ERROR] Prediction failed!");
            System.out.println("  Exit Code: " + result.getExitCode());
            if (!result.getStderr().isEmpty()) {
                System.out.println("  Error: " + result.getStderr());
            }
        }
    }
    
    /**
     * Display prediction result in a formatted way
     * Parses JSON and extracts key information
     */
    private static void displayPredictionResult(String jsonOutput) {
        System.out.println("  ┌─────────────────────────────────────────────────────────┐");
        System.out.println("  │                 PREDICTION RESULT                       │");
        System.out.println("  └─────────────────────────────────────────────────────────┘");
        
        try {
            // Simple JSON parsing (in production, use a JSON library like Gson)
            String predictedClass = extractJsonValue(jsonOutput, "\"class\": \"", "\"");
            String confidence = extractJsonValue(jsonOutput, "\"confidence\": ", ",");
            if (confidence.contains("}")) {
                confidence = confidence.replace("}", "").trim();
            }
            
            System.out.println("\n    🌸 PREDICTED SPECIES: " + predictedClass.toUpperCase());
            System.out.println("    📊 CONFIDENCE: " + confidence + "%");
            System.out.println("\n    " + getSpeciesDescription(predictedClass));
            
        } catch (Exception e) {
            // If parsing fails, show raw JSON
            System.out.println("\n  Raw JSON Response:");
            System.out.println("  " + jsonOutput);
        }
    }
    
    // =========================================================================
    // TEXT ANALYSIS METHODS
    // =========================================================================
    
    /**
     * Analyze custom text entered by user
     * Demonstrates: Command-line argument with longer text
     */
    private static void analyzeCustomText(Scanner scanner) {
        System.out.println("\n┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│                    TEXT ANALYSIS                            │");
        System.out.println("│        Enter text to analyze (press Enter when done)        │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
        
        System.out.print("\n  Your text: ");
        String text = scanner.nextLine().trim();
        
        if (text.isEmpty()) {
            System.out.println("\n  [ERROR] No text entered!");
            return;
        }
        
        System.out.println("\n  [JAVA → PYTHON] Sending text for analysis...");
        
        // Use stdin method for potentially long text
        PythonResult result = pythonBridge.executeWithStdin("text_analyzer.py", text);
        
        if (result.isSuccess()) {
            System.out.println("  [PYTHON → JAVA] Analysis complete!\n");
            displayTextAnalysis(result.getStdout());
        } else {
            System.out.println("\n  [ERROR] Analysis failed!");
            System.out.println("  " + result.getStderr());
        }
    }
    
    /**
     * Analyze sample text
     * Demonstrates: Text analysis with known input
     */
    private static void analyzeSampleText() {
        String sampleText = "The Java programming language is amazing and wonderful! " +
                           "It provides excellent tools for building robust applications. " +
                           "However, some developers find certain aspects difficult. " +
                           "Overall, Java remains one of the best languages for enterprise development.";
        
        System.out.println("\n┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│                 SAMPLE TEXT ANALYSIS                        │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
        System.out.println("\n  Sample Text:");
        System.out.println("  \"" + sampleText + "\"");
        
        System.out.println("\n  [JAVA → PYTHON] Sending via command-line argument...");
        
        PythonResult result = pythonBridge.executeScript("text_analyzer.py", sampleText);
        
        if (result.isSuccess()) {
            System.out.println("  [PYTHON → JAVA] Analysis complete!\n");
            displayTextAnalysis(result.getStdout());
        } else {
            System.out.println("\n  [ERROR] Analysis failed: " + result.getStderr());
        }
    }
    
    /**
     * Analyze text using JSON file exchange method
     * Demonstrates: Complex data exchange via JSON files
     */
    private static void analyzeTextWithJsonFile() {
        System.out.println("\n┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│            JSON FILE EXCHANGE DEMONSTRATION                 │");
        System.out.println("│                                                             │");
        System.out.println("│  This method shows how to pass complex data via JSON files: │");
        System.out.println("│    1. Java writes input data to input_data.json             │");
        System.out.println("│    2. Python reads input, processes, writes output_data.json│");
        System.out.println("│    3. Java reads the output file                            │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
        
        // Create JSON input with multiple fields
        String jsonInput = "{\n" +
            "  \"text\": \"Python and Java integration is fantastic! " +
            "This demonstration shows excellent inter-process communication. " +
            "The results are amazing and the process is successful.\",\n" +
            "  \"metadata\": {\n" +
            "    \"source\": \"Java Application\",\n" +
            "    \"timestamp\": \"" + java.time.LocalDateTime.now() + "\"\n" +
            "  }\n" +
            "}";
        
        System.out.println("\n  Input JSON:");
        System.out.println("  " + jsonInput.replace("\n", "\n  "));
        
        System.out.println("\n  [JAVA] Writing to input_data.json...");
        System.out.println("  [JAVA → PYTHON] Calling text_analyzer.py with file paths...");
        
        PythonResult result = pythonBridge.executeWithJsonFile("text_analyzer.py", jsonInput);
        
        if (result.isSuccess()) {
            System.out.println("  [PYTHON] Wrote results to output_data.json");
            System.out.println("  [JAVA] Reading output_data.json...\n");
            displayTextAnalysis(result.getStdout());
        } else {
            System.out.println("\n  [ERROR] JSON file exchange failed!");
            System.out.println("  " + result.getStderr());
        }
    }
    
    /**
     * Display text analysis results in formatted way
     */
    private static void displayTextAnalysis(String jsonOutput) {
        System.out.println("  ┌─────────────────────────────────────────────────────────┐");
        System.out.println("  │                 ANALYSIS RESULTS                        │");
        System.out.println("  └─────────────────────────────────────────────────────────┘");
        
        try {
            // Extract statistics
            String words = extractJsonValue(jsonOutput, "\"words\": ", ",");
            String sentences = extractJsonValue(jsonOutput, "\"sentences\": ", ",");
            String uniqueWords = extractJsonValue(jsonOutput, "\"unique_words\": ", ",");
            
            // Extract sentiment
            String sentimentLabel = extractJsonValue(jsonOutput, "\"label\": \"", "\"");
            String sentimentScore = extractJsonValue(jsonOutput, "\"score\": ", ",");
            if (sentimentScore.contains("}")) {
                sentimentScore = sentimentScore.replace("}", "").trim();
            }
            
            // Extract readability
            String readingLevel = extractJsonValue(jsonOutput, "\"reading_level\": \"", "\"");
            String fkGrade = extractJsonValue(jsonOutput, "\"flesch_kincaid_grade\": ", ",");
            
            System.out.println("\n    📊 STATISTICS:");
            System.out.println("       • Words: " + words);
            System.out.println("       • Unique words: " + uniqueWords);
            System.out.println("       • Sentences: " + sentences);
            
            System.out.println("\n    💭 SENTIMENT:");
            System.out.println("       • Label: " + sentimentLabel.toUpperCase());
            System.out.println("       • Score: " + sentimentScore + " (-1 to +1)");
            
            System.out.println("\n    📖 READABILITY:");
            System.out.println("       • Level: " + readingLevel);
            System.out.println("       • Flesch-Kincaid Grade: " + fkGrade);
            
        } catch (Exception e) {
            // If parsing fails, show raw JSON
            System.out.println("\n  Raw JSON Response:");
            for (String line : jsonOutput.split("\n")) {
                System.out.println("  " + line);
            }
        }
    }
    
    // =========================================================================
    // DATA EXCHANGE METHODS COMPARISON
    // =========================================================================
    
    /**
     * Show comparison of different data exchange methods
     */
    private static void showDataExchangeMethods() {
        System.out.println("\n╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║           DATA EXCHANGE METHODS COMPARISON                    ║");
        System.out.println("╠═══════════════════════════════════════════════════════════════╣");
        System.out.println("║                                                               ║");
        System.out.println("║  METHOD 1: COMMAND-LINE ARGUMENTS                             ║");
        System.out.println("║  ─────────────────────────────────────────────────────────    ║");
        System.out.println("║  Java:   executeScript(\"script.py\", \"arg1\", \"arg2\")           ║");
        System.out.println("║  Python: args = sys.argv[1:]                                  ║");
        System.out.println("║  Best for: Simple values, numbers, short strings              ║");
        System.out.println("║                                                               ║");
        System.out.println("║  METHOD 2: STANDARD INPUT (STDIN)                             ║");
        System.out.println("║  ─────────────────────────────────────────────────────────    ║");
        System.out.println("║  Java:   executeWithStdin(\"script.py\", \"data\")                ║");
        System.out.println("║  Python: data = sys.stdin.read()                              ║");
        System.out.println("║  Best for: Long text, multi-line data, streaming              ║");
        System.out.println("║                                                               ║");
        System.out.println("║  METHOD 3: JSON FILE EXCHANGE                                 ║");
        System.out.println("║  ─────────────────────────────────────────────────────────    ║");
        System.out.println("║  Java:   executeWithJsonFile(\"script.py\", jsonString)         ║");
        System.out.println("║  Python: data = json.load(open('input.json'))                 ║");
        System.out.println("║  Best for: Complex objects, nested data, large datasets       ║");
        System.out.println("║                                                               ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝");
    }
    
    // =========================================================================
    // UTILITY METHODS
    // =========================================================================
    
    /**
     * Extract a value from JSON string (simple parsing)
     * In production, use a library like Gson or Jackson
     */
    private static String extractJsonValue(String json, String prefix, String suffix) {
        int start = json.indexOf(prefix);
        if (start == -1) return "N/A";
        start += prefix.length();
        int end = json.indexOf(suffix, start);
        if (end == -1) return json.substring(start).trim();
        return json.substring(start, end).trim();
    }
    
    /**
     * Get description for iris species
     */
    private static String getSpeciesDescription(String species) {
        switch (species.toLowerCase()) {
            case "setosa":
                return "📝 Iris Setosa: Small petals, easily distinguishable from other species.";
            case "versicolor":
                return "📝 Iris Versicolor: Medium-sized petals, native to North America.";
            case "virginica":
                return "📝 Iris Virginica: Large petals, found in eastern North America.";
            default:
                return "📝 Unknown species";
        }
    }
    
    /**
     * Pad string to the right with spaces
     */
    private static String padRight(String s, int width) {
        if (s == null) s = "null";
        if (s.length() >= width) return s.substring(0, width);
        return s + " ".repeat(width - s.length());
    }
    
    /**
     * Truncate string if too long
     */
    private static String truncate(String s, int maxLength) {
        if (s.length() <= maxLength) return s;
        return "..." + s.substring(s.length() - maxLength + 3);
    }
}

