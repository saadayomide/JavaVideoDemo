package com.demo;

/**
 * ╔═══════════════════════════════════════════════════════════════════════════╗
 * ║                           PythonResult.java                               ║
 * ║                                                                           ║
 * ║  Container class for Python script execution results                      ║
 * ║                                                                           ║
 * ║  This class encapsulates all the output from running a Python script:     ║
 * ║    - stdout: Normal output (print statements)                             ║
 * ║    - stderr: Error output (exceptions, warnings)                          ║
 * ║    - exitCode: Process exit code (0 = success)                            ║
 * ╚═══════════════════════════════════════════════════════════════════════════╝
 * 
 * USAGE:
 *   PythonResult result = pythonBridge.executeScript("script.py", "arg1");
 *   if (result.isSuccess()) {
 *       String output = result.getStdout();
 *   } else {
 *       String error = result.getStderr();
 *   }
 * 
 * @author Your Name
 * @version 1.0
 */
public class PythonResult {
    
    /** Standard output from Python (print statements) */
    private String stdout;
    
    /** Standard error from Python (exceptions, errors) */
    private String stderr;
    
    /** Exit code (0 = success, non-zero = error) */
    private int exitCode;
    
    /**
     * Constructor
     * @param stdout Standard output content
     * @param stderr Standard error content
     * @param exitCode Process exit code
     */
    public PythonResult(String stdout, String stderr, int exitCode) {
        this.stdout = stdout;
        this.stderr = stderr;
        this.exitCode = exitCode;
    }
    
    /**
     * Get the standard output
     * @return Content printed to stdout by Python
     */
    public String getStdout() {
        return stdout;
    }
    
    /**
     * Get the standard error
     * @return Error messages from Python
     */
    public String getStderr() {
        return stderr;
    }
    
    /**
     * Get the exit code
     * @return 0 for success, non-zero for error
     */
    public int getExitCode() {
        return exitCode;
    }
    
    /**
     * Check if the script executed successfully
     * @return true if exit code is 0
     */
    public boolean isSuccess() {
        return exitCode == 0;
    }
    
    /**
     * String representation for debugging
     */
    @Override
    public String toString() {
        return "PythonResult{\n" +
               "  exitCode=" + exitCode + ",\n" +
               "  stdout='" + stdout + "',\n" +
               "  stderr='" + stderr + "'\n" +
               "}";
    }
}

