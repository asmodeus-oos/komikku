# Upstream Sync & Cherry-Pick Rules (Mandatory)

When pulling, merging, or cherry-picking commits from `upstream` (`https://github.com/komikku-app/komikku.git`) or Mihon / TachiyomiSY:

1. **Pull ONLY commits that fix or complement our app:**
   - Bug fixes, crash fixes, memory leak fixes, security fixes, network/extension compatibility fixes, performance improvements, or helpful non-conflicting features.
2. **NEVER break or overwrite our custom design or rules:**
   - **NEVER** revert or overwrite `KmkTheme`, `KmkDesignSystem.kt`, `KmkPrimitives.kt`, `KmkControls.kt`, `KmkShapeTokens`, or `KmkTypography`.
   - **NEVER** reintroduce `MaterialExpressiveTheme`, `DynamicMaterialExpressiveTheme`, stock M3 `AlertDialog` / `OutlinedTextField` / `Switch` / `Checkbox` / `RadioButton` / `FilterChip`, sharp corners (`RectangleShape` / `ZeroCornerSize` / `0.dp`–`4.dp`), full-width opaque dock backing bands, or sponsor/donation UI.
   - **NEVER** flip `UiPreferences.themeDarkAmoled` default back to `false` or remove `haze` frosted floating chrome.
3. **Adapt UI changes on pick:**
   - Review every upstream diff before applying (`git show --stat` + full patch).
   - If a valuable upstream fix touches Compose UI, adapt only its logic into our `Kmk*` components and keep all `// KMK -->` … `// KMK <--` markers intact.
   - Check `ISSUES.md` and delete any entry fixed by the picked commit in the same commit.
4. **Verify before pushing to our fork (`origin` = `asmodeus-oos/komikku`):**
   - Run `./gradlew spotlessApply && ./gradlew spotlessCheck && ./gradlew assembleDebug && ./gradlew testDebugUnitTest`.
   - Confirm `git branch --show-current` is not `master`/`main` and `git remote get-url origin` points to `asmodeus-oos/komikku` (NEVER push to `komikku-app/komikku`).
