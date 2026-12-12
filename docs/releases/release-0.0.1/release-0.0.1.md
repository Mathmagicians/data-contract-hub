# Release 0.0.1

| **Version** | **Date** | **Updated** | **Branch** |
|---|---|---|---|
| 0.0.1 | 2026-12-12 | 2026-12-12 | not started |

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

### Before data-contracts-poc merges its release

Nothing here reads the working tree of `data-contracts-poc` for more than facts, and nothing is written there.

| Feature | Where | Task |
|---|---|---|
| The repository on GitHub is kept as code | `data-contract-hub` | written 2026-12-12: the licence, `.gitignore`, `.gitattributes`, `.editorconfig` |
| | | written 2026-12-12: `.github/repository.json`, `.github/branch-protection.json`, and the targets `gh-init`, `gh-settings`, `gh-main-protection` |
| | | written 2026-12-12: the site, `site/index.html` and the deck `slides/meet-docsie.md`, built by archie, `archie.yaml`; the targets `pages-index`, `pages-build`, `pages-publish`, `slides-lock`, `slides-up`, the workflow `pages-publish`, and `gh-pages` with `.github/pages.json`. `pages-build` has run on the machine, and `build/site` holds the page and the deck |
| | | the repository created, the first commit pushed, `main` protected, the site published and served |
| The hub stands alone | `data-contract-hub` | the maps of this release, agreed rule by rule |
| | | written 2026-12-12: the README, what the hub is, where to see more, the command line, the build, the plan; its parts by their names follow as they move in |
| | | the layout of the build: one Gradle build with a project per library and the service, the editor beside it, one `Makefile` with `check`, `up`, `down` |
| | | the pipeline, `cicd.yaml`, its job `ci` running `make check`, and `ci` required on `main` |
| | | the invented example: what replaces each name of the company in `examples/`, written as a table of the map |
| | | the licences of the libraries the SDK is built on, read, question 6 |
| | | the yardstick: the tests of the reader, the SDK, and the artifacts, run in `data-contracts-poc`, their counts kept outside the repository |
| | | the reader, the SDK, the artifacts with the BOM, the catalog, and `examples/` move in, each a build as it is there, under its name, the hub's group, and the root package |
| | | `examples/` with nothing of the company in it: the namespace of Event, the data products of the two clients, the address of the ontology |
| | | the tests of the three builds green at the yardstick's counts |
| The hub has a command line, docsie | `data-contract-hub` | the map: each command with what it prints and how it ends |
| | | done 2026-12-12: `data-contract-cli/`, the help, `hello`, the version, the commands and their flags by name, the three codes a command ends with, each behind its test; `make check`, `make install`, `make run` |
| | | `lint`, `example generate`, `example check`, each behind its test, on the reader and the SDK |
| | | `make examples-gen`, and `lint` and `example check` in `make check` |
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

- O1 Public from the seed, or private until the review of the carve out → public, the seed only
- O2 The brief at the root, `carve-out-data-contract-hub.md`, before the first commit → removed
- O3 The map's questions 12 and 13, example values in a contract → yes to both
- O4 The map's questions 18 to 21, sign-in, the pull request, `docsie register`, a route that validates → yes to each
- O5 The demo open with a cost ceiling, or a magic link per person → magic links
- O6 Nine skills speak of `arch-tool` → adapted to the hub
- O7 What generates the documentation of the site → Nuxt Content, later, with its review
- O8 The host of the demo → `data-contract-hub.mathmagicians.dk`
- O9 No check holds a document against ODCS or ODPS, and Docsie says 100% → the check, in `make check`
- O10 A runner has no `archie` to take → the workflow `pages-publish` stays started by hand
- O11 The reader, the SDK, the artifacts, the catalog, and `examples/` are not moved in → M7
- O12 The service and the editor wait for the release of `data-contracts-poc` → its session says the commit
- O13 `data-contract-cli/` and `DataContract` keep their names beside `docsie` → they keep them
- O14 The deck `slides/meet-docsie.md` is a first draft → themathmagician's to rewrite
- O15 `Get me, get me` points at the README, `See me, see me` sleeps → the download, the demo, when each is there
- O16 How `archie` comes onto the machine and a runner, the newest → a target `archie-install`; its release on a runner
- O17 The hub holds a copy of `archie`'s Slidev toolchain → `archie` brings its own, the copy leaves

What themathmagician runs or does, a line each:

- M5 `git init -b main`, `gh repo create Mathmagicians/data-contract-hub --public --source=. --remote=origin`,
  the first commit, `git push -u origin main`, then `make gh-init`: the repository is on GitHub, with its
  settings, `main` protected, and GitHub Pages on the branch `gh-pages`; after O1 and O2
- M6 `make pages-publish`: the branch `gh-pages` holds the site, and GitHub Pages serves it; after M5
- M7 the carve script, kept outside the repository, at the commit of `data-contracts-poc` to take the parts from:
  the five parts are in the working tree, and the files that still name the old repository are listed
