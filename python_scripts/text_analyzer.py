"""
╔═══════════════════════════════════════════════════════════════════════════════╗
║                           text_analyzer.py                                    ║
║                                                                               ║
║  PURPOSE: Demonstrate a second Python script that can be called from Java    ║
║           This script performs text analysis without ML dependencies         ║
║                                                                               ║
║  FEATURES:                                                                    ║
║    - Word count and character statistics                                      ║
║    - Sentence analysis                                                        ║
║    - Simple sentiment detection (positive/negative words)                     ║
║    - Reading level estimation                                                 ║
║                                                                               ║
║  USAGE:                                                                       ║
║    Method 1 (command line): python text_analyzer.py "Your text here"          ║
║    Method 2 (stdin):        echo "Your text" | python text_analyzer.py        ║
║    Method 3 (JSON file):    python text_analyzer.py input.json output.json    ║
╚═══════════════════════════════════════════════════════════════════════════════╝
"""

import sys
import json
import re
from collections import Counter

# =============================================================================
# SIMPLE SENTIMENT WORD LISTS
# =============================================================================

POSITIVE_WORDS = {
    'good', 'great', 'excellent', 'amazing', 'wonderful', 'fantastic', 'awesome',
    'love', 'happy', 'joy', 'beautiful', 'best', 'brilliant', 'perfect', 'nice',
    'pleasant', 'delightful', 'superb', 'outstanding', 'magnificent', 'terrific',
    'positive', 'success', 'successful', 'win', 'winner', 'like', 'enjoy'
}

NEGATIVE_WORDS = {
    'bad', 'terrible', 'awful', 'horrible', 'poor', 'worst', 'hate', 'sad',
    'angry', 'ugly', 'fail', 'failure', 'wrong', 'mistake', 'problem', 'issue',
    'negative', 'disappointing', 'disappointed', 'annoying', 'annoyed', 'boring',
    'dislike', 'unhappy', 'unfortunately', 'difficult', 'hard', 'impossible'
}


def analyze_text(text):
    """
    Perform comprehensive text analysis
    
    This function demonstrates Python's text processing capabilities,
    which can be called from Java for NLP tasks.
    
    Args:
        text (str): The text to analyze
        
    Returns:
        dict: Analysis results as a dictionary (will be converted to JSON)
    """
    
    # Handle empty input
    if not text or not text.strip():
        return {
            "status": "error",
            "message": "Empty text provided"
        }
    
    # Clean the text
    clean_text = text.strip()
    
    # ─────────────────────────────────────────────────────────────────────────
    # BASIC STATISTICS
    # ─────────────────────────────────────────────────────────────────────────
    
    # Character counts
    char_count = len(clean_text)
    char_count_no_spaces = len(clean_text.replace(" ", ""))
    
    # Word analysis
    words = re.findall(r'\b\w+\b', clean_text.lower())
    word_count = len(words)
    unique_words = len(set(words))
    
    # Sentence analysis (split on . ! ?)
    sentences = re.split(r'[.!?]+', clean_text)
    sentences = [s.strip() for s in sentences if s.strip()]
    sentence_count = len(sentences)
    
    # Average word length
    avg_word_length = sum(len(word) for word in words) / word_count if word_count > 0 else 0
    
    # Average sentence length (in words)
    avg_sentence_length = word_count / sentence_count if sentence_count > 0 else 0
    
    # ─────────────────────────────────────────────────────────────────────────
    # WORD FREQUENCY ANALYSIS
    # ─────────────────────────────────────────────────────────────────────────
    
    word_freq = Counter(words)
    most_common_words = word_freq.most_common(5)
    
    # ─────────────────────────────────────────────────────────────────────────
    # SIMPLE SENTIMENT ANALYSIS
    # ─────────────────────────────────────────────────────────────────────────
    
    positive_count = sum(1 for word in words if word in POSITIVE_WORDS)
    negative_count = sum(1 for word in words if word in NEGATIVE_WORDS)
    
    # Calculate sentiment score (-1 to 1)
    total_sentiment_words = positive_count + negative_count
    if total_sentiment_words > 0:
        sentiment_score = (positive_count - negative_count) / total_sentiment_words
    else:
        sentiment_score = 0
    
    # Determine sentiment label
    if sentiment_score > 0.2:
        sentiment_label = "positive"
    elif sentiment_score < -0.2:
        sentiment_label = "negative"
    else:
        sentiment_label = "neutral"
    
    # ─────────────────────────────────────────────────────────────────────────
    # READING LEVEL ESTIMATION (Flesch-Kincaid approximation)
    # ─────────────────────────────────────────────────────────────────────────
    
    # Count syllables (simple approximation)
    def count_syllables(word):
        word = word.lower()
        count = 0
        vowels = "aeiouy"
        if word[0] in vowels:
            count += 1
        for index in range(1, len(word)):
            if word[index] in vowels and word[index - 1] not in vowels:
                count += 1
        if word.endswith("e"):
            count -= 1
        if count == 0:
            count = 1
        return count
    
    total_syllables = sum(count_syllables(word) for word in words) if words else 0
    
    # Flesch-Kincaid Grade Level formula
    if sentence_count > 0 and word_count > 0:
        fk_grade = 0.39 * (word_count / sentence_count) + 11.8 * (total_syllables / word_count) - 15.59
        fk_grade = max(0, min(18, fk_grade))  # Clamp to 0-18 range
    else:
        fk_grade = 0
    
    # Grade level label
    if fk_grade < 6:
        reading_level = "Elementary"
    elif fk_grade < 9:
        reading_level = "Middle School"
    elif fk_grade < 12:
        reading_level = "High School"
    else:
        reading_level = "College"
    
    # ─────────────────────────────────────────────────────────────────────────
    # BUILD RESULT DICTIONARY
    # ─────────────────────────────────────────────────────────────────────────
    
    result = {
        "status": "success",
        "input_preview": clean_text[:100] + "..." if len(clean_text) > 100 else clean_text,
        "statistics": {
            "characters": char_count,
            "characters_no_spaces": char_count_no_spaces,
            "words": word_count,
            "unique_words": unique_words,
            "sentences": sentence_count,
            "avg_word_length": round(avg_word_length, 2),
            "avg_sentence_length": round(avg_sentence_length, 2)
        },
        "word_frequency": {
            "most_common": [{"word": word, "count": count} for word, count in most_common_words]
        },
        "sentiment": {
            "positive_words_found": positive_count,
            "negative_words_found": negative_count,
            "score": round(sentiment_score, 3),
            "label": sentiment_label
        },
        "readability": {
            "flesch_kincaid_grade": round(fk_grade, 1),
            "reading_level": reading_level,
            "syllables": total_syllables
        }
    }
    
    return result


