# Release 0.0.1

| **Version** | **Date** | **Updated** | **Branch** |
|---|---|---|---|
| 0.0.1 | 2026-12-12 | 2026-12-13 | `main`, seeded at `359f3d1` |

The cut: what lets a user see a catalog of data contracts, read and play their rules, and have the contracts
served leaves `data-contracts-poc` and stands alone here, and `data-contracts-poc` takes it as a dependency.

| Feature | Issue | State | Examples agreed | Spec signed | Spec green | Map |
|---|---|---|---|---|---|---|
| The repository on GitHub is kept as code | | Discovery | | | | [map](discovery.md#the-repository-on-github-is-kept-as-code) |
| The hub stands alone | | Discovery | | | | [map](discovery.md#the-hub-stands-alone) |
| The spec of the rules editor and the data contract is the hub's | | Discovery | | | | [map](discovery.md#the-spec-of-the-rules-editor-and-the-data-contract-is-the-hubs) |
| data-contracts-poc takes the hub as a dependency | | Discovery | | | | [map](discovery.md#data-contracts-poc-takes-the-hub-as-a-dependency) |
| The hub has a command line, docsie | | Discovery | | | | [map](discovery.md#the-hub-has-a-command-line-docsie) |
| The contract container stands alone, and who a user is stays outside it | | Discovery | | | | [map](discovery.md#the-contract-container-stands-alone-and-who-a-user-is-stays-outside-it) |
| A deck explains the anatomy of a data contract, and what the hub provides | | Discovery | | | | [map](discovery.md#a-deck-explains-the-anatomy-of-a-data-contract-and-what-the-hub-provides) |

## The names

Agreed 2026-12-12, one pattern for the parts, `data-contract-<part>`:

| In `data-contracts-poc` | Name | What it is |
|---|---|---|
| `rules-specs` | `data-contract-hub` | the service, and its image |
| `rules-editor` | `data-contract-editor` | the web application, and its image |
| built 2026-12-12, its help and `hello` | `docsie` | the command line, built in `data-contract-cli/` |
| `data-contract-reader` | `data-contract-reader` | the library that reads a contract |
| `migration` | `data-contract-sdk` | the library that checks, migrates, and builds samples |
| `data-contract-bom` | `data-contract-bom` | the versions that belong together |
| `catalog/` | `data-contract-catalog` | what loads the contracts into the catalog |
| `mapping-specs/` | `examples/` | Booking 1.0.0 and 2.0.0, Event, their specs and clients |
| `dk.mathmagicians.datacontracts.poc` | `dk.mathmagicians.datacontracts` | the group and the root package |

## The work package

A task is done in the repository its row names. The stages follow the release `data-contracts-poc` is shipping:
the hub takes the service, the editor, and the plan files from its `main`, at the commit of that release. The
reader, the SDK, the artifacts with the BOM, the catalog, and the examples do not change before it, and move
first.

### The order, 2026-12-12

The goal: the company's repository serves its own schemas with the hub as a dependency, and holds none of the
hub's code. `data-contracts-poc` cuts on its side as each of 1 to 3 is reported ready.

1. The cut: the reader, the SDK, the service, and the editor in the hub, each built and tested alone and green,
   `examples/` with nothing of the company in it. A fresh clone runs `make` and `make check`. The code is taken
   from the merge commit of the release of `data-contracts-poc`, and from no commit before it.
2. The hub serves the configuration it is pointed at, and reads the layout of the company's,
   [question 3](discovery.md#the-hub-stands-alone).
3. The libraries and the two images published under a version, each built once, tested as that artifact, and
   published as the same bytes.
4. themathmagician's review for the names of a company.
5. Then: the languages defined in one place, the catalog, the command line, the backlog handed over.

### Before data-contracts-poc merges its release

Nothing here reads the working tree of `data-contracts-poc` for more than facts, and nothing is written there.

| Feature | Where | Task |
|---|---|---|
| The repository on GitHub is kept as code | `data-contract-hub` | written 2026-12-12: the licence, `.gitignore`, `.gitattributes`, `.editorconfig` |
| | | written 2026-12-12: `.github/repository.json`, `.github/branch-protection.json`, and the targets `gh-init`, `gh-settings`, `gh-main-protection` |
| | | written 2026-12-12: the site, `site/index.html` and the deck `slides/meet-docsie.md`, built by archie, `archie.yaml`; the targets `pages-index`, `pages-build`, `pages-publish`, the workflow `pages-publish`, and `pages-init` with `.github/pages.json`. `pages-build` has run on the machine, and `build/site` holds the page and the deck |
| | | done 2026-12-13: the repository created, the first commit pushed, Pages switched on with `make pages-init`, the site published with `make pages-publish` |
| The hub stands alone | `data-contract-hub` | the maps of this release, agreed rule by rule |
| | | written 2026-12-12: the README, what the hub is, where to see more, the command line, the build, the plan; its parts by their names follow as they move in |
| | | the layout of the build: one Gradle build with a project per library and the service, the editor beside it, one `Makefile` with `check`, `up`, `down` |
| | | written 2026-12-13, not yet run: the pipeline, `cicd.yaml`, its job `ci` running `make check`, `make jar`, and `make jar-check`, `ci` required on `main`, and its job `release`, which takes the files `ci` delivered and puts them on the release, building nothing; the targets `jar-check`, `release-files`, `release-files-check`, `next-version`, `git-tag-local`, `git-tag`, `gh-release`, `gh-release-jar` |
| | | the invented example: what replaces each name of the company in `examples/`, written as a table of the map |
| | | the licences of the libraries the SDK is built on, read, question 6 |
| | | the yardstick: the tests of the reader, the SDK, and the artifacts, run in `data-contracts-poc`, their counts kept outside the repository |
| | | the reader, the SDK, the artifacts with the BOM, the catalog, and `examples/` move in, each a build as it is there, under its name, the hub's group, and the root package |
| | | `examples/` with nothing of the company in it: the namespace of Event, the data products of the two clients, the address of the ontology |
| | | the tests of the three builds green at the yardstick's counts |
| The hub has a command line, docsie | `data-contract-hub` | the map: each command with what it prints and how it ends |
| | | done 2026-12-12: `data-contract-cli/`, the help, `hello`, the version, the commands and their flags by name, the three codes a command ends with, each behind its test; `make check`, `make install`, `make run` |
| | | done 2026-12-13, `make check` and `make jar` run by themathmagician: `docsie wrapper`, the commit in `--version`, and `make jar`, the one jar |
| | | `docsiew.bat`, as the one of `archie`, when that is there |
| | | `lint`, `example generate`, `example check`, each behind its test, on the reader and the SDK |
| | | `make examples-gen`, and `lint` and `example check` in `make check` |
| | | every ODCS and ODPS document of `examples/` held against the schema its standard publishes, in `make check`: what Docsie says of the standards is proven; agreed 2026-12-12 |
| A deck explains the anatomy of a data contract, and what the hub provides | `data-contract-hub` | the vocabulary of the hub, a table of the README |
| | | the deck, on Booking of `examples/` |

### At the merge

| Feature | Where | Task |
|---|---|---|
| The hub stands alone | `data-contract-hub` | the yardstick: the tests of each part that moves, run in `data-contracts-poc` at the commit, their counts kept outside the repository |
| | | the service, then the editor, move in, each under its name, the hub's group, and the root package, with its tests green at the yardstick's counts |
| | | what changed in the parts that moved first, between the commit they were taken at and the merge, is taken too |
| | | the languages defined in one place, JSONata and CEL, and the skeleton of a language of one's own with its trimmed example, YAEL |
| | | what each part needs from the rest of `data-contracts-poc`, found by building and testing the part alone, comes with it |
| | | a compose of the hub's own for the service and the editor, without the confluent universe |
| | | the editor's features, green in the hub; each scenario left behind is named, with what it needed |
| | | the fix of the pipelines that come with the parts, decided 2026-12-13: each workflow that moves is read against the three rules of [the map](discovery.md#the-hub-stands-alone), the artifact, CI and CD, every test, and its defects are listed before it lands |
| | | CI of each part: the unit tests, then the artifact built once and delivered, the image as a candidate named by its commit, the jar and the archive as the artifacts of the run |
| | | CD of each part: takes the artifact CI delivered, plays the features on it, and publishes the same bytes; it builds nothing, and starts on a green CI only |
| | | ADR001, the blueprint of a service, decided 2026-12-13; the service gets `/livez`, `/readyz`, and `/info`, the editor all of its routes, each behind its test |
| | | the five tasks below are what the parts do not keep where they come from |
| | | on hold 2026-12-13, it may come with the merge commit: the service, its unit tests run in the job that builds its image, before the image is published |
| | | on hold 2026-12-13, it may come with the merge commit: the editor, its image is built once and pushed as a candidate named by its commit, and its features play on that image from the registry |
| | | on hold 2026-12-13, it may come with the merge commit: the editor, its lint, its unit tests, and its features run in a job that fails its run and is required on `main` |
| | | the catalog: its scenarios run in a job that starts what the catalog needs |
| | | `examples/`: `make check` on the configuration runs in the pipeline |
| The spec of the rules editor and the data contract is the hub's | `data-contract-hub` | the maps, the scenarios' plan, and the decisions that the table of the map names, written into this folder, with nothing of the company in them |

### After the cut

| Feature | Where | Task |
|---|---|---|
| The hub stands alone | `data-contract-hub` | the libraries and the images published under a version |
| | | the review of the carve out, once, before the repository is public: themathmagician's |
| data-contracts-poc takes the hub as a dependency | `data-contracts-poc` | the builds that stay take the hub's libraries under their new names |
| | | the configuration is the seed's, in the layout the hub's reader reads, question 3 |
| | | the targets that start the service, the editor, and the catalog take the hub's images, on the company's universe |
| | | the features the hub left behind play there, on the universe |
| | | the folders and the maps that moved are removed, and the README, the workflows, and the plan follow |
| The hub has a command line, docsie | `data-contract-hub` | `show`, `validate`, `migrate`, and the pipeline builds the command line into a download |

## Open

What waits for a decision, `O`, and what themathmagician runs or does, `M`. A number is given once: a closed entry
leaves the list, and the next entry takes the next number.

What waits for a decision, a line each, with what is recommended after the arrow:

- O2 The brief at the root, `carve-out-data-contract-hub.md`, is public with the seed: it describes the folders
  of `data-contracts-poc`, and its links lead nowhere here → removed in the next pull request
- O3 The map's questions 12 and 13, example values in a contract → yes to both
- O4 The map's questions 18 to 21, sign-in, the pull request, `docsie register`, a route that validates → yes to each
- O10 A runner has no `archie` to take → the workflow `pages-publish` stays started by hand
- O12 Every part waits for the merge commit of the release of `data-contracts-poc` → its session says the
  commit, then M7
- O13 `data-contract-cli/` and `DataContract` keep their names beside `docsie` → they keep them
- O14 The deck `slides/meet-docsie.md` is a first draft → themathmagician's to rewrite
- O15 `Get Docsie` points at the README's "How to get docsie", which holds from the first release; `See Docsie`
  sleeps → until the demo is there
- O16 How `archie` comes onto the machine and a runner, the newest → a target `archie-install`; its release on a runner
- O17 The hub holds a copy of `archie`'s Slidev toolchain, and since 2026-12-13 no target writes
  `slides/package-lock.json` again → `archie` brings its own, the copy leaves
- O20 The backlog of 17 lines handed over by `data-contracts-poc`, in the plan of 0.0.2: which lines enter 0.0.1
  → none but the command line, which is here already; the rest is ordered after the parts are in
- O21 The map's question 3, the layout of the configuration → the hub's; the seed moves its `clients/` up one
  folder, and no code of the hub changes
- O22 `make carve` takes five parts, and the order names the service and the editor first, the catalog later →
  the script takes the reader, the SDK, the service, the editor, and `examples/`, at the merge commit
- O23 Three pipeline tasks of the service and the editor are written in `data-contracts-poc`, not committed there
  → they land there, come with the merge commit, and the three rows on hold leave this plan
- O25 The demo has its rule in the map and no task in the work package; a proof on Cloudflare, kept small: one
  image of the hub as it is, behind a Worker, to see that it starts, answers, and sleeps → after the carve, on
  the hub's own image; nothing of a part changes for it
- O28 The deploy to AKS by Argo CD is release 0.0.3, its plan and its map written 2026-12-13, with six
  questions → a Helm chart under `deploy/`, the images and the chart public in the registry of GitHub; the
  other four are themathmagician's
- O32 Every merge to `main` is a release, as `archie` has it: the pull request of M9 releases `docsie` 0.0.1,
  her help, `hello`, and `wrapper`, while the plan calls the cut release 0.0.1 → release early, so `Get Docsie`
  works; the version of the tool and the name of a plan go their own ways
- O29 How a part is held against ADR001: a target `blueprint-check URL=<part>` that asks the running artifact
  its routes, or a linter of the OpenAPI document with rules of ours → the target first, it needs nothing new;
  the linter is an external, reviewed when it is wanted

What themathmagician runs or does, a line each:

- M13 `git rm --cached carve-out-data-contract-hub.md`, before the commit of M9: the brief at the root leaves
  the tree with the pull request, O2, stays on the machine, ignored, and stays in the history of the seed
- M19 `make gh-main-protection`, after the pull request of M9 has run `ci` once: `main` requires the check `ci`
- M9 a commit on the branch `data-contract-sdk` and its pull request, with what changed since the seed; `main`
  takes a pull request only
- M7 `make carve COMMIT=<commit>`, at the merge commit of `data-contracts-poc`, when its session has named it:
  the parts are in the working tree, and the files that still name the old repository are listed
