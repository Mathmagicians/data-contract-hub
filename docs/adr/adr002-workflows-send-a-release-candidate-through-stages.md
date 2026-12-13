# ADR002: Workflows send a release candidate through stages

| | |
|---|---|
| Status | Draft |
| Date | 2026-12-13 |
| Approved by | Pending |

## Impact at a glance

<!-- nugget: impact -->
| | Usability | Simplicity | Reliability | Security | Evolvability | In total |
|---|---|---|---|---|---|---|
| Before | 2 | 3 | 2 | 2 | 3 | 12 |
| After | 4 | 3 | 5 | 4 | 4 | 20 |
| **Score** | **+2** | **=** | **+3** | **+2** | **+1** | **+8** |
<!-- /nugget -->

<sub>A quality of the architecture is scored 1 to 5, before the decision and after it, and 5 is the good end in every column. The score is what the decision changes: + is better, - is worse, = is the same.</sub>

## Context

The hub is built by a pipeline, and what the pipeline makes, a jar, an image, a site, reaches people: who
downloads the command line, who installs the parts, who opens the environment the hub runs itself. A pipeline
that tests one build and publishes another, that runs a stage only when a hand starts it, or that lets a red
stage pass, publishes what nobody saw run. How does a change travel from a commit to a release and to an
environment, and what is it that travels?

## Decision

<!-- nugget: the-decision -->
A workflow builds a release candidate once, on a pull request, and sends that candidate through its stages,
test, deliver, deploy, release: every stage takes the candidate of the stage before it and builds nothing,
because what is released is then what was tested, to the byte.
<!-- /nugget -->

- A release started by hand, once the tool is worth it: left, a stage a pull request never ran is a stage
  nobody saw green.
- A build per stage, or per environment: left, each build is another artifact, and the tests saw one of them.
- A workflow per stage, each on the same push, one waiting for the other: left, they race.
- A branch per environment: left, the same change is then merged more than once, and the branches drift.

## The workflow

![The workflow, from a commit to a release and to an environment](../generated/diagrams/gitops-workflow.svg)

### The pipeline runs on a pull request

- One workflow, on a pull request to `main` and on the merge to `main`. Every job that builds, tests, delivers,
  or deploys runs on the pull request. No stage waits for a hand.
- The jobs are the stages, each needing the one before it: `ci`, the stages that test, `cd`, `tag`.
- A red stage is red: no job continues on an error, nothing follows a red stage, and every job a pull request
  runs is a required check of `main`.
- A pull request and the merge differ in one thing: off a pull request the candidate is built under the version
  it is released as, and `tag` runs.

### The release candidate

- `ci` runs the tests of the unit level, then builds once: a jar, the image of a part. That build is the release
  candidate, named by its commit, `sha-<commit>`, with its checksum written beside it.
- `ci` delivers the candidate, a file with the run, an image to the registry, and holds no token that writes
  anything else.
- A stage that tests plays on the candidate as it was delivered: an image by its digest, a jar by its checksum.
- `cd` takes the candidate, checks it against its checksum, and builds nothing. A step of `cd` that compiles,
  packs, or builds an image is a defect.
- The token that writes is in the job that publishes, and in no other.

### Tags and releases

- A git tag `v<major>.<minor>.<patch>` is a release, and nothing else is. The merge to `main` tags the next
  patch by itself; a minor or a major version is named when the workflow is started on `main`, see A version
  change.
- The tag is put on the commit after its candidate passed every stage, never before.
- The release is the candidate under the version: the same bytes, published where they are taken from, with
  their checksum. A tag in a registry, `latest` and the version, is a second name of the candidate's digest.
- A part says the version and the commit it was built from, [ADR001](adr001-service-blueprint.md): what runs
  is traced to its tag and its commit by asking it.
- A release is never changed. What is wrong in it is fixed by the next one.

### How the workflow knows the version

Gradle is the one place that works out a version, and it reads it from the git tags. The workflow asks Gradle,
through make, and works out nothing itself.

