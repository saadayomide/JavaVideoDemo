package com.demo;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

/**
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                            PythonBridge.java                              ║
 * ║                                                                           ║
 * ║  PURPOSE: A utility class that enables Java applications to execute       ║
 * ║           Python scripts and communicate data between both languages.     ║
 * ║                                                                           ║
 * ║  KEY CONCEPTS DEMONSTRATED:                                               ║
 * ║    1. ProcessBuilder - Java's API for creating and managing OS processes  ║
 * ║    2. Inter-process communication (IPC) via stdin/stdout streams          ║
 * ║    3. File-based data exchange using JSON format                          ║
 * ║    4. Error handling for cross-language integration                       ║
 * ║                                                                           ║
 * ║  COMMUNICATION METHODS:                                                   ║
 * ║    Method 1: Command-line arguments (simple data)                         ║
 * ║    Method 2: Standard input/output streams (real-time data)               ║
 * ║    Method 3: JSON files (complex/structured data)                         ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 * 
 * @author Your Name
 * @version 2.0
 */
public class PythonBridge {
    
    // =========================================================================
    // INSTANCE VARIABLES
    // =========================================================================
    
    /** 
     * Path to the Python executable (e.g., "python3", "/usr/bin/python3")
     * This varies by operating system and Python installation method
     */
    private String pythonPath;
    
    /** 
     * Directory where Python scripts are located
     * All script paths will be relative to this directory
     */
    private String scriptsDirectory;
    
    // =========================================================================
    // CONSTRUCTORS
    // =========================================================================
    
    /**
     * Constructor that auto-detects Python installation
     * 
     * HOW IT WORKS:
     * - Tries common Python paths for different operating systems
     * - Tests each path by running "python --version"
     * - Uses the first working path found
     * 
     * @param scriptsDirectory The directory containing Python scripts
     */
    public PythonBridge(String scriptsDirectory) {
        this.pythonPath = findPythonPath();  // Auto-detect Python
        this.scriptsDirectory = scriptsDirectory;
    }
    
    /**
     * Constructor with explicit Python path
     * Use this when you know exactly where Python is installed
     * 
     * @param pythonPath Full path to Python executable
     * @param scriptsDirectory The directory containing Python scripts
     */
    public PythonBridge(String pythonPath, String scriptsDirectory) {
        this.pythonPath = pythonPath;
        this.scriptsDirectory = scriptsDirectory;
    }
    
    // =========================================================================
    // PYTHON PATH DETECTION
    // =========================================================================
    
    /**
     * Automatically finds the Python executable on the system
     * 
     * ALGORITHM:
     * 1. Define a list of common Python installation paths
     * 2. For each path, attempt to run "python --version"
     * 3. If the command succeeds (exit code 0), use that path
     * 4. If no path works, default to "python3"
     * 
     * SUPPORTED PLATFORMS:
     * - macOS (Homebrew, system Python)
     * - Linux (system Python, pyenv)
     * - Windows (standard installation paths)
     * 
     * @return Path to Python executable
     */
    private String findPythonPath() {
        // Array of common Python installation locations
        String[] possiblePaths = {
            // Unix/Linux/macOS - generic commands (uses PATH)
            "python3",
            "python",
            
            // macOS specific paths
            "/usr/bin/python3",              // System Python
            "/usr/local/bin/python3",        // Homebrew Intel Mac
            "/opt/homebrew/bin/python3",     // Homebrew Apple Silicon (M1/M2)
            
            // Linux specific paths
            "/usr/bin/python",
            
            // Windows specific paths
            "C:\\Python311\\python.exe",
            "C:\\Python310\\python.exe",
            "C:\\Python39\\python.exe",
            // Windows user installation
            "C:\\Users\\" + System.getProperty("user.name") + 
                "\\AppData\\Local\\Programs\\Python\\Python311\\python.exe",
            "C:\\Users\\" + System.getProperty("user.name") + 
                "\\AppData\\Local\\Programs\\Python\\Python310\\python.exe"
        };
        
        // Test each path
        for (String path : possiblePaths) {
            try {
                // Create a process to test if Python exists at this path
                ProcessBuilder pb = new ProcessBuilder(path, "--version");
                Process process = pb.start();
                int exitCode = process.waitFor();
                
                // Exit code 0 means success
                if (exitCode == 0) {
                    System.out.println("[PythonBridge] ✓ Found Python at: " + path);
                    return path;
                }
            } catch (Exception e) {
                // This path didn't work, try the next one
                // (Exception is expected when path doesn't exist)
            }
        }
        
        // No path worked - use default and hope it's in PATH
        System.out.println("[PythonBridge] ⚠ Warning: Could not auto-detect Python. Using 'python3'");
        return "python3";
    }
    
