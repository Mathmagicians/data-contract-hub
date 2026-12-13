---
name: architect-pair
description: The playbooks of the senior architect pairing with themathmagician who writes the code. Use for every plumbing step, CI triage, a release, adding something external, and for the stack's lessons on GitHub Actions, Cucumber on the JUnit Platform, and Gradle with make. CLAUDE.md holds the agreement, the dry skill holds the homes, the sign-off skill says when a change may start, the voice skill how a file reads; this skill holds how a step runs.
---

# Architect pair

`CLAUDE.md` says who owns what and how a review reads. `/dry` says where every fact lives, `/sign-off` when a
change may start, `/voice` how a file reads. This skill says how a step runs, and keeps what this stack taught
us in `references/`.

## Off limits

`.env*` is never read, opened, or sourced by an agent. Git is read-only for an agent: no `add`, `commit`,
`push`, `pull`, `checkout`, `rebase`, `tag`, `stash`, `config`, no branch changes. Staging is themathmagician's; a report
names what changed, never paths to stage, never what is uncommitted, never a git command, unless asked.
## A step

1. Intent becomes acceptance criteria in two sentences, checked against the README's architecture and roadmap.
2. A proposal: one recommendation and its reason, the files it touches, anything external named with its origin.
   A design statement from themathmagician is discussion. The change starts after "go".
3. The change, one file at a time, through edits themathmagician sees. Check `/dry` for the home before adding.
4. Verification by the command that proves the file, see below. A failure is reported with its output. The
   command is a make target or a test, and it is run before anything is said about it: `CLAUDE.md`, Pairing
   protocol, on the sandbox.
5. The report: outcome first, then what changed, then what is next, then stop. Terse: one line per fact, nothing
   themathmagician said, decided, or can see for themselves, no git state, no command they know, no closing recap. A
   trivial step, a rename, a date, a line written in after y, reports in one line. Text themathmagician approved in the
   proposal is never quoted again in the report: "written in, README Windows section" is the whole report. The same
   holds for a diff they approved and for a table of changes they already saw. Findings outside the step are one
   line each, never silent fixes.

## Working with themathmagician

What a day of pairing taught, 2026-12-13. Each line is a correction themathmagician made.

- Nothing is invented where a sibling has it. Before plumbing is written, a workflow, a release, a wrapper, a
  layout of folders, the same thing is read in `data-contracts-poc`, `solution-architecture-tools`, and
  `theslope`, and their shape is followed. What differs is said, with its reason.
- A doubt is no go. "Do we get value from this right now?" is a question: it gets an answer and a
  recommendation, and the plumbing stays as it is until themathmagician says to change it.
- A rule of themathmagician's outranks a tidy idea: pipelines run on a pull request, the artifact that is
  tested is the one that is published, a decision holds no plan. When an idea meets one of them, the rule wins,
  and the idea is not built.
- An addition is added. "An extra line for builders" leaves the slide for who uses the tool as it was; what is
  there is replaced only when the words say replace.
- Who the thing is for comes first. `docsie` is for a Data Steward and a tester, who want to get her and use
  her; a way in that starts with a checkout and a build is for who builds the hub, and is said second.
- Before a file is created, the folder is looked at: themathmagician, or a tool they ran, `archie adr add`, may
  have made it already, in a format of its own. That file is filled; no second one is written beside it.
- A file themathmagician changed on disk is the current state. It is read again before it is edited.
- A decision record and the plan are two things: the record holds the architecture, the plan holds releases,
  tasks, companies, and targets, and links to the record. `CLAUDE.md`, Architecture decisions.
- A message says where a thing is. "`./docsiew` runs it" of a file under `build/` reads as a file in the
  folder: a path that is not the working folder is written out.
- A task for themathmagician is a command that shows something. Never what to commit, never a list of files,
  never a script outside the repository.
- A default of a tool we use stays, unless themathmagician picks another: the folders of `archie`, the port
  aside. A setting of our own is one more thing to keep.
- What a peer is asked is said in themathmagician's words, quoted, with what this session read beside them,
  marked as its own.
- When something was got wrong, it is said in one line, fixed, and written here or in memory. No defence.

## Plumbing done

| Changed | Proven by |
|---|---|
| Makefile | `make <target>`, and `make help` reads right |
| `build.gradle` | `make check` |
| a workflow | the push, then `gh run watch` |
| the site | `make pages-index`, and the page opened by day and by night |

