# GIT & GITHUB — Version Control (Complete Notes)

---

## ⚠️ CORRECTIONS TO MY RAW NOTES (read first)

### A. Concept corrections
1. **Staging area is not "where Git knows what to track and what to ignore".** The staging area (also called the *index*) is a **draft of your next commit**: the exact snapshot `git commit` will record. "What to ignore" is the job of `.gitignore`.
2. **"`git stage` for staging area changes" is wrong.** The command to see staged changes is **`git diff --staged`** (same as `git diff --cached`). `git stage` is just an alias of `git add`.
3. **`git commit -a -m "msg"` does not commit "directly to the working directory".** It automatically stages all **modified and deleted files that are already tracked**, then commits them. **New (untracked) files are NOT included.**
4. **`git add <file>` stages new files AND modified files**, not only "untracked" ones.
5. **Commit hash.** The ID in my log is **`789bbe5`** (the `c` and `]` in my notes came from a typo). It is the **SHA-1 hash of the commit object** (the content tree + parent commit + author + date + message), not a checksum of "a file". It is 40 hex characters; Git shows only the first 7 as an abbreviation. If anything in the commit or its history changes, the hash changes, which is how Git provides integrity.
6. **Git ≠ GitHub.** *Git* is the version control tool that runs on my machine. *GitHub / GitLab / Bitbucket* are **hosting services** for remote repositories. "Remote repo" means the copy of the repository stored there.
7. **Distributed VCS has no technically "central" repo.** *Every clone is a full repository with the complete history.* "Central" (GitHub) is only a team convention. Also, a centralized VCS's weakness is a **single point of failure** (server down/lost = no history, no commits for anyone), and most operations need a network connection.
8. **`master` vs `main`.** Git's historical default branch name was `master`. GitHub switched its default to `main` in 2020, and Git lets you choose (`init.defaultBranch`). My output shows `On branch main`, so my install already uses `main`. A branch name has no special meaning to Git.
9. **"HTTPS needs login every time" is outdated.** GitHub **no longer accepts your account password** for Git over HTTPS (since 2021). You use a **Personal Access Token (PAT)** or **Git Credential Manager** (bundled with Git for Windows), which logs you in through the browser once and caches it. SSH needs a key set up once per machine.
10. **`ssh-keygen -o` is outdated.** `-o` meant "use the new OpenSSH key format", which has been the default for years. Use `ssh-keygen -t ed25519 -C "email"` (the file will be `id_ed25519` / `id_ed25519.pub`; plain `ssh-keygen` with `-t rsa` gives `id_rsa`, which is what my notes show). **Only the `.pub` (public) key goes to GitHub. Never share or paste the private key.**
11. **"LF will be replaced by CRLF" is a warning, not an error.** Windows uses CRLF line endings, Linux/macOS use LF. Git on Windows (`core.autocrlf=true`) converts so the repo stays consistent. It is harmless.
12. **`git rm --cached file` stops tracking, but:** (a) it will show up as untracked again unless I add it to `.gitignore`; (b) the file **stays in old commits** (history); (c) `git rm file` (without `--cached`) deletes it from disk too. **`.gitignore` only affects untracked files.** A file already tracked stays tracked.
13. **`git branch -M main`** means *force-rename the current branch to `main`* (`-m` = rename, `-M` = rename even if the name exists).
14. **`user.name` / `user.email` are identity labels stamped on commits, not login credentials.** They do not authenticate me to GitHub. Changing them later does **not** rewrite old commits. The `…@users.noreply.github.com` address is GitHub's privacy email, used so my real email isn't exposed in public commits.
15. **`Remove-Item -Recurse -Force .git` permanently deletes the entire history** (my project files stay). Use it only to deliberately start over. (cmd: `rmdir /s /q .git`; Linux/macOS: `rm -rf .git`.)
16. **"Local version control" wording.** Saving `chapter1_v1`, `chapter1_v2` by hand is *manual* versioning, which is error-prone. A real local VCS (e.g., RCS) is a tool that keeps versions in a local database. Both share the same problem: everything lives on one machine, so no collaboration and no backup if the PC fails.
17. **Typos/merged commands in my notes:** `git statuc` → `git status`; `gti` → `git`; `git init git add readme.md` → two separate commands; `lightweitgh` → lightweight.

### B. About my GitLearning session
18. `git status` showed `.idea/` and `GitLearning.iml` as untracked. These are **IntelliJ-generated** files and should **not** be committed (put them in `.gitignore`). The `.gitignore` file itself **should** be committed.
19. **Tags are not pushed by default.** `git push` does not send tags; use `git push origin v1.0` or `git push origin --tags`.

---

## 1. What is Version Control?

While building a project we create many versions/updates. If I keep editing the same file, the **previous data is lost**. Saving every update as a new file (`chapter1_final`, `chapter1_final2`) is messy. **Version control = the ability to record changes and go back to any previous version.** A **Version Control System (VCS)** provides it.

### Three types of VCS

| Type | How it works | Advantage | Disadvantage |
|---|---|---|---|
| **Local VCS** | Versions stored in a database on **my own machine** | Simple, offline | No collaboration; PC crash = everything lost |
| **Centralized (CVCS)**, e.g., SVN, CVS | One **central server** holds the history. I check out a copy, make changes, send them back | Everyone can access the same code; admin control | **Single point of failure**: server down = no one can commit/see history; needs network |
| **Distributed (DVCS)**, e.g., **Git** | **Every developer has the full repository + complete history locally**; a remote (GitHub) is used for sharing | Works offline, fast, many backups, flexible branching | Slightly steeper learning curve |

