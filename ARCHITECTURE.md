# RepoCheck - Architecture Documentation

## Overview

RepoCheck follows the **MVVM (Model-View-ViewModel)** architecture pattern, providing clear separation of concerns and maintainable code structure. The application is organized into three distinct layers: Presentation, Domain, and Data.

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                      PRESENTATION LAYER                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │ HomeActivity │  │ Analyzing    │  │ Results      │          │
│  │              │  │ Activity     │  │ Activity     │          │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘          │
│         │                 │                  │                   │
│         └─────────────────▼──────────────────┘                   │
│                    ┌──────────────┐                              │
│                    │ AnalyzeVM    │ (ViewModel)                 │
│                    └──────┬───────┘                              │
└───────────────────────────┼──────────────────────────────────────┘
                            │
┌───────────────────────────▼──────────────────────────────────────┐
│                       DOMAIN LAYER                               │
│  ┌──────────────────┐  ┌─────────────────┐  ┌───────────────┐  │
│  │ RuleBased        │  │ AISuggestion    │  │HealthScorer   │  │
│  │ Analyzer         │  │ Generator       │  │               │  │
│  └──────────────────┘  └─────────────────┘  └───────────────┘  │
└───────────────────────────┼──────────────────────────────────────┘
                            │
┌───────────────────────────▼──────────────────────────────────────┐
│                        DATA LAYER                                │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │ RepoRepository│  │ GitHub API   │  │ Gemini AI    │          │
│  │              │  │ Service      │  │ Service      │          │
│  └──────────────┘  └──────────────┘  └──────────────┘          │
│         │                 │                  │                   │
│         └─────────────────▼──────────────────┘                   │
│                    ┌──────────────┐                              │
│                    │ Data Models  │                              │
│                    └──────────────┘                              │
└──────────────────────────────────────────────────────────────────┘
```

## Layer Breakdown

### 1. Presentation Layer (`ui/`)

**Responsibility**: Handle user interactions and display data

**Components**:
- **Activities**: Manage UI lifecycle and user interactions
  - `HomeActivity`: URL input and validation
  - `AnalyzingActivity`: Progress display and orchestration
  - `ResultsActivity`: Analysis results presentation
  
- **ViewModel**: Bridge between UI and domain logic
  - `AnalyzeViewModel`: Coordinates analysis flow, exposes LiveData for UI observation

**Key Patterns**:
- **LiveData**: Observable data holders for lifecycle-aware UI updates
- **View Binding**: Type-safe view access
- **Material Design**: Modern, accessible UI components

### 2. Domain Layer (`domain/`)

**Responsibility**: Business logic and analysis algorithms

**Components**:

**`analyzer/`**
- **RuleBasedAnalyzer**: Core static analysis engine
  - Documentation checks (README, LICENSE, docs/)
  - Structure analysis (folder depth, organization)
  - Code quality detection (large files, hardcoded values)
  - Best practices validation (.gitignore, dependencies)
  
- **AISuggestionGenerator**: Builds context for AI analysis
  - Summarizes repository structure
  - Compiles findings from rule-based analysis
  - Samples code snippets for AI review

**`scorer/`**
- **HealthScorer**: Calculates overall repository health
  - Weighted scoring algorithm (Documentation 25%, Structure 25%, Code Quality 30%, Best Practices 20%)
  - Color-coded severity levels
  - Label generation (Excellent, Good, Fair, Poor)

### 3. Data Layer (`data/`)

**Responsibility**: Data fetching, transformation, and external API communication

**Components**:

**`models/`**
- `GitHubRepository`: Repository metadata from GitHub API
- `FileNode`: Represents files/directories in repo tree
- `TreeResponse`: GitHub tree API response wrapper
- `FileContentResponse`: File content from GitHub
- `AnalysisResult`: Comprehensive analysis output with scores and findings

**`api/`**
- **GitHubApiService** (Retrofit interface):
  - `getRepository(owner, repo)`: Fetch repo metadata
  - `getTree(owner, repo, sha, recursive)`: Get file tree
  - `getFileContent(owner, repo, path)`: Fetch file content
  
- **GeminiService**: Google Generative AI wrapper
  - Initialize Gemini 1.5 Flash model
  - Build analysis prompts
  - Parse AI responses

**`repository/`**
- **RepoRepository**: Coordinates data operations
  - Fetches repository data from GitHub
  - Selects essential files for analysis (README, configs, top source files)
  - Handles API errors and rate limiting

## Data Flow

### Analysis Sequence

```
1. User Input (URL)
   ↓
2. GitHubUrlParser validates URL → Extract owner/repo
   ↓
3. AnalyzeViewModel.analyzeRepository(owner, repo)
   ↓
4. RepoRepository.getRepository() → GitHub API call
   ↓
5. RepoRepository.getFileTree() → GitHub API call
   ↓
6. RepoRepository.getEssentialFiles() → Multiple GitHub API calls
   ↓
7. RuleBasedAnalyzer.analyze() → Local static checks
   ↓