def main():
    """
    Main entry point - handles different input methods
    
    Method 1: Command-line argument
        python text_analyzer.py "Text to analyze"
        
    Method 2: JSON file input/output
        python text_analyzer.py input.json output.json
        
    Method 3: Standard input (stdin)
        echo "Text to analyze" | python text_analyzer.py
    """
    
    # ─────────────────────────────────────────────────────────────────────────
    # METHOD 1: Command-line argument (single string)
    # ─────────────────────────────────────────────────────────────────────────
    if len(sys.argv) == 2 and not sys.argv[1].endswith('.json'):
        text = sys.argv[1]
        result = analyze_text(text)
        print(json.dumps(result, indent=2))
        return
    
    # ─────────────────────────────────────────────────────────────────────────
    # METHOD 2: JSON file input/output
    # ─────────────────────────────────────────────────────────────────────────
    if len(sys.argv) == 3 and sys.argv[1].endswith('.json'):
        input_file = sys.argv[1]
        output_file = sys.argv[2]
        
        try:
            # Read input JSON
            with open(input_file, 'r') as f:
                input_data = json.load(f)
            
            # Get text from input (support different key names)
            text = input_data.get('text') or input_data.get('content') or input_data.get('data', '')
            
            # Analyze
            result = analyze_text(text)
            
            # Write output JSON
            with open(output_file, 'w') as f:
                json.dump(result, f, indent=2)
            
            print(json.dumps({"status": "success", "output_file": output_file}))
            
        except FileNotFoundError:
            print(json.dumps({"status": "error", "message": f"Input file not found: {input_file}"}))
            sys.exit(1)
        except json.JSONDecodeError as e:
            print(json.dumps({"status": "error", "message": f"Invalid JSON in input file: {str(e)}"}))
            sys.exit(1)
        return
    
    # ─────────────────────────────────────────────────────────────────────────
    # METHOD 3: Read from stdin
    # ─────────────────────────────────────────────────────────────────────────
    if len(sys.argv) == 1:
        # Check if there's data on stdin
        if not sys.stdin.isatty():
            text = sys.stdin.read()
            result = analyze_text(text)
            print(json.dumps(result, indent=2))
            return
    
    # ─────────────────────────────────────────────────────────────────────────
    # USAGE HELP
    # ─────────────────────────────────────────────────────────────────────────
    usage = {
        "status": "error",
        "message": "Invalid arguments",
        "usage": {
            "method_1": "python text_analyzer.py \"Your text here\"",
            "method_2": "python text_analyzer.py input.json output.json",
            "method_3": "echo \"Your text\" | python text_analyzer.py"
        }
    }
    print(json.dumps(usage, indent=2))
    sys.exit(1)


if __name__ == "__main__":
    main()