### Why Git
- **Distributed**, **fast** (almost everything is local), **cheap branching**, **open source**, simple model, huge ecosystem.
- Created in **2005 by Linus Torvalds** for Linux kernel development after the free license of the proprietary tool **BitKeeper** was withdrawn.
- Git stores **snapshots** of the project at each commit (not just file differences), and identifies everything by SHA-1 hashes.

### Git vs GitHub
| Git | GitHub (GitLab, Bitbucket) |
|---|---|
| Tool installed on my computer | Online hosting service for Git repositories |
| Tracks history locally | Adds sharing, **pull requests**, issues, code review, Actions (CI/CD) |
| Works without internet | Needs internet |

> Two things Git provides: **(1) version control** and **(2) collaboration**.

---

## 2. Installing and Configuring Git

```
C:\Users\usedp>git --version
git version 2.56.0.windows.2

C:\Users\usedp>git config
error: no action specified                      # git config needs an action/key

C:\Users\usedp>git config --global --list
fatal: unable to read config file 'C:/Users/usedp/.gitconfig': No such file or directory
                                                # first time: file doesn't exist yet

C:\Users\usedp>git config --global user.name "Aachal Vaishnav"
C:\Users\usedp>git config --global user.email "160655330+aachal-vaishnav@users.noreply.github.com"

C:\Users\usedp>git config --global --list
user.name=Aachal Vaishnav
user.email=160655330+aachal-vaishnav@users.noreply.github.com
```
This creates `C:\Users\usedp\.gitconfig`. Git stamps this name/email on **every commit I make from now on**.

### Config levels
| Level | Flag | File | Scope |
|---|---|---|---|
| System | `--system` | Git install folder | All users on the machine |
| **Global** | `--global` | `~/.gitconfig` (`C:\Users\<you>\.gitconfig`) | **My user, all repos** |
| Local | *(none)* | `<repo>/.git/config` | **One repo** only |

Priority: **local > global > system** (e.g., use a work email in one repo, personal email elsewhere).

Useful:
```bash
git config user.name                          # read a value
git config --list --show-origin               # all values and which file they come from
git config --global init.defaultBranch main   # new repos start with 'main'
git config --global core.autocrlf true        # Windows (use 'input' on Mac/Linux)
```

**GitHub noreply email:** GitHub Settings → Emails → "Keep my email addresses private". Format: `ID+username@users.noreply.github.com`. If *"Block command line pushes that expose my email"* is on, pushing commits with a real private email is rejected.

---

## 3. The Three Areas and Three States ⭐

```
 Working Directory          Staging Area (Index)          Local Repository (.git)
 (my files on disk)         (draft of next commit)        (permanent history)
        │                           │                              │
        │────── git add ───────────►│                              │
        │                           │────── git commit ───────────►│
        │◄───────────────── git restore <file> ────────────────────│ (discard changes)
        │                           │◄── git restore --staged ─────│ (unstage)
```

| State | Meaning |
|---|---|
| **Modified** | Changed in the working directory, not yet staged |
| **Staged** | Marked to go into the next commit |
| **Committed** | Safely stored in the local repository |

Why a staging area? It lets me **choose exactly what goes into each commit** (e.g., 2 of 5 changed files, even specific lines with `git add -p`), producing clean, logical commits.

### What `git status` messages mean
| Message | Meaning |
|---|---|
| `Untracked files` | New files Git has never seen |
| `Changes to be committed` | Staged |
| `Changes not staged for commit` | Tracked file modified but not staged |
| `nothing to commit, working tree clean` | Everything committed |
| `No commits yet` | Brand-new repo, no history |

---

## 4. Core Local Workflow (my GitLearning session)

### 4.1 `git init`
```
PS C:\Users\usedp\IdeaProjects\GitLearning> git init
Initialized empty Git repository in C:/Users/usedp/IdeaProjects/GitLearning/.git/
```
Creates the hidden **`.git/` folder**, which holds the entire history, config, and branches. **Deleting `.git` deletes the repo history** (project files stay).

### 4.2 `git status` (nothing tracked yet)
```
On branch main

No commits yet

Untracked files:
  (use "git add <file>..." to include in what will be committed)
        .gitignore
        .idea/
        GitLearning.iml
        notes.md
        src/

nothing added to commit but untracked files present (use "git add" to track)
```

### 4.3 Stage a file: `git add`
```
git add src/Main.java        # stage one file
git add .                    # stage everything in the current folder (careful: respects .gitignore)
git add -A                   # stage all changes (new, modified, deleted)
```
```
On branch main
No commits yet

Changes to be committed:
  (use "git rm --cached <file>..." to unstage)
        new file:   src/Main.java

Untracked files:
        .gitignore
        .idea/
        GitLearning.iml
```

### 4.4 `git log` before any commit
```
PS> git log
fatal: your current branch 'main' does not have any commits yet
```

### 4.5 `git commit`
```
PS> git commit -m "First Commit of Main.java"
[main (root-commit) 789bbe5] First Commit of Main.java
 1 file changed, 7 insertions(+)
 create mode 100644 src/Main.java
```
| Part | Meaning |
|---|---|
| `main` | branch the commit went to |
| `root-commit` | the **first commit** (it has no parent) |
| `789bbe5` | abbreviated commit hash (SHA-1) |
| `1 file changed, 7 insertions(+)` | summary of the change |
| `100644` | file mode: regular, non-executable file |