    // =========================================================================
    // METHOD 1: EXECUTE WITH COMMAND-LINE ARGUMENTS
    // =========================================================================
    
    /**
     * Execute a Python script with command-line arguments
     * 
     * THIS IS THE SIMPLEST METHOD FOR JAVA-PYTHON COMMUNICATION
     * 
     * HOW IT WORKS:
     * ┌─────────────────────────────────────────────────────────────┐
     * │  JAVA                           PYTHON                      │
     * │                                                             │
     * │  executeScript("predict.py",    import sys                  │
     * │      "5.1", "3.5", "1.4")  -->  args = sys.argv[1:]        │
     * │                                 # args = ["5.1","3.5","1.4"]│
     * │                                                             │
     * │  result.getStdout()        <--  print(json.dumps(result))  │
     * └─────────────────────────────────────────────────────────────┘
     * 
     * PROS:
     * - Simple to implement
     * - Works on all platforms
     * - No temporary files needed
     * 
     * CONS:
     * - Limited to string data
     * - Arguments visible in process list
     * - Not suitable for large data
     * 
     * @param scriptName Name of the Python script (e.g., "predict.py")
     * @param args Variable number of arguments to pass to the script
     * @return PythonResult containing stdout, stderr, and exit code
     */
    public PythonResult executeScript(String scriptName, String... args) {
        // Build the command as a list of strings
        // Format: [python_path, script_path, arg1, arg2, ...]
        List<String> command = new ArrayList<>();
        command.add(pythonPath);
        command.add(scriptsDirectory + File.separator + scriptName);
        
        // Add all provided arguments
        for (String arg : args) {
            command.add(arg);
        }
        
        // Log the command being executed (helpful for debugging)
        System.out.println("\n[PythonBridge] Executing command:");
        System.out.println("    " + String.join(" ", command));
        
        try {
            // ─────────────────────────────────────────────────────────────
            // STEP 1: Create ProcessBuilder
            // ProcessBuilder is Java's way to create operating system processes
            // ─────────────────────────────────────────────────────────────
            ProcessBuilder processBuilder = new ProcessBuilder(command);
            
            // Keep stdout and stderr separate for proper error handling
            processBuilder.redirectErrorStream(false);
            
            // ─────────────────────────────────────────────────────────────
            // STEP 2: Start the process
            // This actually launches Python with our script
            // ─────────────────────────────────────────────────────────────
            Process process = processBuilder.start();
            
            // ─────────────────────────────────────────────────────────────
            // STEP 3: Capture stdout (standard output)
            // This is where Python's print() statements go
            // ─────────────────────────────────────────────────────────────
            BufferedReader stdoutReader = new BufferedReader(
                new InputStreamReader(process.getInputStream())  // Yes, getInputStream() is for stdout!
            );
            
            // ─────────────────────────────────────────────────────────────
            // STEP 4: Capture stderr (standard error)
            // This is where Python's error messages and exceptions go
            // ─────────────────────────────────────────────────────────────
            BufferedReader stderrReader = new BufferedReader(
                new InputStreamReader(process.getErrorStream())
            );
            
            // ─────────────────────────────────────────────────────────────
            // STEP 5: Read all output
            // We read line by line and concatenate into strings
            // ─────────────────────────────────────────────────────────────
            StringBuilder stdout = new StringBuilder();
            StringBuilder stderr = new StringBuilder();
            String line;
            
            // Read stdout
            while ((line = stdoutReader.readLine()) != null) {
                stdout.append(line).append("\n");
            }
            
            // Read stderr
            while ((line = stderrReader.readLine()) != null) {
                stderr.append(line).append("\n");
            }
            
            // ─────────────────────────────────────────────────────────────
            // STEP 6: Wait for process to complete and get exit code
            // Exit code 0 = success, non-zero = error
            // ─────────────────────────────────────────────────────────────
            int exitCode = process.waitFor();
            
            // Return results wrapped in PythonResult object
            return new PythonResult(
                stdout.toString().trim(),
                stderr.toString().trim(),
                exitCode
            );
            
        } catch (Exception e) {
            // If anything goes wrong, return error result
            return new PythonResult(
                "",
                "Java Exception: " + e.getMessage(),
                -1
            );
        }
    }
    
