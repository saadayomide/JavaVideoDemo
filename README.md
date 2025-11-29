# Java-Python Integration Demo (Maven Project)

## 📋 Project Overview

This **Maven-based** project demonstrates connecting Java and Python through multiple data exchange methods, with comprehensive **JUnit 5** testing.

### Features
- ✅ Machine Learning: Iris flower classification (scikit-learn)
- ✅ Text Analysis: Sentiment, readability, statistics
- ✅ Three data exchange methods
- ✅ JUnit 5 test suite with 17+ tests
- ✅ Maven build system

---

## 📁 Project Structure (Maven)

```
VideoDemo/
├── pom.xml                                    # Maven configuration
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── demo/
│   │               ├── IrisClassifierDemo.java    # Main application
│   │               ├── PythonBridge.java          # Python execution utility
│   │               └── PythonResult.java          # Result container
│   └── test/
│       └── java/
│           └── com/
│               └── demo/
│                   └── PythonBridgeTest.java      # JUnit 5 tests
├── python_scripts/
│   ├── train_model.py                         # ML training
│   ├── predict.py                             # ML prediction
│   ├── text_analyzer.py                       # Text analysis
│   └── requirements.txt                       # Python dependencies
└── README.md
```

---

## 🔧 Prerequisites

- **Java JDK 11+**
- **Maven 3.6+**
- **Python 3.8+**
- **pip**

---

## 🚀 Quick Start

### 1. Install Python Dependencies
```bash
cd "/Users/ayoisthegoat/Desktop/Education/JAVA Programming/VideoDemo/python_scripts"
pip install -r requirements.txt
```

### 2. Compile with Maven
```bash
cd "/Users/ayoisthegoat/Desktop/Education/JAVA Programming/VideoDemo"
mvn compile
```

### 3. Run Tests with Maven
```bash
mvn test
```

### 4. Run Main Application
```bash
mvn exec:java -Dexec.mainClass="com.demo.IrisClassifierDemo"
```

---

## 🧪 JUnit 5 Test Suite

The project includes **17+ comprehensive tests** organized into groups:

| Test Group | Tests | Description |
|------------|-------|-------------|
| **Python Bridge Basics** | 3 | Python detection, version, package check |
| **Iris ML Model** | 6 | Training, predictions, parameterized tests |
| **Text Analysis** | 4 | Basic analysis, sentiment detection |
| **Data Exchange** | 3 | Command-line, stdin, JSON file |
| **Error Handling** | 2 | Non-existent scripts, invalid input |
| **PythonResult Class** | 3 | Unit tests for result container |

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=PythonBridgeTest
```

### Expected Output
```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.demo.PythonBridgeTest

═════════════════════════════════════════════════════════════
         JAVA-PYTHON INTEGRATION TEST SUITE
═════════════════════════════════════════════════════════════

  ✓ Python detected at: python3
  ✓ Python version: Python 3.11.0
  ✓ scikit-learn is installed
  ✓ Model trained and saved successfully
  ✓ Correctly predicted Setosa
  ✓ Correctly predicted Versicolor
  ✓ Correctly predicted Virginica
  ...

[INFO] Tests run: 17, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

# 🎥 COMPLETE VIDEO DEMO SCRIPT

## **PART 1: INTRODUCTION (0:00 - 0:30)**

**Say:** "In this demo, I'll show Java-Python integration using Maven and JUnit 5 testing."

```bash
# Show project structure
cd "/Users/ayoisthegoat/Desktop/Education/JAVA Programming/VideoDemo"
ls -la
cat pom.xml
```

---

## **PART 2: SHOW PROJECT STRUCTURE (0:30 - 1:00)**

**Say:** "This is a standard Maven project with source and test directories."

```bash
# Show Maven structure
ls -la src/main/java/com/demo/
ls -la src/test/java/com/demo/
ls -la python_scripts/
```

---

## **PART 3: INSTALL PYTHON DEPENDENCIES (1:00 - 1:30)**

**Say:** "First, let's install the Python dependencies."

```bash
cd "/Users/ayoisthegoat/Desktop/Education/JAVA Programming/VideoDemo/python_scripts"
pip install -r requirements.txt
```

---

## **PART 4: TEST PYTHON SCRIPTS DIRECTLY (1:30 - 2:15)**

**Say:** "Let's verify the Python scripts work before calling from Java."

```bash
# Train the model
python3 train_model.py

# Verify model files
ls -la *.pkl

# Test prediction
python3 predict.py 5.1 3.5 1.4 0.2

# Test text analyzer
python3 text_analyzer.py "Java and Python integration is amazing!"
```

---

## **PART 5: SHOW JAVA CODE (2:15 - 3:30)**