**Commit message rules:** short, logical, imperative ("Add divide method"), ≤ ~50 chars. Companies often prefix a **ticket/issue ID** (`PROJ-123: Fix NPE in login`) so commits link to the issue tracker (Jira etc.). Another common style: **Conventional Commits** (`feat:`, `fix:`, `docs:`). Make **small, focused commits**.
`git commit` without `-m` opens an editor for a longer message.

### 4.6 `git log`
```
commit 789bbe5af68cb8b0052853eaa75d66e95cfbae37 (HEAD -> main)
Author: Aachal Vaishnav <160655330+aachal-vaishnav@users.noreply.github.com>
Date:   Thu Oct 15 18:21:45 2026 +0530

    First Commit of Main.java
```
- **`HEAD`** = pointer to *where I currently am* (normally the latest commit of the current branch). `HEAD -> main` means HEAD is on branch `main`.
- The 40-char hash uniquely identifies the commit. **Integrity:** the hash is computed from the commit's content *and its parent's hash*, so changing any old commit changes every hash after it. Git can't be silently tampered with.

Handy variants:
```bash
git log --oneline                 # 789bbe5 First Commit of Main.java
git log --oneline --graph --all   # branch graph
git log -3                        # last 3 commits
git log --stat                    # files changed per commit
git log -p                        # full diff per commit
```

### 4.7 `git commit -a -m "msg"`
Stages **tracked** modified/deleted files and commits in one step. A shortcut for `git add -u` + `git commit`.
⚠️ It **ignores new untracked files**.

### 4.8 `git diff`: see exact changes
After editing `Main.java` (adding one line):
```
PS> git status
Changes not staged for commit:
        modified:   src/Main.java

warning: in the working copy of 'src/Main.java', LF will be replaced by CRLF the next time Git touches it

PS> git diff
diff --git a/src/Main.java b/src/Main.java
index d93a022..4afd2ea 100644
--- a/src/Main.java
+++ b/src/Main.java
@@ -3,5 +3,6 @@
 public class Main {
     public static void main(String[] args) {
         System.out.println("Just for Git Learn");
+        System.out.println("Update to understand git diff");
     }
 }
\ No newline at end of file
```
How to read it:
| Part | Meaning |
|---|---|
| `a/… b/…` | old version (a) vs new version (b) |
| `index d93a022..4afd2ea` | hash of the file content before..after |
| `--- / +++` | old / new file |
| `@@ -3,5 +3,6 @@` | hunk: old = starting line 3, 5 lines; new = starting line 3, 6 lines |
| `+` line | added |
| `-` line | removed |
| `\ No newline at end of file` | the file's last line has no trailing newline |

| Command | Compares |
|---|---|
| `git diff` | **Working directory ↔ staging area** (unstaged changes) |
| `git diff --staged` | **Staging area ↔ last commit** (what the next commit will contain) |
| `git diff HEAD` | Working directory ↔ last commit (everything) |
| `git diff A B` | Two branches/commits |

### 4.9 Stop tracking a file
```bash
git rm --cached notes.md      # remove from Git's tracking, KEEP the file on disk
# then add "notes.md" to .gitignore so it doesn't show up as untracked again
git rm notes.md               # remove from Git AND delete from disk
```
(Still present in older commits; the next commit records the removal.)

---

## 5. `.gitignore`

A text file at the repo root listing files/folders Git should **not track** (build output, IDE files, secrets, logs).

| Pattern | Meaning |
|---|---|
| `target/` | ignore the folder `target` |
| `*.log` | ignore all `.log` files |
| `/config.txt` | only the root-level file |
| `!keep.log` | **except** this file |
| `# text` | comment |

