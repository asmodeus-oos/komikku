# Known issues

Problems found in Komikku's code that are known but not fixed yet, usually because they are rare, minor or need a bigger change than the work that found them. Each entry says where the problem is, how to hit it, what a fix looks like, and whether upstream (mihon / TachiyomiSY) has fixed it.

When you fix an entry, delete it in the same commit. When you find a problem you won't fix now, add it here instead of leaving it in a review or a commit message. Keep each entry self-contained: name files and functions rather than line numbers, which go stale. Entries are grouped by area (downloads, WebView, Cloudflare): add a new one next to the entries it relates to, the same file or class first, and only at the end when it relates to none.

Severity: **race** = only under a thread-timing window, **minor** = small user impact, **leak** = resources kept longer than needed, **performance** = slow or unresponsive under load, **convention** = breaks a rule in `AGENTS.md` without a user-visible bug.

---

## The cherry-pick log's copy check treats app names in code as the same name

- **Severity:** minor (only the cherry-pick log tooling; needs an SY copy whose only difference is an app name in code)
- **Where:** `APP_NAME_RE` and its use in `diff_lines`, in `.claude/skills/cherrypick-log/update_cherrypick_log.py`.
- **What happens:** `diff_lines` replaces Mihon, Tachiyomi, TachiyomiSY and Komikku with one placeholder on every changed line, so that strings such as "… stored in Mihon" match their SY copy. It also does so in code, and the pattern has no word boundary at the end, so `MihonSettings` and `TachiyomiSettings` compare as the same identifier. `copy_check` can then find no difference between an SY copy and its mihon original that differ only in such a name, and the SY row becomes `O` without review. The README says the names count as one only in strings.
- **How to hit it:** an SY copy of a mihon commit that keeps a `Tachiyomi…` class or function where mihon renamed it to `Mihon…`, with no other difference. `update` marks the SY row `O` once master has the mihon commit.
- **Fix:** replace the names only in user-facing text: in string resources (`i18n*/**/strings.xml`, `plurals.xml`) and inside string literals of code lines, leaving identifiers alone.
- **Upstream:** not applicable (Komikku's own tooling).

## The cherry-pick log's `update` can overwrite a `mark` made while it runs

- **Severity:** race (only the cherry-pick log tooling; needs two processes writing `cherrypick_log.md` at once)
- **Where:** `cmd_update` and `cmd_mark` in `.claude/skills/cherrypick-log/update_cherrypick_log.py`.
- **What happens:** `cmd_update` reads the log's rows at the start, spends seconds to minutes fetching and detecting, then rewrites the whole file from that snapshot. A `mark` (or another `update`) that writes the file in between is lost: its status and note disappear with no warning. Two agents working in the same checkout hit this: one `update` rewrote the log while another session amended the commit holding it, dropping 576 rows' statuses and notes until the file was restored from git.
- **How to hit it:** start `update` (with a fetch, so it runs long), and run `mark <hash> --note …` from another shell before it finishes. The note is gone afterwards.
- **Fix:** take an exclusive lock (`fcntl.flock` on a lock file next to the log) around read-modify-write in both commands, or have `cmd_update` re-read the file just before writing and refuse (or merge Status and Notes) when it changed since the start.
- **Upstream:** not applicable (Komikku's own tooling).

## The cherry-pick log's `added_by` can't find a library declared with `group =` and `name =`

- **Severity:** minor (only the cherry-pick log tooling; neither mihon's nor TachiyomiSY's catalogs use that form today)
- **Where:** `name_pattern` and `Builder.added_by` in `.claude/skills/cherrypick-log/update_cherrypick_log.py`.
- **What happens:** `added_by` finds the upstream commit that first added a missing dependency by searching for `group:artifact` as a whole name. A catalog line written as `x = { group = "g", name = "a", version.ref = "v" }` never contains `g:a`, so the search finds nothing (or only an older build-script line), and Details say ``added by: not found`` instead of naming the commit and its status. `catalog_entries` itself reads that form fine, so the dependency is still reported missing.
- **How to hit it:** an upstream commit adds a library in the `group =` / `name =` form, and a later Renovate bump of it, co-authored by a person, is missing here.
- **Fix:** also search with a pattern that matches both fields on one line, such as `group *= *"g".*name *= *"a"` (and the reverse order), and take the oldest commit either search finds.
- **Upstream:** not applicable (Komikku's own tooling).

## `sync_log_rows.py` can put the rows a pick touched in the wrong order

- **Severity:** minor (only the cherry-pick log's order; the next full `update` corrects it)
- **Where:** `place` in `.claude/skills/cherry-pick/sync_log_rows.py`.
- **What happens:** `place` moves each row the pick touched to just above the next row that follows it in the order `update` computed, and leaves every other row where it was. When that `update` also moved rows the pick didn't touch (for example the SY-only commits that follow an SY copy which a pick detached from its mihon original), the untouched rows keep their old order, which can disagree with the computed one. The touched rows are then placed against neighbors in that old order, and two of them can end up swapped: with rows `a, b, c, d`, touched rows `a, b` and computed order `a, d, b, c`, the result is `b, c, a, d`.
- **How to hit it:** pick a commit whose `mark` changes a row that anchors other rows (an SY copy whose mihon original becomes `O`), so that `update --no-fetch` moves rows the pick didn't touch, then run `sync_log_rows.py`.
- **Fix:** keep the touched rows in their computed order among themselves: place them as one sequence, each relative to the nearest untouched row that keeps its relative position in both orders, or also move the untouched rows `update` moved because of the touched ones.
- **Upstream:** not applicable (Komikku's own tooling).

## Sync can take an entry's library state from a stale time after migration 49

- **Severity:** minor (needs conflicting changes made on two devices before they updated, with one of them not synced before then)
- **Where:** `data/src/main/sqldelight/tachiyomi/migrations/49.sqm`, and the merge in `mergeMangaLists` in `app/src/main/java/eu/kanade/tachiyomi/data/sync/service/SyncService.kt`, which takes the library state from the side with the newer `favoriteModifiedAt`.
- **What happens:** migration 49 can't recover every real library time from the stored data, so the first sync after updating can settle three cases the wrong way:
  - **Migrated entries:** migration 49 replaces the refresh-stamped times of library entries with their `date_added`, but `MigrateMangaUseCase` keeps the old entry's `dateAdded` when migrating with replace. So the new entry's time is the date it was first added on the old source, not the migration time, and a removal made on the other device in between wins and drops the entry from this device's library once that removal has reached the sync file (migration 49 clears one that hasn't, see the next case).
  - **Removals made before updating:** migration 49 clears the time on every entry outside the library, since before migration 48 opening a page stamped one there too, and those stamps can't be told apart from removals. Sync doesn't send an entry without a time, so a removal not synced before updating comes back from a device that still has the entry in its library. This also clears the real times of removals made since migration 48 on v1.14.2 and preview builds, and stops syncing the reading progress of entries outside the library until they're added or removed again.
  - **Page opens already synced:** the clear only reaches this device's database. The sync file keeps every entry a past sync wrote to it, stale times included, and the merge keeps entries that only the file has, so a page-open stamp that a sync uploaded before updating, or that a device not updated yet still sends, can still be newer than this device's add time (from `date_added`, see migrated entries) and drop the entry from its library. With sync running on app start or library update, most stamps made before updating are already in the file.
- **How to hit it:**
  - Migrated entries: on device 1, migrate an entry to X with replace and don't sync. On device 2, remove X after its original add date but before the migration, and sync. Update device 1 and sync: X leaves its library.
  - Removals: on device 1, remove X and don't sync, while device 2 still has X in its library. Update both and sync: X is back in device 1's library.
  - Page opens: on device 1, add X and don't sync. On device 2, still on v1.14.1, open X's page without adding it, then sync (or sync later from v1.14.2, which no longer stamps opens but still sends the old stamp). Update device 1 and sync: X leaves its library.
- **Fix:** none from stored data, which doesn't record the migration time or tell a page open from a removal, and the sync file doesn't record which build wrote a time either. Only times stamped before migration 49 runs on every syncing device are affected: since then the trigger stamps the time of each add and removal, a migration included.
- **Upstream:** not applicable; `favorite_modified_at` sync is Komikku's.