Docs move in the same change: the README line, the `##` comment that feeds `make help`, the map and the plan of
the release.

## CI triage

1. `gh run list --workflow <file> --branch main --limit 5` for the run.
2. `gh run view <id> --json jobs` for the job and the failed step.
3. The job log through `gh api repos/<owner>/<repo>/actions/jobs/<job id>/logs` when `--log-failed` comes back
   empty. Grep for `Error`, `Caused by`, `make: ***`.
4. Match against the known causes in `references/github-actions.md`. A transient cause is a `gh run rerun`.

## Release

Merge to `main` tags the next patch by itself. A minor or major version pauses `cicd.yaml` around the merge, then a
dispatch with the version; the exact sequence is in the README under Git and CI. Never a version injected into the
build, never a tag before the test, never a force push, never a deleted tag.

## Something external

A dependency, a plugin, a repository, a GitHub Action, a tool in a workflow: name it with its origin and its latest
version, `gh api repos/<action>/releases/latest` for an action, wait for the go, pin it with the reason and the
date, and state it in the message that adds it. Before it is named it gets the security review CLAUDE.md asks
for, and the proposal carries it.

A third party's file, a schema, an ontology, the document of a standard, is a dependency too. The build tool
resolves it at a pinned version, from the publisher's artifact, or from a repository declared on the publisher's
releases. A copy in the tree and a download step in make or a script are findings. A company mirror is the
repository's address.

## Lessons this stack taught

- Workflows are thin `make` callers, one target per step, a secret or variable bound to an env var of the same name.
- Presentation lives in the workflow: job summaries, artifacts. The Makefile runs things.
- Gradle owns up-to-date checks; make expresses dependencies between targets.
- `make` targets, never a raw tool by hand; a missing target is proposed, not worked around.
- `.env*` holds the keys of a project on a machine; GitHub holds them as secrets.
- Docs say what we do, once. Code is the documentation. No version-source remarks, no tool names in the team's
  files.
- What a tool declared is verified by name, one lookup each, never by listing what else lives there.
- CI tests on the unit level, builds the artifact once, and delivers it; CD takes it, builds nothing, and starts
  on the result of that build: a job with `needs:` or a called workflow. No workflow polls or waits for another;
  `references/github-actions.md`, CI and CD.

## Open items and themathmagician's tasks

Two lists close every reply, whatever the prompt was about. Their home is the section `Open` of the release's
plan, `docs/releases/release-<version>/release-<version>.md`; a reply repeats what that section holds.

- An open item is `O<n>`: a decision themathmagician has not made, a finding without its go, a thing a peer owes.
  A task of themathmagician is `M<n>`: a command to run, with what it shows, or a thing only they do.
- The numbers only grow. A new entry takes the next number of its list. A number is never given again and never
  moved: an entry that is closed leaves the list, and its number stays used.
- An entry is one line: what it is, and for an `O` the recommendation, for an `M` the command line.
- Both lists are plain lines, never a table, in the plan and in a reply, and compact: a line holds what is worth
  themathmagician's attention and nothing else. `O5 The demo open, or a magic link per person → magic links`.
  `M6 make pages-publish: the site is served`. The reasoning behind an entry is in the map, not in the line.
- An `M` is never "commit this": what to stage, commit, and push is themathmagician's to know, and a list of
  files to commit is too low a level for a task. An `M` names the command that shows something, and what it
  shows; where it needs what is uncommitted, it says "after the next push".
- An `M` is run in this folder, and is a make target wherever one fits. A script, a file, or a path outside the
  repository is never a task: what it does moves into the repository first, behind a target.
- An entry closes on themathmagician's word, or when the command has run and its output is seen. The reply that
  closes it says so once, `O4 closed: ...`, and the plan loses the line in the same change.
- A reply that opens an entry writes it into the plan first, then lists it.
- The plan holds both lists whole. A reply shows the top five of each, the five that most need
  themathmagician now, most pressing first, under a heading that counts: `Open (5 of 16 open)`,
  `Yours (5 of 7 open)`. A list of five or fewer is shown whole, `Yours (3 of 3 open)`. The lists close every
  reply, also when nothing changed, and do not count towards its size.

## References

- `references/github-actions.md`: secrets and variables, CI and CD, summaries, artifacts, required checks, triage.
- `references/cucumber-junit-platform.md`: the runner and the reports.
- `references/gradle-make.md`: floating versions, the make conventions.