| The commit | `git describe --tags --match 'v*'` | `make version` | `make next-version` |
|---|---|---|---|
| carries the tag `v0.3.1` | `v0.3.1-0-g<commit>` | `0.3.1` | `0.3.1` |
| three commits after `v0.3.1` | `v0.3.1-3-g<commit>` | `0.3.2-SNAPSHOT` | `0.3.2` |
| before the first tag | no tag | `0.0.1-SNAPSHOT` | `0.0.1` |

```bash
make version         # what a build of this commit says it is: ./gradlew -q version
make next-version    # the version to release: the SNAPSHOT without its suffix, ./gradlew -q nextVersion
```

A run goes through these steps, in this order:

1. The checkout takes the whole history, `fetch-depth: 0`: without the tags Gradle sees no version.
2. On a pull request nothing more happens: the candidate is built as `0.3.2-SNAPSHOT`.
3. Off a pull request, `ci` takes the version to release, the one that was named when the workflow was started,
   or else `make next-version`:

   ```bash
   version=${INPUT_VERSION:-$(make -s next-version)}
   ```

4. `ci` puts the tag on the commit, on the runner only, and pushes nothing:

   ```bash
   make git-tag-local RELEASE=0.3.2
   ```

   The commit now carries `v0.3.2`, so `make version` answers `0.3.2`, and the build that follows writes
   `0.3.2` and the commit into the candidate. The version is never handed to the build as a setting.
5. The candidate says its version itself, `docsie 0.3.2 <commit>`, and the stages hold that against the run.
6. `tag`, the last job, puts the same tag on `origin`, `make git-tag RELEASE=0.3.2`, and the candidate on the
   release. A run that fails before it leaves no tag behind.

### A version change

The next version, a patch, takes no command. The merge of a pull request is the release: after `v0.3.1` the
merge releases `v0.3.2`.

```bash
gh pr merge <number> --squash     # the pipeline runs on main, and its job tag puts v0.3.2 on the commit
gh run watch                      # ci, the stages that test, cd, tag
gh release view v0.3.2            # the release, with the candidate under its version
```

A bigger release, a minor or a major version, is named by who releases it. The pipeline is held while the pull
request merges, so the merge does not release the next patch, and is then started on `main` with the version:

```bash
gh workflow disable cicd.yaml                               # the merge starts no run
gh pr merge <number> --squash
gh workflow enable cicd.yaml
gh workflow run cicd.yaml --ref main -f version=0.4.0       # the same pipeline, under the version that is named
gh run watch
gh release view v0.4.0
```

- Both ways run the same jobs on the same commit: the candidate is built under the version, passes every
  stage, and is tagged last. The second names the version, and changes nothing else.
- After `v0.4.0` the next merge releases `v0.4.1` by itself.
- A version is a tag: no file of the repository holds it, and no commit changes it.
- A run that is started again on a commit that carries a release tag releases that same version again, the
  same bytes.

### Environments

- An environment runs a candidate or a release, and is deployed by the pipeline, never by a hand at a terminal.
- The hub runs one environment of its own, DEV. A pull request deploys its candidate there, and the merge the
  release: DEV is where a change is seen running before it is merged, and it promises nothing to who looks.
- After a deploy the pipeline asks the environment what it runs, and holds the answer against the candidate.
- Every other environment is of who installs the hub. It names a release by its version in a repository of its
  own, and a deploy there is a commit: to a new version, or back to the one before.
- The hub's pipeline deploys to no environment but its own.

## Consequences

- A pull request takes as long as every stage takes, the deploy to DEV among them.
- Every merge to `main` is a release, also a small one: the version says the order of the merges, not their
  size.
- The version reaches the build before the tag is on `origin`: off a pull request `ci` builds under the version
  to release.
- A job that needs what `ci` delivered takes it from the run, through a make target that takes it the same way
  on a machine.
- A workflow that comes in with a part is held against this record before it lands.
- Two pull requests share DEV: it runs the candidate that was deployed last.
- Who installs the hub is never surprised by a merge of the hub: nothing reaches them but a version they name.