    // =========================================================================
    // METHOD 2: EXECUTE WITH STDIN INPUT (Real-time streaming)
    // =========================================================================
    
    /**
     * Execute a Python script and send data via standard input (stdin)
     * 
     * THIS METHOD ALLOWS SENDING DATA AFTER THE SCRIPT STARTS
     * 
     * HOW IT WORKS:
     * ┌─────────────────────────────────────────────────────────────┐
     * │  JAVA                           PYTHON                      │
     * │                                                             │
     * │  executeWithStdin(             import sys                   │
     * │    "script.py",                data = sys.stdin.read()     │
     * │    "Hello Python!")  ──────>   # data = "Hello Python!"    │
     * │                                                             │
     * │  result.getStdout()  <──────   print(f"Got: {data}")       │
     * └─────────────────────────────────────────────────────────────┘
     * 
     * USE CASES:
     * - Sending multi-line text
     * - Sending JSON data
     * - Sending data that might contain special characters
     * 
     * @param scriptName Name of the Python script
     * @param stdinData Data to send to Python's stdin
     * @return PythonResult containing output and exit code
     */
    public PythonResult executeWithStdin(String scriptName, String stdinData) {
        List<String> command = new ArrayList<>();
        command.add(pythonPath);
        command.add(scriptsDirectory + File.separator + scriptName);
        
        System.out.println("\n[PythonBridge] Executing with stdin:");
        System.out.println("    Script: " + scriptName);
        System.out.println("    Input data length: " + stdinData.length() + " characters");
        
        try {
            ProcessBuilder processBuilder = new ProcessBuilder(command);
            processBuilder.redirectErrorStream(false);
            
            Process process = processBuilder.start();
            
            // ─────────────────────────────────────────────────────────────
            // KEY DIFFERENCE: Write to process's stdin BEFORE reading output
            // ─────────────────────────────────────────────────────────────
            BufferedWriter stdinWriter = new BufferedWriter(
                new OutputStreamWriter(process.getOutputStream())
            );
            
            // Send data to Python
            stdinWriter.write(stdinData);
            stdinWriter.flush();
            stdinWriter.close();  // IMPORTANT: Close to signal EOF to Python
            
            // Now read the output (same as before)
            BufferedReader stdoutReader = new BufferedReader(
                new InputStreamReader(process.getInputStream())
            );
            BufferedReader stderrReader = new BufferedReader(
                new InputStreamReader(process.getErrorStream())
            );
            
            StringBuilder stdout = new StringBuilder();
            StringBuilder stderr = new StringBuilder();
            String line;
            
            while ((line = stdoutReader.readLine()) != null) {
                stdout.append(line).append("\n");
            }
            while ((line = stderrReader.readLine()) != null) {
                stderr.append(line).append("\n");
            }
            
            int exitCode = process.waitFor();
            
            return new PythonResult(
                stdout.toString().trim(),
                stderr.toString().trim(),
                exitCode
            );
            
        } catch (Exception e) {
            return new PythonResult(
                "",
                "Java Exception: " + e.getMessage(),
                -1
            );
        }
    }
    
    // =========================================================================
    // METHOD 3: EXECUTE WITH JSON FILE (Complex data exchange)
    // =========================================================================
    
