### Archived branches

- archive/cleanup-remove-comments-and-unused-files
  - Tip: 8479b7b
  - Link: https://github.com/yehia2030/MomProj/tree/archive/cleanup-remove-comments-and-unused-files
  - Highlights:
    - Security: iOS Keychain Services integration; non-blocking HTTP auth client; token refresh + logout.
    - Auth: Centralized bearer injection; improved AuthenticatedHttpClientProvider and caching.
    - Cleanup: Large comment/dead code removal; docs reorg under `.github/instructions/*`.
    - Fixes: Base64 extraction logic; DI configs; automatic auth after registration; iOS error handling.

- archive/feature-dashboard-implementation
  - Tip: 10bbfc6
  - Link: https://github.com/yehia2030/MomProj/tree/archive/feature-dashboard-implementation
  - Highlights:
    - Dashboard parity (TASK-009): iOS native TabView; Android FAB retained; header initials consistency.
    - State/Auth: iOS logout data clearing; AppStateManager auth checking; local authorization data sources.
    - Networking: Base URL alignment to port 8000; kotlinx serializer fix.
    - Docs/Tasks: Updated current tasks and acceptance criteria pointers.

### Recover or compare from tags

- Create branch from tag:
  - `git switch -c hotfix/cleanup-archive tags/archive/cleanup-remove-comments-and-unused-files`
  - `git switch -c hotfix/dashboard-archive tags/archive/feature-dashboard-implementation`
- Compare with main:
  - `git diff main...tags/archive/cleanup-remove-comments-and-unused-files`
  - `git diff main...tags/archive/feature-dashboard-implementation`
- Inspect tag metadata:
  - `git show --no-patch --pretty=fuller tags/archive/cleanup-remove-comments-and-unused-files`
  - `git show --no-patch --pretty=fuller tags/archive/feature-dashboard-implementation`