**Say:** "Now let's look at the Java code."

```bash
cd "/Users/ayoisthegoat/Desktop/Education/JAVA Programming/VideoDemo"

# Show PythonBridge (core class)
cat src/main/java/com/demo/PythonBridge.java

# Show main application
cat src/main/java/com/demo/IrisClassifierDemo.java

# Show JUnit tests
cat src/test/java/com/demo/PythonBridgeTest.java
```

**Key points:**
- "PythonBridge uses ProcessBuilder to execute Python"
- "I have three data exchange methods: args, stdin, and JSON files"
- "Tests use JUnit 5 with @Nested groups and @ParameterizedTest"

---

## **PART 6: MAVEN COMPILE (3:30 - 3:45)**

**Say:** "Let's compile with Maven."

```bash
cd "/Users/ayoisthegoat/Desktop/Education/JAVA Programming/VideoDemo"
mvn compile
```

---

## **PART 7: RUN JUNIT TESTS (3:45 - 5:00)** ⭐ KEY SECTION

**Say:** "Now the important part - running the JUnit 5 test suite."

```bash
mvn test
```

**Wait for tests to complete and show:**
- All 17+ tests passing
- Test groups (Nested classes)
- BUILD SUCCESS message

**Say:** "All tests pass, verifying ML predictions, text analysis, and data exchange methods."

---

## **PART 8: RUN MAIN APPLICATION (5:00 - 6:30)** ⭐ DEMO

**Say:** "Now let's run the interactive application."

```bash
mvn exec:java -Dexec.mainClass="com.demo.IrisClassifierDemo"
```

**Interactive Demo:**

| Step | Press | What to Say |
|------|-------|-------------|
| 1 | `2` | "Testing sample flowers - Java calls Python 3 times" |
| 2 | `1` | Enter: `5.0`, `3.4`, `1.5`, `0.2` - "Custom measurements" |
| 3 | `5` | "Text analysis with sentiment detection" |
| 4 | `6` | "JSON file exchange - most complex method" |
| 5 | `7` | "Summary of all three data exchange methods" |
| 6 | `8` | "Exit" |

---

## **PART 9: CONCLUSION (6:30 - 7:00)**

**Say:** 
> "This demo showed:
> 1. Java calling Python using ProcessBuilder
> 2. Three data exchange methods
> 3. ML model integration
> 4. JUnit 5 testing with 17 passing tests
> 5. Maven build system
>
> This technique works for any Python functionality - AI, data analysis, or image processing. Thank you!"

---

# 📋 COMPLETE COMMAND SEQUENCE

```bash
# ═══════════════════════════════════════════════════════════════
#                    MAVEN PROJECT COMMANDS
# ═══════════════════════════════════════════════════════════════

# 1. SHOW STRUCTURE
cd "/Users/ayoisthegoat/Desktop/Education/JAVA Programming/VideoDemo"
ls -la
cat pom.xml

# 2. INSTALL PYTHON DEPENDENCIES
cd "/Users/ayoisthegoat/Desktop/Education/JAVA Programming/VideoDemo/python_scripts"
pip install -r requirements.txt

# 3. TEST PYTHON DIRECTLY
python3 train_model.py
python3 predict.py 5.1 3.5 1.4 0.2
python3 text_analyzer.py "This is amazing!"

# 4. MAVEN COMPILE
cd "/Users/ayoisthegoat/Desktop/Education/JAVA Programming/VideoDemo"
mvn compile

# 5. MAVEN TEST (JUnit 5)
mvn test

# 6. RUN MAIN APPLICATION
mvn exec:java -Dexec.mainClass="com.demo.IrisClassifierDemo"

# Interactive: 2 → 1 (5.0, 3.4, 1.5, 0.2) → 5 → 6 → 7 → 8
```

---

## 🛠️ Troubleshooting

### "mvn: command not found"
- Install Maven: `brew install maven` (macOS) or download from maven.apache.org

### "Python not found"
- Ensure Python 3 is installed and in PATH
- The code auto-detects common Python locations

### "Tests fail"
- Run `pip install scikit-learn numpy` first
- Ensure you're in project root when running `mvn test`

---

## 📝 Evaluation Criteria Coverage

| Criteria | How Addressed |
|----------|---------------|
| **Technical correctness** | ✅ 17+ JUnit tests verify all functionality |
| **Code quality** | ✅ Maven structure, packages, extensive comments |
| **Explanation clarity** | ✅ Detailed README, inline comments, video script |
| **Organization** | ✅ Standard Maven layout, JUnit test groups |
| **Final demo** | ✅ Interactive app + test suite |

---

## 📜 Author

**Your Name**  
Date: November 2024