    /**
     * Execute a Python script using JSON files for data exchange
     * 
     * THIS METHOD IS BEST FOR COMPLEX/STRUCTURED DATA
     * 
     * HOW IT WORKS:
     * ┌─────────────────────────────────────────────────────────────┐
     * │  JAVA                           PYTHON                      │
     * │                                                             │
     * │  1. Write JSON to input.json    1. Read input.json          │
     * │     {"data": [...]}  ────────>  data = json.load(f)        │
     * │                                                             │
     * │  2. Call Python script          2. Process data             │
     * │     python script.py                                        │
     * │                                                             │
     * │  3. Read output.json   <─────── 3. Write output.json        │
     * │     result = {...}              json.dump(result, f)        │
     * └─────────────────────────────────────────────────────────────┘
     * 
     * PROS:
     * - Can handle any data structure
     * - Data persists for debugging
     * - No size limitations
     * 
     * CONS:
     * - Slower due to file I/O
     * - Requires cleanup of temp files
     * 
     * @param scriptName Name of the Python script
     * @param jsonInput JSON string to write to input file
     * @return PythonResult with output JSON in stdout
     */
    public PythonResult executeWithJsonFile(String scriptName, String jsonInput) {
        // Create paths for temporary JSON files
        String inputFile = scriptsDirectory + File.separator + "input_data.json";
        String outputFile = scriptsDirectory + File.separator + "output_data.json";
        
        System.out.println("\n[PythonBridge] Executing with JSON file exchange:");
        System.out.println("    Input file:  " + inputFile);
        System.out.println("    Output file: " + outputFile);
        
        try {
            // ─────────────────────────────────────────────────────────────
            // STEP 1: Write input JSON to file
            // ─────────────────────────────────────────────────────────────
            FileWriter writer = new FileWriter(inputFile);
            writer.write(jsonInput);
            writer.close();
            System.out.println("    ✓ Input JSON written");
            
            // ─────────────────────────────────────────────────────────────
            // STEP 2: Execute Python script with file paths as arguments
            // ─────────────────────────────────────────────────────────────
            PythonResult scriptResult = executeScript(scriptName, inputFile, outputFile);
            
            if (!scriptResult.isSuccess()) {
                return scriptResult;  // Return error if script failed
            }
            
            // ─────────────────────────────────────────────────────────────
            // STEP 3: Read output JSON from file
            // ─────────────────────────────────────────────────────────────
            File outFile = new File(outputFile);
            if (outFile.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(outFile));
                StringBuilder jsonOutput = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    jsonOutput.append(line);
                }
                reader.close();
                System.out.println("    ✓ Output JSON read");
                
                // Return with JSON output as stdout
                return new PythonResult(
                    jsonOutput.toString(),
                    scriptResult.getStderr(),
                    scriptResult.getExitCode()
                );
            } else {
                // Script didn't create output file - return script's stdout
                return scriptResult;
            }
            
        } catch (Exception e) {
            return new PythonResult(
                "",
                "Java Exception during JSON file exchange: " + e.getMessage(),
                -1
            );
        }
    }
    
    // =========================================================================
    // UTILITY METHODS
    // =========================================================================
    
    /**
     * Get the Python version installed on the system
     * Useful for verification and debugging
     * 
     * @return Python version string (e.g., "Python 3.11.0")
     */
    public String getPythonVersion() {
        try {
            ProcessBuilder pb = new ProcessBuilder(pythonPath, "--version");
            Process process = pb.start();
            
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream())
            );
            
            String version = reader.readLine();
            process.waitFor();
            
            return version != null ? version : "Unknown";
        } catch (Exception e) {
            return "Error getting version: " + e.getMessage();
        }
    }
    
    /**
     * Check if a Python package is installed
     * 
     * @param packageName Name of the package (e.g., "scikit-learn")
     * @return true if package is installed, false otherwise
     */
    public boolean isPackageInstalled(String packageName) {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                pythonPath, "-c", "import " + packageName
            );
            Process process = pb.start();
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            return false;
        }
    }
    
    // =========================================================================
    // GETTERS AND SETTERS
    // =========================================================================
    
    public String getPythonPath() {
        return pythonPath;
    }
    
    public void setPythonPath(String pythonPath) {
        this.pythonPath = pythonPath;
    }
    
    public String getScriptsDirectory() {
        return scriptsDirectory;
    }
    
    public void setScriptsDirectory(String scriptsDirectory) {
        this.scriptsDirectory = scriptsDirectory;
    }
}

