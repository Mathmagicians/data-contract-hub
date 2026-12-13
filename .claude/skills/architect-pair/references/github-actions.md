# GitHub Actions

## Shape

- A job is `env` bindings plus `run: make <target>` steps. Setup actions only where a version must be pinned.
- A secret binds to an env var of the same name: `CONFLUENCE_API_TOKEN: ${{ secrets.CONFLUENCE_API_TOKEN }}`.
- Addresses are GitHub variables, `${{ vars.X }}`; tokens are secrets, `${{ secrets.X }}`. A missing secret is an
  empty string, not an error.
- `gradle/actions/setup-gradle` with `add-job-summary: never`, so the summary carries our own tables only.

## The pipeline runs on a pull request

themathmagician's rule, 2026-12-13: pipelines run on a pull request, period. A workflow is never invented: its
shape is read in `data-contracts-poc`, `.github/workflows/cicd.yaml`, and in `theslope`,
`.github/workflows/cicd.yml`, before a line is written, and what differs from them is said with its reason.

- One workflow, `cicd`, on `pull_request` to `main`, on `push` to `main`, and on `workflow_dispatch` with the
  input `version`. Every job that builds, tests, or delivers runs on the pull request. No job waits for a hand,
  and no stage is only started by one.
- The jobs, in the order of `data-contracts-poc`: `ci` builds, tests, and delivers; the jobs that play on what
  `ci` delivered need it; `cd` needs them all and takes what was delivered; `tag` needs `cd`.
- What differs between a pull request and the merge is one condition, `github.event_name != 'pull_request'`: off a
  pull request the build of `ci` is the release's, under the version to release, and `tag` runs. Nothing else
  is conditional.
- The merge to `main` is the release: it tags the next patch by itself. `workflow_dispatch` is for a minor or a
  major version, see Releases; it is not a way to hold a release back.
- A job takes what `ci` delivered through a make target, `make <what>-fetch RUN=${{ github.run_id }}`, which is
  `gh run download`; the same target takes it on a machine.
- The required checks are the jobs a pull request runs, by their names, in `.github/branch-protection.json`.

## CI and CD

The rules are the map's, `docs/releases/release-0.0.1/discovery.md`: the pipeline tests the artifact it publishes,
CI delivers the artifact and CD uses it, every test runs in a job that fails its run. This is how a workflow keeps
them.

- CI tests on the unit level, builds the artifact once, and delivers it: jars and the archive of the command line
  as a workflow artifact, an image as the candidate `sha-<commit>` in the registry.
- CD takes what CI delivered and builds none of it again: the features play on the candidate, by its digest, and
  what passes is published under the version as the same bytes. A step of CD that compiles, packs, or builds an
  image is a finding.
- A stage starts on the result of the stage before it: a job with `needs:`, or a workflow of its own with
  `on: workflow_call`, called from a job with `needs:` and handed the candidate's tag as an input. Never two
  workflows on the same push where one polls or sleeps until the other has published.
- A called workflow reports its check as `<calling job> / <job>`; the branch protection names it so.
- A called workflow takes the run's artifacts with the run's id, and its permissions are at most the calling
  job's.
- A red job is red: no `continue-on-error`, and every job that proves a deliverable is a required check.
- A workflow that moves in with a part is read against this section before it lands, and its defects are listed.

## Tokens and inputs

- The token that writes is in the job that publishes, and in no other: `permissions` is `contents: read` for the
  workflow, and the job of CD names what it adds, each with a comment. The job that runs the build and the tests
  holds no token that writes: a test, a plugin, or a dependency that runs there can publish nothing.
- An input, an output of a step, and anything a person typed reach a `run:` through `env`, as `"$NAME"`, never as
  `${{ ... }}` inside the script: the script is then the same text on every run.
- A version that comes in is held against its form before it is used.
- A job that takes what `ci` delivered needs `actions: read`, and checks the file against the SHA-256 `ci` wrote
  beside it.
- A job has a `timeout-minutes`.
- After a publish, the published thing is asked what it is, and the answer is held against the version of the
  run: `theslope` does it with a smoke test on the deployed address.
- What a pull request will meet in the pipeline runs on the machine first, in the pipeline's order, and stops at
  the first red: here that is `make check`, `make jar`, `make jar-check`.

## Summaries and artifacts

- The step after the make target writes the summary: a table with `printf`, a text file in a fenced block.
- A plan or a report into the summary: `make <target> | tee plan.txt && result=0 || result=$?`, append the file, then
  `exit $result`, with `shell: bash` for pipefail.
- Artifacts: `actions/upload-artifact`, `if: ${{ !cancelled() && steps.<id>.outcome != 'skipped' }}`, so a red
  suite still ships its report.
- A `run:` starting with `{` needs a block scalar `run: |`, YAML reads a brace as a mapping.

## Required checks

- A required check must be reported on every pull request. A workflow filtered by `paths` leaves the check pending
  forever: the job always runs, and skips its own steps.
- The live protection can drift from `.github/branch-protection.json`; `make gh-main-protection` applies the file.
- A check named for a job that no longer exists blocks every merge.

## Triage

- `gh run list --workflow <file> --branch main --limit 5`, `gh run view <id> --json jobs`.
- `gh run view --log-failed` can come back empty; `gh api repos/<owner>/<repo>/actions/jobs/<job id>/logs` does not.
- Known causes: a secret read as a variable or the reverse; a stale check name in the branch protection.
- Action versions: `gh api repos/<owner>/<action>/releases/latest --jq .tag_name`, compared with what is in use.

## Releases

- The merge tags the next patch. Minor or major: `gh workflow disable cicd.yaml`, merge, `gh workflow enable
  cicd.yaml`, `gh workflow run cicd.yaml --ref main -f version=<version>`.
- Badges: `actions/workflows/<file>/badge.svg?branch=main` for pull-request workflows, without the branch for a
  scheduled one.

## Git over HTTPS

- A push over about a megabyte can fail with `HTTP 400`, `curl 22`. `git config http.postBuffer 157286400` raises
  the request buffer for the repository; `git config http.version HTTP/1.1` is the fallback.