8. HealthScorer.calculateScore() → Compute overall score
   ↓
9. AISuggestionGenerator.build*() → Prepare AI context
   ↓
10. GeminiService.generateSuggestions() → AI API call
    ↓
11. AnalysisResult assembled
    ↓
12. LiveData emits result → ResultsActivity displays
```

## Key Design Decisions

### 1. MVVM Pattern
**Why**: Separates UI logic from business logic, making code testable and maintainable. ViewModels survive configuration changes (rotation).

### 2. Repository Pattern
**Why**: Abstracts data sources (GitHub API, Gemini API) from business logic. Makes it easy to add caching or swap APIs.

### 3. Retrofit for Networking
**Why**: Type-safe HTTP client with built-in JSON parsing, error handling, and async support.

### 4. LiveData for Reactive UI
**Why**: Lifecycle-aware observable pattern prevents memory leaks and ensures UI updates only when activity is active.

### 5. Rule-Based + AI Hybrid
**Why**: Rule-based analysis is fast, deterministic, and works offline. AI adds contextual insights that rules can't capture.

### 6. File Sampling Strategy
**Why**: Analyzing every file in large repos is slow and hits API rate limits. Sampling README + top source files provides sufficient context.

## Scoring Algorithm

### Category Weights
- **Documentation**: 25 points
- **Structure**: 25 points
- **Code Quality**: 30 points (highest weight - most impactful)
- **Best Practices**: 20 points

### Scoring Logic
Each category starts with maximum points and deducts based on findings:

**Documentation**:
- Missing README: -10 points
- Short README (<200 chars): -5 points
- Missing LICENSE: -5 points
- No docs folder: -5 points

**Structure**:
- No test folder: -10 points
- Deep nesting (>6 levels): -5 points
- No src/ folder (large repos): -5 points

**Code Quality**:
- Large files (>1000 lines): -3 points each (max -10)
- Hardcoded secrets: -10 points
- Multiple TODOs/FIXMEs: -5 points

**Best Practices**:
- Missing .gitignore: -5 points
- Missing dependency file: -5 points
- Missing lock file: -3 points

### Final Score
```java
overallScore = documentationPoints + structurePoints + codeQualityPoints + bestPracticesPoints
overallScore = clamp(0, 100, overallScore)
```

## Error Handling Strategy

### Network Errors
- **404**: "Repository not found" → Invalid URL or private repo
- **403**: "Rate limit exceeded" → Too many requests
- **Connection**: "Network error" → No internet

### Analysis Errors
- **Repo too large**: Skip repos with >1000 files
- **File fetch failure**: Log warning, continue without that file
- **AI failure**: Graceful degradation, show "AI unavailable"

### User Feedback
- Toast messages for immediate errors
- Progress text updates during analysis
- Error states returned via LiveData

## Testing Strategy

### Unit Tests (Recommended)
- `GitHubUrlParserTest`: Test URL parsing edge cases
- `HealthScorerTest`: Verify scoring math
- `RuleBasedAnalyzerTest`: Test detection rules with mock file data

### Integration Tests
- Mock Retrofit responses for GitHub API
- Test ViewModel → Repository flow

### UI Tests
- Espresso tests for critical UI flows

## Performance Considerations

### API Call Optimization
- **Batching**: Fetch tree recursively in one call
- **Sampling**: Only fetch top 5-10 source files
- **Caching**: NetworkModule configures OkHttp cache (optional)

### Memory Management
- ViewModels prevent activity re-creation leaks
- Large file content truncated before AI submission
- Gson streaming for large JSON responses

### Thread Management
- Network calls on background threads
- UI updates on main thread via LiveData
- Gemini SDK uses its own executor

## Security & Privacy

### No Authentication Required
- Uses GitHub's unauthenticated public API
- 60 requests/hour limit (sufficient for typical usage)

### Data Handling
- Repository code fetched transiently (not persisted)
- Only Gemini API key stored (SharedPreferences)
- No tracking or analytics

### API Key Security
- Gemini key stored locally (not in source code)
- Users provide their own key (free tier)
- Optional: Implement ProGuard obfuscation

## Extensibility Points

### Adding New Analysis Rules
1. Add check in `RuleBasedAnalyzer.analyze*()`
2. Update scoring in that method
3. Add error message to `Constants`

### Supporting More AI Models
1. Create new service interface (e.g., `OpenAIService`)
2. Implement prompt building
3. Update ViewModel to use new service

### Adding Export Features
1. Create `ExportService` in `utils/`
2. Generate PDF/HTML from `AnalysisResult`
3. Add share button in `ResultsActivity`

## Conclusion

RepoCheck demonstrates modern Android architecture with:
- ✅ Clean separation of concerns (MVVM)
- ✅ Dependency injection patterns (NetworkModule)
- ✅ Reactive UI (LiveData)
- ✅ REST API integration (Retrofit)
- ✅ AI SDK integration (Gemini)
- ✅ Material Design compliance

The architecture is scalable, testable, and maintainable - suitable for portfolio showcasing and real-world use.