```gitignore
# Build output (Maven/Gradle)
target/
build/
out/
*.class

# IntelliJ
.idea/
*.iml

# Eclipse / VS Code
.classpath
.project
.settings/
.vscode/

# OS files
.DS_Store
Thumbs.db

# Secrets / local config (NEVER commit passwords, API keys)
.env
application-local.properties

# Logs
*.log
```
Rules:
- **Commit the `.gitignore` itself.**
- It affects **only untracked files**. To ignore a file already committed: `git rm --cached <file>`, add it to `.gitignore`, commit.
- Debug why a file is ignored: `git check-ignore -v <file>`.
- Templates: GitHub offers a "Java" `.gitignore` when creating a repo; **Spring Initializr** generates one too (that's why my `JUnitLearning` project already had `.gitignore` and `.gitattributes`).
- ⚠️ **Never commit secrets** (DB passwords, API keys). Deleting them in a later commit does **not** remove them from history; they stay in old commits. Rotate (change) the leaked secret.

---

## 6. Remote Repositories & GitHub

### 6.1 Creating a new GitHub repo
| Option | Notes |
|---|---|
| Owner / Repository name | Use `kebab-case`; no spaces |
| Description | Optional |
| **Public** | Anyone can **see and clone**; only collaborators can push |
| **Private** | Only me and invited people can see it |
| Add **README** | Project description (`README.md`, shown on repo home page) |
| Add **.gitignore** | Pick a template (e.g., Java) |
| Choose a **License** | MIT, Apache-2.0, GPL… A repo **with no license = "all rights reserved"**: others can view it but legally can't reuse it |

> If I'm pushing an **existing local project**, create the GitHub repo **empty** (no README/.gitignore/license), otherwise histories differ and the first push is rejected (see tricky Q&A).

GitHub's "quick setup" commands (new local project):
```bash
echo "# GitLearning" >> README.md     # create README
git init                             # create local repo
git add README.md                    # stage
git commit -m "first commit"         # commit
git branch -M main                   # name the branch main
git remote add origin <URL>          # link local repo to the GitHub repo
git push -u origin main              # upload and set upstream tracking
```
For an **existing local repo** only the last 3 commands are needed (`branch -M`, `remote add`, `push -u`).

### 6.2 What is `origin`? ⭐
- **`origin` is just the default *nickname (alias)* for a remote URL.** It's not magic; it could be named anything.
- `git remote add origin <URL>` = "remember this URL under the name origin". `git clone` creates it automatically.
- The same repo can have **several remotes** (e.g., `origin` = my fork, `upstream` = the original project).

```bash
git remote -v                       # list remotes with URLs
# origin  https://github.com/aachal-vaishnav/GitLearning.git (fetch)
# origin  https://github.com/aachal-vaishnav/GitLearning.git (push)
git remote add upstream <URL>       # add another remote
git remote rename origin github     # rename
git remote set-url origin <newURL>  # change URL (e.g., HTTPS → SSH)
git remote remove upstream
git remote show origin              # details
```
- **`origin/main`** is a **remote-tracking branch**: my local, read-only bookmark of where `main` was on `origin` the last time I fetched/pulled/pushed.
- **`git push -u origin main`**: pushes local `main` to `origin` and sets **upstream** (`-u`), linking local `main` ↔ `origin/main`. After that, plain `git push` / `git pull` work without arguments. Check with `git branch -vv`.

### 6.3 `git clone`
```bash
git clone https://github.com/<user>/<repo>.git
git clone https://github.com/<user>/<repo>.git my-folder   # custom folder name
git clone --depth 1 <URL>                                  # shallow: only latest snapshot (faster)
git clone -b dev <URL>                                     # clone and check out branch 'dev'
```
Clone does: creates folder → `git init` → adds remote **`origin`** → downloads the **entire history** → checks out the default branch → sets up tracking. Don't clone inside another Git repo.

| `git init` | `git clone` |
|---|---|
| Start a **new** repo from my local files | **Copy an existing** remote repo to my machine |

### 6.4 HTTPS vs SSH (connecting to GitHub)

| | HTTPS | SSH |
|---|---|---|
| URL | `https://github.com/user/repo.git` | `git@github.com:user/repo.git` |
| Auth | **Personal Access Token** or Git Credential Manager (browser login), cached after first use | **Key pair**: set up **once per machine** |
| Setup | Easiest to start; works through firewalls | One-time key setup, then no prompts |

**SSH setup (once per machine):**
```bash
ssh-keygen -t ed25519 -C "your_email@example.com"   # press Enter for default path; set a passphrase
# Creates TWO files in ~/.ssh (Windows: C:\Users\<you>\.ssh):
#   id_ed25519      ← PRIVATE key (never share)
#   id_ed25519.pub  ← PUBLIC key (give this to GitHub)

ls -a                          # list files (Windows PowerShell: ls also works)
cd ~/.ssh
cat id_ed25519.pub             # print the public key; copy the whole line
```
Then: GitHub → **Settings → SSH and GPG keys → New SSH key** → paste → Save.
```bash
ssh -T git@github.com          # test: "Hi <username>! You've successfully authenticated…"
git remote set-url origin git@github.com:<user>/<repo>.git   # switch an existing repo to SSH
git push -u origin main
```
(My notes' `id_rsa.pub` is the RSA equivalent; the first connection also asks to trust GitHub's host fingerprint.)

**GitHub Desktop** is a GUI that does clone/commit/push/pull without commands. Fine to use, but interviews expect command-line knowledge.

---

## 7. Branching & Merging (addition)

A **branch** is a lightweight, movable **pointer to a commit**. That's why branching is instant and cheap in Git. `HEAD` points to the branch I'm on.

```
            feature-login
                  │
 A ── B ── C ── D ── E
                 │
               main  (HEAD)
```

```bash
git branch                    # list local branches (* = current)
git branch -a                 # include remote-tracking branches
git branch feature-login      # create
git switch feature-login      # move to it  (older: git checkout feature-login)
git switch -c feature-login   # create AND switch
git branch -d feature-login   # delete (only if merged);  -D = force delete
```

### Merge
```bash
git switch main
git merge feature-login
```
| Type | When | Result |
|---|---|---|
| **Fast-forward** | `main` has no new commits since the branch was created | Pointer just moves forward; linear history, no merge commit |
| **3-way merge** | Both branches have new commits | Git creates a **merge commit** with two parents |

`git merge --no-ff x` forces a merge commit even when fast-forward is possible.

### Merge conflict
Happens when **both branches changed the same lines** (or one deleted a file the other edited). Different lines of the same file merge automatically.
```
<<<<<<< HEAD
System.out.println("Hello from main");
=======
System.out.println("Hello from feature");
>>>>>>> feature-login
```
Resolve:
1. Open the file, choose/combine the code, **delete the markers** (`<<<<<<<`, `=======`, `>>>>>>>`).
2. `git add <file>`
3. `git commit` (or `git merge --continue`).
   Abort: `git merge --abort`.

### Rebase (concept)
`git rebase main` (on a feature branch) **replays my commits on top of main**, giving a linear history. It **rewrites commit hashes**, so **never rebase commits that are already pushed/shared.**

| Merge | Rebase |
|---|---|
| Preserves true history (merge commit) | Linear, cleaner history |
| Safe on shared branches | Rewrites history; only for my own local/unpushed work |

---

## 8. Fetch, Pull, Push (addition)

| Command | What it does |
|---|---|
| `git fetch` | Downloads new commits from the remote into **remote-tracking branches** (`origin/main`). **Doesn't touch my working files** (safe) |
| `git pull` | = **`git fetch` + `git merge`** (updates my current branch). `git pull --rebase` = fetch + rebase |
| `git push` | Uploads my local commits to the remote |

```
 Local repo ── git push ──► Remote (origin)
 Local repo ◄─ git fetch ─── Remote       (updates origin/main only)
 Local repo ◄─ git pull  ─── Remote       (fetch + merge into my branch)
```
**Push rejected** (`! [rejected] main -> main (fetch first)` / non-fast-forward): the remote has commits I don't have. Fix: `git pull` (resolve conflicts if any) → `git push`.
Never use `git push --force` on a shared branch (it overwrites others' work). If unavoidable, use `--force-with-lease`.

---

## 9. Undoing Things (addition)

| Goal | Command |
|---|---|
| Discard unstaged changes in a file | `git restore <file>` ⚠️ permanent |
| Unstage a file (keep the changes) | `git restore --staged <file>` (older: `git reset HEAD <file>`) |
| Change last commit's message / add a forgotten file | `git commit --amend` (only if **not pushed**) |
| Undo last commit, keep changes **staged** | `git reset --soft HEAD~1` |
| Undo last commit, keep changes **unstaged** | `git reset HEAD~1` (`--mixed`, the default) |
| Undo last commit **and discard changes** | `git reset --hard HEAD~1` ⚠️ |
| Safely undo an **already pushed** commit | `git revert <hash>` (adds a *new* commit that reverses it) |
| Shelve work-in-progress | `git stash` → later `git stash pop` (`git stash list`) |
| Recover "lost" commits after a bad reset | `git reflog` (log of where HEAD has been) |

**`reset` rewrites history (local only); `revert` adds a new commit (safe for shared branches).**

---

## 10. Tags

A **tag** is a permanent, human-friendly label on a specific commit, mostly used to mark **releases** (`v1.0`, `v2.1.3`). Unlike a branch, a tag **doesn't move**.

| | Lightweight | Annotated ⭐ |
|---|---|---|
| What it is | Just a pointer to a commit | A full Git object with **tagger name, email, date, message** (can be GPG-signed) |
| Create | `git tag v1.0` | `git tag -a v1.0 -m "First stable release"` |
| Use | Temporary/private bookmarks | **Releases** (recommended) |

```bash
git tag                              # list tags
git tag -a v1.0 -m "msg"             # annotated tag on current commit
git tag -a v0.9 789bbe5 -m "msg"     # tag an OLDER commit
git show v1.0                        # tag info + the commit + its diff
git push origin v1.0                 # tags are NOT pushed by default
git push origin --tags               # push all tags
git tag -d v1.0                      # delete locally
git push origin --delete v1.0        # delete on remote
git switch --detach v1.0             # inspect that version (detached HEAD)
```
- Naming: **semantic versioning** `MAJOR.MINOR.PATCH` (breaking.feature.bugfix).
- GitHub **Releases** are built on top of tags.
- **Maven link:** a release version `1.0.0` in `pom.xml` (not `-SNAPSHOT`) is usually tagged `v1.0.0`; the `maven-release-plugin` can create that tag automatically.
- **Detached HEAD:** HEAD points straight at a commit instead of a branch (happens when checking out a tag/hash). Commits made there belong to no branch; create one with `git switch -c new-branch` to keep them.

---

## 11. Working with Other People's Repositories ⭐

### 11.1 Three situations

| Situation | Write access? | What I do |
|---|---|---|
| **Just use/read** a public repo | No | `git clone` (pushing fails with 403) |
| **Team/company repo** (I'm a **collaborator**) | Yes | Clone → **feature branch** → push branch → **Pull Request** |
| **Open-source / someone else's repo** | No | **Fork** → clone my fork → branch → push to my fork → **Pull Request** to the original |

### Fork vs Clone vs Branch
| | What it is | Where |
|---|---|---|
| **Fork** | My own **copy of someone's repo on GitHub** (under my account) | GitHub (server side) |
| **Clone** | A **copy of a repo on my computer** | Local |
| **Branch** | A separate line of work **inside one repo** | Inside a repo |

### 11.2 Workflow A: shared repo with collaborators (typical job workflow)
1. **Owner** adds me: repo → Settings → Collaborators → Add people. I accept the email invite.
2. `git clone <url>`
3. Sync: `git switch main` → `git pull`
4. Create a branch: `git switch -c feature/reverse-string`
5. Code, then `git add` + `git commit -m "..."` (small commits)
6. `git push -u origin feature/reverse-string`
7. On GitHub click **Compare & pull request**: base = `main`, compare = my branch. Write a title/description, add reviewers, link the issue (`Closes #12`).
8. **Review:** reviewers comment/request changes. I push more commits to the **same branch** and the PR updates automatically.
9. **CI checks** (GitHub Actions running `./mvnw clean test`) must pass.
10. **Merge** the PR, then delete the branch:
    - *Merge commit* (keeps all commits), *Squash and merge* (1 commit), *Rebase and merge* (linear)
11. Clean up locally:
```bash
git switch main
git pull
git branch -d feature/reverse-string
git fetch --prune            # remove stale remote-tracking branches
```
**Team rules:** never commit directly to `main`; keep branches **short-lived**; open **small PRs**; pull often. Companies enforce this with **branch protection rules** (required reviews, passing checks, no force-push).

### 11.3 Workflow B: contributing to someone else's repo (Fork + PR)

```
   upstream  (owner/repo)  ──── Fork button ────►  origin  (me/repo, on GitHub)
       ▲                                              │
       │                                         git clone / git push
       │                                              ▼
       └──── Pull Request ◄─────────────────────  local clone
       │
       └──── git fetch upstream (to stay in sync) ──► local clone
```
```bash
# 1. Fork on GitHub (button), then clone MY fork:
git clone https://github.com/<me>/<repo>.git
cd <repo>

# 2. Add the original repo as 'upstream':
git remote add upstream https://github.com/<owner>/<repo>.git
git remote -v
# origin    https://github.com/<me>/<repo>.git      (my fork)
# upstream  https://github.com/<owner>/<repo>.git   (original)

# 3. Keep my fork up to date:
git fetch upstream
git switch main
git merge upstream/main
git push origin main                 # (GitHub's "Sync fork" button does the same)

# 4. Work on a branch (never on main):
git switch -c fix-typo-readme
# ...edit...
git add .
git commit -m "Fix typo in README"
git push -u origin fix-typo-readme

# 5. On GitHub: open a Pull Request from  me/repo:fix-typo-readme  →  owner/repo:main
```
Then the maintainer reviews/requests changes/merges. After merge: sync with `upstream`, delete the branch.

**Good contribution etiquette:** read `README.md` and `CONTRIBUTING.md`; follow the project's style and test rules; open an **Issue** first for big changes; start with issues labelled *good first issue*; keep PRs small and focused.

### 11.4 Conflicts when working in a team
- Cause: two people edit the same lines. The **second** person to push is rejected → `git pull` → resolve markers (Section 7) → `git add` → `git commit` → `git push`.
- Reduce conflicts: pull often, short-lived branches, small PRs, agree on who owns which files.
- Pull refused because of uncommitted local changes ("Your local changes would be overwritten")? `git stash` → `git pull` → `git stash pop`.

### 11.5 Handy collaboration commands
```bash
git log --oneline --graph --all          # see everyone's branches
git log --author="name"                  # commits by one person
git blame src/Main.java                  # who last changed each line
git show <hash>                          # one commit's details
git fetch origin pull/42/head:pr-42      # fetch someone's PR #42 into a local branch (GitHub)
gh pr checkout 42                        # same, via GitHub CLI
```
GitHub collaboration features: **Issues** (bugs/tasks), **Pull Requests** (review), **Projects** (boards), **Actions** (CI/CD), **Releases** (built from tags), **Discussions**, **CODEOWNERS** (auto-assign reviewers).

---

## 12. Git + Maven Connection (ties to my earlier notes)

| Commit ✅ | Do NOT commit ❌ |
|---|---|
| `pom.xml` | `target/` (generated build output) |
| `src/` | `.idea/`, `*.iml` (IDE files) |
| `mvnw`, `mvnw.cmd`, `.mvn/wrapper/` (Maven Wrapper) | Secrets/passwords, `.env` |
| `.gitignore`, `.gitattributes`, `README.md` | `~/.m2` repository (not in the project anyway) |

- **CI/CD pipeline:** `git push` → server clones the repo → runs `./mvnw clean verify` (compile + JUnit tests via Surefire + package). That's why the wrapper must be committed and tests must pass.
- Release flow: finish `1.0.0` → tag `v1.0.0` → build the release jar from that exact tag → reproducible.

---

## 13. Command Cheat Sheet

| Area | Commands |
|---|---|
| Setup | `git config --global user.name/user.email`, `git config --list` |
| Start | `git init`, `git clone <url>` |
| Snapshot | `git status`, `git add <f>/.`, `git commit -m ""`, `git commit -am ""` |
| Inspect | `git log --oneline --graph`, `git diff`, `git diff --staged`, `git show` |
| Branch | `git branch`, `git switch -c x`, `git switch x`, `git merge x`, `git branch -d x` |
| Remote | `git remote -v/add/set-url`, `git push -u origin main`, `git fetch`, `git pull` |
| Undo | `git restore`, `git restore --staged`, `git reset`, `git revert`, `git stash`, `git reflog` |
| Tags | `git tag`, `git tag -a v1.0 -m ""`, `git show v1.0`, `git push origin --tags` |
| Files | `git rm --cached <f>`, `git rm <f>`, `git mv a b` |

Terminal basics used in the course: `mkdir` (create folder), `cd` (change folder), `dir`/`ls` (list; `ls -a` shows hidden files), `echo "text"` (print / write text), `cat file` (show file contents).

---

## 14. Interview Q&A

### 🟢 Basic

**Q1. What is Git?**
A free, open-source, **distributed version control system** that tracks changes to files, lets me return to earlier versions, and enables collaboration. Created by Linus Torvalds in 2005.

**Q2. Git vs GitHub?**
Git is the local tool; GitHub is a cloud platform that hosts Git repositories and adds pull requests, issues, code review and CI/CD (Actions). GitLab and Bitbucket are alternatives.

**Q3. What is version control and why use it?**
Recording changes over time so I can revisit/restore any version, see who changed what and why, work in parallel on branches, and collaborate safely.

**Q4. Explain local, centralized and distributed VCS.**
Local: history only on my machine. Centralized: one central server (single point of failure). Distributed: every clone has the full history (Git), so it works offline and has many backups.

**Q5. What are the three areas of Git?**
Working directory (my files), staging area/index (draft of the next commit), local repository (`.git`, committed history).

**Q6. What does `git init` do?**
Creates the hidden `.git` folder, turning the directory into a repository.

**Q7. `git add` vs `git commit`?**
`add` copies changes into the staging area. `commit` records the staged snapshot permanently in history with a message and hash.

**Q8. What is a commit hash?**
A 40-character SHA-1 ID of a commit, computed from its content, parent, author, date and message. It guarantees integrity; the short form (7 chars) is enough day-to-day.

**Q9. What is `.gitignore`?**
A file listing patterns of files Git should not track (`target/`, `.idea/`, secrets). It affects only untracked files.

**Q10. What is `origin`?**
The default name (alias) of the remote repository URL. `git clone` sets it automatically; `git remote add origin <url>` creates it manually.

**Q11. `git clone` vs `git init`?**
`init` starts a new empty repo; `clone` copies an existing remote repo with its entire history and sets `origin`.

**Q12. What do `user.name` and `user.email` do?**
They identify the author on my commits. They are not credentials for GitHub.

**Q13. What is a branch? Default branch name?**
A lightweight pointer to a commit that lets me work in isolation. Default is `main` on GitHub (historically `master`).

### 🟡 Intermediate

**Q14. `git diff` vs `git diff --staged`?**
`git diff` = working directory vs staging area (unstaged changes). `git diff --staged` = staging area vs last commit (what will be committed).

**Q15. `git fetch` vs `git pull`?**
`fetch` only downloads remote changes into remote-tracking branches (safe). `pull` = `fetch` + `merge` (or rebase), updating my current branch.

**Q16. What does `git push -u origin main` do?**
Pushes local `main` to `origin` and sets upstream tracking so later `git push`/`git pull` need no arguments.

**Q17. HTTPS vs SSH?**
HTTPS uses a token/credential manager; SSH uses a key pair set up once, with no password prompts afterwards. Only the **public** key goes to GitHub.

**Q18. Fork vs clone vs branch?**
Fork = my copy of a repo on GitHub; clone = a copy on my machine; branch = an independent line of work inside a repo.

**Q19. How do you contribute to someone else's open-source repo?**
Fork → clone my fork → add `upstream` → create a branch → commit → push to my fork → open a Pull Request to the original → address review feedback → after merge, sync with upstream.

**Q20. `origin` vs `upstream`?**
Convention: `origin` = my fork (or my main remote); `upstream` = the original project I forked from.

**Q21. Merge vs rebase?**
Merge preserves history and creates a merge commit (safe for shared branches). Rebase replays commits for a linear history but rewrites hashes, so never rebase pushed/shared commits.

**Q22. Fast-forward vs 3-way merge?**
Fast-forward: target branch has no new commits, so the pointer just advances. 3-way: both diverged, so Git creates a merge commit with two parents.

**Q23. `git reset` vs `git revert`?**
`reset` moves the branch pointer back (rewrites history; local use). `revert` adds a new commit that undoes an old one (safe for pushed commits).

**Q24. `git rm` vs `git rm --cached`?**
`rm` deletes from tracking and disk. `--cached` untracks but keeps the file on disk.

**Q25. Lightweight vs annotated tags? Are tags pushed automatically?**
Lightweight = pointer only. Annotated = full object with tagger/date/message (use for releases). Tags are **not** pushed automatically: `git push origin v1.0` or `--tags`.

**Q26. How do you resolve a merge conflict?**
Open the conflicted file, edit it to the correct final content and remove the markers, `git add` the file, then commit (or `git merge --continue`). Abort with `git merge --abort`.

**Q27. What is `HEAD`? What is a detached HEAD?**
`HEAD` is the pointer to my current position (normally a branch). Detached HEAD = pointing directly at a commit/tag; new commits belong to no branch until I create one.

**Q28. What does `git stash` do?**
Temporarily shelves uncommitted changes and restores a clean working tree; `git stash pop` brings them back.

### 🔴 Tricky / Output-based

**Q29. What does `git status` show after this, and what does the commit contain?**
```bash
echo "a" > f.txt
git add f.txt
echo "b" >> f.txt
git status
git commit -m "x"
```
`f.txt` appears **twice**: under *Changes to be committed* (new file, containing `a`) **and** under *Changes not staged for commit* (modified, now `a` + `b`). The commit records only the **staged snapshot (`a`)**. The line `b` is still unstaged; run `git add f.txt` again to include it.

**Q30. I edited tracked `A.java` and created a new `B.java`, then ran `git commit -a -m "update"`. What is committed?**
Only `A.java`. `-a` stages tracked files only; `B.java` remains untracked.

**Q31. I added `target/` to `.gitignore`, but `git status` still shows files from `target/`. Why, and the fix?**
Those files were **already tracked**; `.gitignore` only affects untracked files. Fix: `git rm -r --cached target/`, commit, and keep `target/` in `.gitignore`.

**Q32. I created a GitHub repo *with* a README and ran `git push -u origin main` from my existing local repo. What happens?**
The push is **rejected** (`fetch first`): the remote already has a commit (the README) that my local history doesn't. `git pull origin main` then fails with *"refusing to merge unrelated histories"* because the two histories have different root commits. Fix: `git pull origin main --allow-unrelated-histories`, resolve conflicts, then push. Better: create the GitHub repo **empty**.

**Q33. Two developers push to `main`; the second one's push is rejected. Why and what do they do?**
The remote has commits the second developer lacks (non-fast-forward). They run `git pull` (or `git pull --rebase`), resolve any conflicts, and push again. Not `--force`, which would erase the first developer's work.

**Q34. I committed a database password and pushed, then deleted it in the next commit. Is it safe?**
**No.** It remains in the history (old commit), and anyone who cloned has it. **Rotate/change the password immediately**; remove it from history only with tools like `git filter-repo`/BFG (and force-push), and use env vars/ignored config files in future.

**Q35. I changed `user.email` after making 5 commits. Do the old commits change?**
No. Author info is part of each commit (and its hash). Only **new** commits use the new email.

**Q36. I ran `git reset --hard HEAD~1` by mistake. Is the commit gone forever?**
Not immediately. It's no longer on the branch, but `git reflog` shows it and `git reset --hard <hash>` restores it (for a limited time, until Git garbage-collects it). **Uncommitted** changes discarded by `--hard` are not recoverable.

**Q37. Why does `git log` show only 7 characters of the hash, and can two commits clash?**
Git abbreviates for readability. In big repos Git automatically lengthens the abbreviation when a prefix is ambiguous; typing an ambiguous prefix gives *"short SHA1 is ambiguous"*. The full 40 chars are always unique.

**Q38. `git pull` fails with "Your local changes would be overwritten by merge". What now?**
The incoming changes touch files I've modified but not committed. Either commit them, or `git stash` → `git pull` → `git stash pop`.

**Q39. What does the warning `LF will be replaced by CRLF` mean? Should I worry?**
It's a line-ending conversion note on Windows (`core.autocrlf`). Git stores LF in the repo and converts to CRLF in the working tree. Harmless; teams use `.gitattributes` for consistency.

**Q40. After `git switch --detach v1.0` I make a commit and then switch to `main`. Where did my commit go?**
It exists but belongs to no branch (only reachable via reflog) and may be garbage-collected. Before leaving, create a branch: `git switch -c my-fix`.

---

## 15. ⚡ Quick Revision

- **Version control** = record changes and go back to any version. Types: **local → centralized (single point of failure) → distributed (Git: every clone has full history)**.
- **Git** (tool, local, 2005, Linus Torvalds) ≠ **GitHub/GitLab/Bitbucket** (hosting platforms).
- **Identity:** `git config --global user.name/user.email`. Levels: local > global > system. Not a login.
- **Three areas:** working directory → **staging area** (draft of next commit) → local repo (`.git`). **Three states:** modified, staged, committed.
- **Core flow:** `git init` → `git status` → `git add` → `git commit -m "msg"` → `git log`.
- **Commit hash** = SHA-1 (40 chars; 7 shown). Changing history changes hashes (integrity). `HEAD` = where I am now.
- **`git commit -a`** = tracked files only; untracked files are not included.
- **`git diff`** = working vs staging; **`git diff --staged`** = staging vs last commit. (`git stage` = alias of `git add`.)
- **`git rm --cached`** = untrack but keep the file; **`.gitignore`** works only on untracked files; commit `.gitignore`; never commit secrets or `target/`, `.idea/`.
- **GitHub repo:** public (anyone can read) vs private; README, `.gitignore` template, **license** (no license = all rights reserved). Create **empty** when pushing an existing local repo.
- **Quick setup:** `git init` → `git add` → `git commit` → `git branch -M main` → `git remote add origin <url>` → `git push -u origin main`.
- **`origin`** = default alias for the remote URL; `origin/main` = remote-tracking branch; `-u` sets upstream. `upstream` = original repo of a fork.
- **HTTPS** (token/credential manager) vs **SSH** (key pair once per machine: `ssh-keygen -t ed25519`, paste the **`.pub`** key into GitHub, test `ssh -T git@github.com`; never share the private key).
- **clone** = copy remote repo + history + set `origin`. **fork** = my GitHub copy of someone's repo.
- **Branch** = pointer to a commit; `git switch -c`, `git merge`; fast-forward vs 3-way; **conflict** = same lines changed → edit markers → `add` → `commit`. Rebase rewrites history: never on shared commits.
- **fetch** = download only; **pull** = fetch + merge; **push rejected** = pull first; never force-push shared branches.
- **Undo:** `restore` (discard/unstage), `commit --amend`, `reset` (rewrites, local), `revert` (new commit, safe for pushed), `stash`, `reflog` (recover).
- **Tags:** lightweight vs **annotated** (`git tag -a v1.0 -m ""`), `git show v1.0`, **not pushed by default** (`git push origin --tags`); releases use semantic versions.
- **Team workflow:** collaborator = clone → feature branch → push → **Pull Request** → review + CI → merge → delete branch → `git pull`. Outsider = **fork → clone → add upstream → branch → push to fork → PR to original**.
- **Maven + Git:** commit `pom.xml`, `src/`, Maven Wrapper, `.gitignore`; don't commit `target/` or IDE files; CI runs `./mvnw clean verify`; tag releases `v1.0.0`.