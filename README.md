# RepoCheck - AI-Powered GitHub Repository Analyzer

<div align="center">

**Static Analysis + AI Insights for Public GitHub Repositories**

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://www.android.com/)
[![Minimum API](https://img.shields.io/badge/API-24%2B-brightgreen.svg)](https://android-arsenal.com/api?level=24)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

</div>

## 📱 About

**RepoCheck** is an Android application that performs comprehensive static analysis on public GitHub repositories. It combines rule-based quality checks with AI-powered suggestions from Google Gemini to provide actionable insights for improving code quality, structure, and best practices.

### ✨ Key Features

- **📊 Rule-Based Analysis**: Automated checks for documentation, structure, code quality, and best practices
- **🤖 AI-Powered Insights**: Gemini 1.5 Flash provides contextual suggestions for improvement
- **📈 Health Score (0-100)**: Quantified repository quality assessment
- **🔍 Four Analysis Categories**:
  - **Documentation** (25%): README quality, LICENSE, docs folder
  - **Structure** (25%): Folder organization, nesting depth, test presence
  - **Code Quality** (30%): File size, hardcoded values, code smells
  - **Best Practices** (20%): .gitignore, dependency management, lock files
- **🚀 No Authentication Required**: Analyzes public repositories using GitHub's public REST API
- **🎨 Clean Material Design UI**: Intuitive user experience with modern Android design patterns

## 🏗️ Architecture

**Pattern**: Model-View-ViewModel (MVVM)

```
┌─────────────────────────────────────────┐
│         Presentation Layer              │
│  (Activities, ViewModels, XML Layouts)  │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│          Domain Layer                   │
│  (RuleBasedAnalyzer, HealthScorer,      │
│   AISuggestionGenerator)                │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│           Data Layer                    │
│  (Models, API Services, Repository)     │
└─────────────────────────────────────────┘
```

### Package Structure

```
com.repocheck/
├── data/
│   ├── models/          # Data models (GitHubRepository, FileNode, AnalysisResult)
│   ├── api/             # API services (GitHubApiService, GeminiService)
│   └── repository/      # Repository layer (RepoRepository)
├── domain/
│   ├── analyzer/        # Business logic (RuleBasedAnalyzer, AISuggestionGenerator)
│   └── scorer/          # Scoring algorithm (HealthScorer)
├── ui/
│   ├── home/            # Home screen (URL input)
│   ├── analyzing/       # Analysis progress screen
│   └── results/         # Results display screen
└── utils/               # Utilities (NetworkModule, GitHubUrlParser, Constants)
```

## 🛠️ Tech Stack

| Component | Technology |
|-----------|------------|
| Language | Java |
| Architecture | MVVM |
| UI | XML with Material Design Components |
| Networking | Retrofit 2.9.0 + OkHttp 4.12.0 |
| JSON Parsing | Gson 2.10.1 |
| AI Model | Google Gemini 1.5 Flash (via Generative AI SDK 0.1.2) |
| GitHub API | GitHub REST API v3 (public endpoints) |
| Min SDK | Android 7.0 (API 24) |
| Target SDK | Android 14 (API 34) |

## 🚀 Setup Instructions

###  Prerequisites

- **Android Studio** Hedgehog (2023.1.1) or newer
- **JDK 8** or higher
- **Gemini API Key** (free): Get yours at [Google AI Studio](https://makersuite.google.com/app/apikey)

### Installation

1. **Clone or open the project**
   ```bash
   # Navigate to the project directory
   cd c:\Users\yasha\AndroidStudioProjects\ssmad\RepoCheck
   ```

2. **Open in Android Studio**
   - File → Open → Select `RepoCheck` folder
   - Wait for Gradle sync to complete

3. **Configure Gemini API Key**
   - Run the app
   - On first launch, you'll be prompted to enter your Gemini API key
   - Alternatively, you can skip this step (AI suggestions will be disabled)

4. **Run the app**
   - Connect an Android device or start an emulator (API 24+)
   - Click Run (▶️) in Android Studio

## 📖 Usage

### Step 1: Enter GitHub URL
Paste a public GitHub repository URL in the format:
```
https://github.com/owner/repo
```

**Example:**
```
https://github.com/square/retrofit
```

### Step 2: Analysis
The app will:
1. Fetch repository metadata
2. Analyze file structure (up to 1000 files)
3. Fetch essential files (README, configs, top source files)
4. Run rule-based quality checks
5. Generate AI-powered suggestions

This typically takes **10-30 seconds** depending on repository size.

### Step 3: View Results
Review the analysis report with:
- Overall health score (0-100)
- Category-wise breakdown with specific issues
- AI suggestions for improvement
- Color-coded severity indicators

## 🔍 Analysis Details

### Rule-Based Checks

**Documentation**
- ✅ README.md presence and quality (>200 characters)
- ✅ LICENSE file presence
- ✅ Documentation folder

**Structure**
- ✅ Test folder presence
- ✅ Folder nesting depth (<6 levels recommended)
- ✅ Source code organization

**Code Quality**
- ✅ Large files detection (>1000 lines)
- ✅ Hardcoded secrets patterns (API keys, tokens)
- ✅ TODO/FIXME comment count

**Best Practices**
- ✅ .gitignore presence
- ✅ Dependency files (package.json, build.gradle, pom.xml)
- ✅ Lock files (package-lock.json, yarn.lock)

### AI Suggestions

Gemini AI analyzes:
- Repository structure and organization
- Code readability (from sampled files)
- Missing documentation areas
- Best practice recommendations
- Overall quality assessment

## ⚠️ Limitations

- **Public Repositories Only**: Cannot analyze private repos (no authentication)
- **GitHub API Rate Limit**: 60 requests/hour (unauthenticated)
- **Repository Size**: Repos with >1000 files are skipped to avoid timeouts
- **File Sampling**: Analyzes README + top 5-10 source files only
- **Static Analysis Only**: No code execution or runtime analysis
- **AI Availability**: Requires internet connection and valid Gemini API key

## 🔐 Privacy & Ethics

- **Read-Only Access**: Uses GitHub's public API (no write operations)
- **No Data Storage**: Repository code is not stored on device
- **No Private Repos**: Explicitly rejects private repository analysis
- **No Auto-Modification**: Analysis only, no automatic code changes

## 🐛 Error Handling

| Error | Cause | Solution |
|-------|-------|----------|
| "Repository not found" | Invalid URL or private repo | Check URL and ensure repo is public |
| "Rate limit exceeded" | Too many requests (60/hour) | Wait ~1 hour before retrying |
| "Repository too large" | >1000 files in tree | Try analyzing a smaller repository |
| "Network error" | No internet connection | Check connectivity |
| "AI suggestions unavailable" | Missing/invalid Gemini key | Configure API key in app |

## 📁 Project Files

- **Gradle Files**: `build.gradle`, `settings.gradle`, `app/build.gradle`
- **Manifest**: `app/src/main/AndroidManifest.xml`
- **Source Code**: `app/src/main/java/com/repocheck/`
- **Resources**: `app/src/main/res/`
- **Documentation**: `README.md`, `ARCHITECTURE.md`, `RESUME_DESCRIPTION.md`

## 🎯 Future Enhancements

- [ ] Optional GitHub authentication for higher rate limits
- [ ] PDF/HTML report export
- [ ] Repository comparison feature
- [ ] Trending repositories discovery
- [ ] Offline caching of recent analyses
- [ ] Dark mode support
- [ ] Multi-language support (i18n)

## 📄 License

This project is licensed under the MIT License. See [LICENSE](LICENSE) file for details.

## 👨‍💻 Developer

Built as a showcase Android project demonstrating:
- Clean Architecture (MVVM)
- REST API integration (Retrofit)
- AI SDK integration (Google Gemini)
- Modern Android development practices
- Material Design implementation

---

**Disclaimer**: RepoCheck provides AI-assisted static analysis suggestions, not definitive code reviews. Use professional judgment when applying recommendations.
