# Gemini AI Prompts Used in RepoCheck

## Internal AI Analysis Prompt

This document details the exact prompt structure used when querying Google Gemini 1.5 Flash for repository analysis suggestions.

### Prompt Template

```
You are a code review expert. Analyze this GitHub repository and provide constructive feedback.

**Repository:** {repoName}
**Primary Language:** {language}

**Repository Structure:**
{structureSummary}

**Rule-Based Analysis Findings:**
{ruleBasedFindings}

**Code Samples:**
{codeSamples}

**Please provide:**
1. Suggested structural improvements
2. Code readability observations
3. Missing documentation areas
4. Best practice recommendations
5. Overall quality assessment

Keep your response concise and actionable (max 500 words).
```

### Example Prompt (Actual)

For repository `square/retrofit`:

```
You are a code review expert. Analyze this GitHub repository and provide constructive feedback.

**Repository:** square/retrofit
**Primary Language:** Java

**Repository Structure:**
Total Files: 342
Total Directories: 67
Max Depth: 5 levels

Top-level structure:
- .github/
- retrofit/
- retrofit-adapters/
- retrofit-converters/
- retrofit-mock/
- samples/
- website/
- build.gradle
- settings.gradle
- README.md
- LICENSE.txt

**Rule-Based Analysis Findings:**
Documentation Score: 25/25
  (No issues found)

Structure Score: 25/25
  (No issues found)

Code Quality Score: 28/30
  - 2 file(s) > 1000 lines

Best Practices Score: 20/20
  (No issues found)

**Code Samples:**

--- File: README.md ---
# Retrofit

A type-safe HTTP client for Android and Java.

For more information please see the website...
(truncated)

--- File: retrofit/src/main/java/retrofit2/Retrofit.java ---
package retrofit2;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
...
(truncated)

**Please provide:**
1. Suggested structural improvements
2. Code readability observations
3. Missing documentation areas
4. Best practice recommendations
5. Overall quality assessment

Keep your response concise and actionable (max 500 words).
```

### Prompt Design Rationale

**1. Role Setting**
- "You are a code review expert" → Primes model for technical analysis

**2. Context Provision**
- Repository name and language → Helps AI understand tech stack
- Structure summary → Gives big-picture view
- Rule-based findings → Highlights specific issues
- Code samples → Concrete examples for analysis

**3. Structured Output**
- 5 specific categories → Ensures comprehensive coverage
- Word limit (500) → Prevents verbose responses

**4. Tone Guidance**
- "Constructive feedback" → Avoids overly critical responses
- "Actionable" → Focuses on practical suggestions

### Response Handling

The AI response is displayed verbatim in the Results screen under "AI Suggestions" card. No post-processing is applied to maintain transparency.

### Fallback Behavior

If the Gemini API fails:
- Error is logged
- User sees: "AI suggestions temporarily unavailable"
- Rule-based analysis still completes normally

### Token Optimization

To stay within Gemini's free tier limits:
- Code samples truncated to 500 chars per file
- Maximum 3 files included
- Structure summary limited to top-level folders

### Future Improvements

Potential prompt enhancements:
- Include commit frequency and recency
- Add contributor count context
- Reference language-specific best practices
- Compare against similar successful repos
