# Discovery, release 0.0.1

The maps of the features in [the catalog](release-0.0.1.md). What lets a user see a catalog of data contracts,
read and play their rules, and have the contracts served leaves `data-contracts-poc` and becomes
`data-contract-hub`, this repository, public, open source. `data-contracts-poc` keeps its configuration and takes
the hub as a dependency.

A path that starts with `rules-specs/`, `rules-editor/`, `migration/`, `mapping-specs/`, `data-contracts/`,
`docs/`, or `compose.` is a file of `data-contracts-poc`, named with its line where a fact is read from one. The
parts are called by [their names](release-0.0.1.md#the-names) in the hub.

Decided 2026-12-12, by themathmagician:

- the repository is `data-contract-hub`, and it has a command line
- it starts on a git history of its own
- Booking 1.0.0 and 2.0.0 stay with it, as its test examples
- `data-contracts-poc` gets the real schemas, the ones of its seed under `data-contracts/`

## The repository on GitHub is kept as code

**Goal:** the repository on GitHub is created once, and every setting of it is a line of a file here.

**Story:** I read how a pull request merges and how `main` is protected in a file, and change it with a diff, so
that nothing is set by hand in the browser.

### Rule: The repository is created once, by hand, and no target does it

Decided 2026-12-12: creating the repository is one command, typed once, kept as a comment at `gh-init` in the
`Makefile`. `make gh-init` applies what the files say, and is run again at will.

- `git init -b main`, then `gh repo create Mathmagicians/data-contract-hub --public --source=. --remote=origin`:
  the repository is on GitHub, public, and `origin` is its remote
- `make gh-init`, after the first push: the settings of `.github/repository.json`, the protection of `main`, and
  GitHub Pages on the branch `gh-pages`, which is started empty where `origin` has none
- `make gh-init` a second time: the same settings are applied again, and nothing else changes

### Rule: A setting is a line of a file under .github/, applied by its target

- `.github/repository.json` changed, then `make gh-settings`: the repository merges a pull request by squash or
  rebase, deletes the branch after, and offers no wiki and no projects
- `.github/branch-protection.json`, then `make gh-main-protection`, after the first push: `main` takes a pull
  request only, has a linear history, and takes no force push, administrators included
- A job the pipeline runs for every pull request is a required check of `main`, by its name. The file names none
  until the pipeline is here
- The page of the repository on GitHub points to the site of the hub on GitHub Pages, `homepage` of
  `.github/repository.json`, and the site points to where the demo lives, from the day the demo is up
- `make pages-build`: `archie slidev build --base /data-contract-hub/` writes every deck of `slides/` as a static
  site into `build/site/<deck>/`, and `make pages-index` the page, `site/index.html` with the logo and the decks
  by their titles. The page holds Docsie's journey, the problem the hub solves, and two buttons:
  `See Docsie`, the live demo, asleep until the demo is up, and `Get Docsie`, the command line
- `make pages-publish`: the branch `gh-pages` holds the site, as `solution-architecture-tools` publishes its own.
  The workflow `pages-publish` runs it, started by hand, from the day archie has a download a runner takes
- `make pages-init`: GitHub Pages serves the branch, `.github/pages.json`
- The decks play on Slidev 53.0.0 in the Playwright image, the versions `solution-architecture-tools` and
  `data-contracts-poc` play theirs on; `make meet-docsie` plays the deck, with `archie slidev up`

**Questions**

1. The repository is public from `gh repo create`, and the carve out is reviewed once before it is public,
   [Nothing of a company is in the hub](#rule-nothing-of-a-company-is-in-the-hub). The protection of `main` needs
   a public repository on a free plan. Public from the first commit, with the review before the first push of
   what moved in, or private until the review?

## The hub stands alone

**Goal:** the product, in a repository of its own: a catalog to see the data contracts in, an editor for their
rules, a service that serves them, and a command line.

| In `data-contracts-poc` | Is | Goes to |
|---|---|---|
| `rules-specs/` | the service: the contracts over HTTP, the play of an example, a rule, and a flow, the registration | the hub |
| `rules-editor/`, `compose.rules-editor.yaml` | the web application, with its features | the hub |
| `data-contract-reader/` | the library that reads a data contract | the hub |
| `migration/` | the SDK: checks a message, migrates it, builds a sample; the stored format of a Booking | the hub |
| `data-contract-artifacts/` | the build that packs a contract's files as an artifact, and the BOM | the hub, the build; the artifacts of the company's contracts are built in `data-contracts-poc` |
| `catalog/`, `compose.catalog.yaml`, the `catalog-*` targets | the load of the contracts into the catalog, OpenMetadata | the hub |
| `mapping-specs/` | Booking 1.0.0 and 2.0.0, Event, the Event Adapter Specs of CargoLink, the clients TMS and CargoLink, the ontology | the hub, as its examples, once nothing of the company is in them |
| planned | the command line `docsie` | the hub |
| `data-contracts/` | the seed: the real schemas, their contracts, the real clients | stays, as the configuration |
| `docs/atlassian` | the pages and the issues | stays |
| `platform/`, `stories/`, `app/`, `connect/`, `connect-transform/`, `gateway/`, `examples/tms/`, the confluent universe, the root features, `slides/` | the company's setup: the runtime, the confluent universe it plays on, and its talks | stays; the carve out takes from it what a part of the hub needs |

- The builds that stay take what moves as published artifacts already, never as a project of the same build:
  `connect-transform` takes the service and the SDK, `connect-transform/build.gradle:19`; `gateway`, `platform`,
  and `examples/tms` take the SDK, `gateway/build.gradle:20`, `platform/build.gradle:21`,
  `examples/tms/build.gradle:34`.
- The service takes the reader and the SDK, `rules-specs/build.gradle:68`; the SDK takes the reader,
  `migration/build.gradle:21`.
- The editor's image is built with the icons of the decks, `slides/public/images`,
  `compose.rules-editor.yaml:17`.
- The service runs as a service of the universe, `compose.confluent.yaml:346`, registers the contracts in Schema
  Registry, and the catalog reads the topics from the broker and the registry.
- The service reads the specifications from a folder, `CONFIG_DIR`, or from a branch of a repository,
  `CONFIG_REPO` and `CONFIG_REF`, and a workspace from a branch of the same repository.

**Story:** I clone `data-contract-hub`, start it, and see a catalog of data contracts, read and play their rules
in the editor, and get a contract from the service, with nothing of another repository on my machine.

### Rule: The hub brings what its parts need, and runs the tests it needs

Decided 2026-12-12: the carve out brings what is needed for its parts and is able to run the tests it needs. The
confluent universe is the company's setup and stays with the company.

- A fresh clone, with no access to `data-contracts-poc` and no confluent universe: `make` builds the libraries,
  the service, and the editor, and `make check` is green
- `make up`: the service and the editor are up on the examples of the hub, each on its address, started by a
  compose of the hub's own
- What a part of the hub needs from the rest of `data-contracts-poc` comes with it: the make and Gradle
  conventions its builds stand on, the image of a Boot application, the icons the editor shows, the test fixtures
  its tests use. The carve out finds each by building and testing the part alone
- The tests of the hub play on what the hub brings: the unit tests, on the SDK's registry in memory, and the
  editor's features, the five folders of `rules-editor/tests/e2e/features`, `client`, `contract`, `flow`, `spec`,
  `workspace`, in the browser against the service and the editor of the hub
- A scenario that needs more than the hub brings, a broker, the Inbound Event Adapter, the object store, is the
  company's and stays behind: the carve out names each one it leaves, with what it needed

### Rule: A part moves with its tests, and they count the same before and after

- The tests of a part, run in `data-contracts-poc` at the commit the hub takes it from: their count, passed and
  total, is the yardstick, kept outside the repository
- The same tests in the hub, under the part's name and the root package: the same count, green, less the
  scenarios left behind, each named

### Rule: The company's repository uses what the hub brings, and adds what it needs

- `data-contracts-poc` takes the hub's libraries and images, and adds its own: the confluent universe, the
  platform and its stories, the Event Adapters, the object store gateway, and the features that play a message
  through them
- The registration of the contracts in a schema registry, and the load of the catalog from a broker, are run by
  the company on its universe, with what the hub brings for them: the route `POST /contracts/register` and the
  catalog's load
- The hub names no address of the universe: where its service registers and what its catalog reads are settings
  of who runs it

### Rule: Booking 1.0.0 and 2.0.0 are the examples of the hub

- The hub's `examples/`: the data contracts of Booking, major versions 1 and 2, and of Event, the Event Adapter
  Specs of CargoLink, the clients TMS and CargoLink, the ontology
- The service of a fresh clone serves them: `GET /contracts/booking` answers both major versions

### Rule: Nothing of a company is in the hub

- The repository starts on a history of its own: no commit of `data-contracts-poc` is carried over
- Its sources, tests, examples, documents, and pictures hold no name of a company, of its clients, or of its
  systems, no host, and no id
- A file that moves and names the company is written again on the invented example, before it is committed: the
  schema of Event with its entity and the two documents generated from them, the data products of the two
  clients, one Event Adapter Spec of CargoLink, two tests of the service, and one of the editor
- The root package and the group lose `.poc`: `dk.mathmagicians.datacontracts`, agreed 2026-12-12
- The carve out is reviewed for it once, by themathmagician, before the repository is public

### Rule: The hub shows and plays as many expression languages as are defined, and supports two

Decided 2026-12-12: JSONata and CEL are the languages we support. No language is hardcoded, and no work goes
into supporting a third.

- A language is defined in one place: its name, the engine that plays a rule, and what reads a rule into the
  parts the editor shows as blocks. The service, its routes, and the editor take the languages from there: the
  tabs of an Event Adapter Spec, the values a route accepts for `{language}`, and the folders of rule files are
  the languages that are defined
- JSONata and CEL are defined so, each on the engine of Confluent's rule module
- A language of one's own is added by its grammar: the build generates its parser with ANTLR, and a visitor of
  the parse tree plays a rule and gives its parts. The hub keeps this as a skeleton, with one rudimentary
  example language, YAEL, yet another expression language, `yael` where a language is named; decided 2026-12-12
- YAEL is a grammar of a few lines, a read of a value and one condition, a visitor for it, and one small rule of
  an example written in it. The third language of `data-contracts-poc`, its grammar, its engine, and the specs
  written in it, does not move
- The example language taken out of where it is defined: the hub builds, and the editor shows the tabs CEL and
  JSONata, with no other change
- The README says how a language is added: the grammar, the visitor, the one place it is defined

### Rule: The hub ships as published images, an example compose, and a command line

Decided 2026-12-12: the images are published on GitHub, as `data-contracts-poc` publishes its own,
`.github/workflows/cicd.yaml:61` and `platform.mk:17`. A user builds no image.

- A release tag: the pipeline publishes the image of the service, `data-contract-hub`, and of the editor,
  `data-contract-editor`, to `ghcr.io/mathmagicians`, each under the version of the release
- The example compose of the hub names the two images at a version, and `docker compose up` on it, with no
  checkout of the hub, serves the examples and shows them in the editor
- The same compose with `CONFIG_DIR` set to a folder of one's own: the service serves that folder's contracts
- The command line is one jar on the releases on GitHub, [its map](#the-hub-has-a-command-line-docsie). A Data
  Steward and a tester take it by the wrapper, `docsiew`, that `docsie wrapper` writes into a repository, pinned
  by its version and the SHA-256 of the jar, as `archie` does it; decided 2026-12-13
- `docsiew.bat`, for Windows without the shell git brings, follows the one of `archie` when that is there. An
  executable that needs no Java, a native image, is not tried before the wrapper is released

### Rule: A part that answers over HTTP follows the blueprint of a service

Decided 2026-12-13, themathmagician: every service has a health endpoint, an info that shows the tag of the
release and the commit, and its OpenAPI document served in one way. The blueprint is
[ADR001](../../adr/adr001-service-blueprint.md), decided 2026-12-13.

- The service, the editor, and the gateway of the demo each answer `/livez`, `/readyz`, `/info`, and
  `/openapi.yaml`, as the blueprint says them
- A part that moves in without one of the three gets it as it lands: the service has its OpenAPI document and
  neither health nor info, the editor has none of the three

### Rule: The pipeline of the hub follows ADR002

Decided 2026-12-13, themathmagician: "you should test the build artifact you publish, not rebuilt!", "should
never accept a failing pipeline", "pipeline should run all tests", "pipelines run on pr period". The decision is
[ADR002](../../adr/adr002-workflows-send-a-release-candidate-through-stages.md): a workflow builds a release
candidate once, on a pull request, and sends it through its stages. What it means for this release:

- The pipelines that come with the parts have defects, and are fixed to the decision as they land
- Every test of the hub runs in a job of the pipeline, on a pull request: the lint, the unit tests of each
  part, the features of the editor, the scenarios of the catalog, and `make check` on `examples/`
- The candidates of this release are the jar of the command line, the image of the service, the image of the
  editor, and the libraries
- A test that runs in no job, or only after the merge, is a finding, and so is a job that builds from source
  after the tests, to publish

### Rule: The hub serves the configuration of a repository it is pointed at

- The service started with `CONFIG_REPO` and `CONFIG_REF` of another repository: it serves that repository's
  data contracts, and the editor shows them, the workspaces of that repository among them
- The service started with neither: it serves the hub's examples

**Questions**

2. The catalog in the hub: OpenMetadata reads topics from a broker, which the hub does not bring. The hub's own
   tests hold the load against its examples without a broker, as drawn, or the catalog's features stay with the
   company?
3. The seed is laid out for Maven, `booking/`, `event/`, `clients/`, `service.yaml` at its root, and the reader
   reads `data-contracts/<entity>/` beside `specs/` and `clients/`. Which of the two layouts is the
   configuration's? Read in the code, 2026-12-12, at `5f225da` of `data-contracts-poc`:
   - an entity is a folder of `data-contracts/` that holds an `entity.yaml`; a folder without one, a `pom.xml`,
     a `target/`, is not read. The seed's entities are read as they lie, with `data-contracts/` as the folder
   - `service.yaml` is read beside the folders of the entities, where the seed has it
   - the clients are read from `clients/` beside `data-contracts/`; the seed has them inside it. This is the one
     difference, with `specs/`, which the seed does not have
   - recommended: the layout is the hub's, as `examples/` has it. The seed moves its `clients/` up one folder,
     and no code of the hub changes. Not checked: whether the Maven build of the seed packs `clients/`
4. Answered 2026-12-12: the third language of `data-contracts-poc` does not go with the hub. The hub keeps the
   way to add a language, ANTLR and a visitor, as a skeleton with a trimmed example, and supports JSONata and
   CEL.
5. Answered 2026-12-12: the hub supports CEL beside JSONata, as it is built.
6. Confluent's libraries the SDK is built on, the serializers and `kafka-schema-rules`: their licences are read
   before the hub is public. Not checked.
7. Answered 2026-12-12: the licence is MIT, [LICENSE](../../../LICENSE).
8. Answered 2026-12-12: the names of the parts are agreed, [the names](release-0.0.1.md#the-names).
9. One build or several: each part of `data-contracts-poc` that moves is a Gradle build of its own, with its
   wrapper and its `gradle.properties`. One Gradle build with a project per part, the BOM naming the versions
   once, or the builds as they are?

## The spec of the rules editor and the data contract is the hub's

**Goal:** the hub holds the spec of what it holds: the maps, the scenarios' plan, and the decisions of the rules
editor and the data contract, from its release 0.0.1 on.

- The maps are in the plan of `data-contracts-poc`, by release, with the maps of what stays there:

| In `data-contracts-poc`, under `docs/releases` | The maps of the hub in it | State there |
|---|---|---|
| `archived/release-0.0.3/discovery.md` | The data contract; The rules editor | delivered |
| `release-0.0.4/discovery.md` | Play shows a value at each block; A consumer holds its inbound quality rules; An Event Adapter Spec is a list of small rules, played in order; The data contract of an entity is a package; A migration rule is played on an example | changing until the release is merged |
| `release-0.0.4/formulation.md`, `automation.md` | the scenarios and the tasks of the same features | changing until the release is merged |
| `release-0.0.5/discovery.md` | A steward reads a data contract; The stack; The design system; The components; The screens; From edit to pull request; Reference data, and the conversion rules that give its values; Workspaces; The data contract as a tree | the parked rows keep moving |
| `release-0.0.5/formulation.md`, `automation.md` | the scenarios and the tasks of the same features | the parked rows keep moving |

- What stays in the plan of `data-contracts-poc`: the Event Adapters, the object store gateway, the SDK handing a
  client a Booking from the object store, the load generator, the catalog on the universe, the seed, and the
  decision records of the universe, `docs/adr.md`

**Story:** I read what the editor, the service, and the SDK do, and why, in the repository that holds them, so
that a rule and its code change together.

### Rule: A map moves with the code it describes, from the commit the code is taken from

- A map of the table, at the commit of the merged release: it is in this folder, its links point at files of the
  hub, and the parts are called by their names in the hub
- A map of a feature that is delivered: its row in the catalog is in Verification, with the dates of its gates as
  `data-contracts-poc` signed them
- A map of a feature that is not started: its row is in Discovery, and waits for the release themathmagician
  names

### Rule: A map that moves holds nothing of a company

- A map that names the company, a client, a system, a host, or a person: it is written again on the invented
  example before it is committed, [Nothing of a company is in the hub](#rule-nothing-of-a-company-is-in-the-hub)

### Rule: The spec has one home

- After the cut, a map that moved is removed from `data-contracts-poc`, in a change of its own, and its catalog
  links to the hub's

**Questions**

10. A feature that spans both, a rule played in the editor and the same rule applied by the Inbound Event
    Adapter: its map moves with the editor's half and `data-contracts-poc` keeps the adapter's, or it stays whole
    where its scenarios play?
11. The delivered features: their maps move whole, as the record of why the code is as it is, or the hub starts
    from the rules that hold today, without the questions and the rounds that led to them?

## data-contracts-poc takes the hub as a dependency

**Story:** I keep my company's data contracts in my repository and see, play, and serve them with the hub, at a
version I name, so that my repository holds my configuration and none of the hub's code.

### Rule: The repository holds the configuration, and no code of the hub

- After the cut: the folders of [the table](#the-hub-stands-alone) that go to the hub are out of
  `data-contracts-poc`
- The configuration is the real schemas with their contracts and the real clients, from the seed

### Rule: The hub comes as published libraries and images, each version named once

- A build that stays and takes a library takes it under the hub's group, at a version the build names
- `make rules-editor-up`, or the target that takes its place: the images of the hub's service and editor, pulled
  at the version named, on the configuration of that repository

### Rule: The hub shows the company's contracts

- The service pointed at that repository's configuration: `GET /contracts` lists the real entities, and the
  editor opens each
- The catalog loaded from the same: a data product per major version of each real entity

## The hub has a command line, docsie

**Goal:** one command line for who writes a data contract, `docsie`. It lints the files of a contract,
generates the examples its rules are proven on, valid test data among them, and plays a message through a
contract, with no service started and no registry called.

- The SDK holds what the commands do, built and tested: a contract registered in a registry in memory,
  `EntityContract`; a message with a value in every field, a field bound to a list holding a value of it,
  `SampleBuilder`; the message every domain rule accepts, `validExample`, and the one a rule refuses, with that
  rule, `rejectedExample`; what the rules say of a message, `check`; a message in another major version,
  `migrate`. All of `migration/src/main/java`, package `sdk`
- The reader refuses a contract that does not hold together, with the file and the reason: a schema that
  describes another record than the entity, a version outside its major version, a field bound to a list its
  reference data does not hold, an example that names no domain rule, `ContractReader` of `data-contract-reader/`
- A contract lists its examples, each a file of Avro JSON, valid or refused by the rule it names under `rejects`,
  `mapping-specs/data-contracts/booking/v2/contract.yaml:71`

```
docsie lint
docsie show <entity>
docsie example list <entity>
docsie example check <entity>
docsie example generate <entity> [--major <n>] [--rejects <rule>] [--with <field>=<value>] [--without <field>]
docsie validate <entity> [--] <file>...
docsie migrate <entity> --to <n> [--] <file>...
```

Drafted 2026-12-12, from themathmagician's words: our own command line creates our examples and lints our
schemas and contracts, and it generates valid test data, the examples for the rules. The verbs `validate`,
`migrate`, and `show` are of the plan the command line comes from; `sample` and `rejected-example` of that plan
are `example generate`, without and with `--rejects`.

**Story:** I write a data contract, and my terminal tells me whether it holds together, gives me a valid message
and a refused one for each rule, and shows a message in another major version, so that I prove a contract before
anything is registered.

### Rule: A command reads as git's, and chains

- `docsie <command> <subcommand> [flags] [--] [<file>...]`; `--` ends the flags
- What a command gives goes to standard output, what it has to say to standard error:
  `docsie example generate booking | docsie validate booking -- -` reads the message from the pipe
- A command ends with 0 when it did what it was asked, with 1 when it did not, and with 2 for a command or a
  flag it does not know
- `docsie`, `docsie help`, and `docsie --help`: the commands, a line each, and an example.
  `docsie <command> --help`: its usage, its flags, and an example. `docsie --version`: the version
- Output for a machine is a line per thing, tab separated; a message is Avro JSON, as a contract's examples are
- A command that is not built says so, and ends with 1
- A flag that takes a value takes it as the next word or after `=`: `--major 1`, `--major=1`. A flag of another
  command ends with 2, with the usage of the command; a flag without its value ends with 1, with what it takes
- `docsie example`: the usage of each command that starts with that word, a line each

### Rule: The tool says hello

Decided 2026-12-12: the tool is `docsie`, a hard-working gnome with contracts to manage, Docsie Gnomenclature,
and sparkles around her; a contract has its stamp and its ribbon. She is she and her. Her name is DOCS, the
letters of ODCS shuffled, and she hints at it. She is proud of the standard in how she speaks.

- `docsie hello`: the gnome, holding a contract with its stamp and its ribbon, says her name and what the
  tool is for, and that she is 100% Open Data Contract Standard, the name said out, ODCS beside it
- What she is proud of is proven: every ODCS document the hub writes is held against the schema the standard
  publishes for its version, in `make check`. Not built: the documents are written by `data-contracts-poc` today,
  and nothing here holds one against the standard
- The help on a terminal opens with her; piped, the help holds text only
- `make help` prints her, from the file the tool prints her from

### Rule: The contracts are the ones of the folder the command runs in

- In a folder that holds `data-contracts/`: the commands read it, as the service reads its `CONFIG_DIR`
- `--config <folder>` names another
- In a folder without `data-contracts/` and without `--config`: the command names the folder it looks for, and
  ends with 1

### Rule: lint says whether a contract holds together, a line per finding

- `docsie lint`, on the examples of the hub: nothing on standard output, and 0
- A `contract.yaml` whose version is outside its major version: a line, the file, a tab, what is off, and 1
- A schema that is no Avro, a field bound to a list the reference data does not hold, an example that names a
  rule the major version does not have, a rule whose file is missing in a language of the entity: a line each
- Every contract of the folder is linted, and a finding in one does not stop the next

### Rule: example generate writes a message the rules accept, the same at each run

- `docsie example generate booking`: a Booking of the highest major version as Avro JSON, a value in every
  field, a field bound to a list holding the first value of the list, and every domain rule accepts it
- `--major 1`: the Booking of major version 1
- `--with totalDimensions.height=120`: that field holds that value; `--without consignee`: that field holds
  nothing
- A message a rule refuses is no valid example: the command names the rule and its reason on standard error,
  writes nothing, and ends with 1
- Two runs give the same bytes

### Rule: example generate --rejects writes a message that one rule refuses

- `--rejects incoterms-is-in-incoterms-2020`, a rule generated from a list: the field holds a value outside the
  list, and that rule, and no other, refuses the message
- `--rejects dimensions-are-positive --with totalDimensions.height=0`, a written rule: the value that breaks it
  is given, and that rule refuses the message
- `--rejects` of a written rule without a value that breaks it, or with one that another rule refuses first:
  the command says which rule refused, or that none did, and ends with 1
- `--rejects` of a name that is no domain rule of the major version: the command lists the rules, and ends with 1

### Rule: example check plays the examples a contract lists

- `docsie example check booking`: a line per example, its major version, its name, and `valid` or the
  rule that refuses it, and 0
- A valid example that a rule refuses, a refused one that another rule or none refuses: its line says what was
  expected and what happened, and the command ends with 1
- An example of the same name in two major versions: the migration rules carry the one to the other

### Rule: validate and migrate play a message of one's own

- `docsie validate booking -- message.json`: nothing, and 0, for a message the schema and the rules
  accept; the rule and its reason, and 1, for one they refuse
- `docsie migrate booking --to 1 -- message.json`: the message in major version 1, on standard output

### Rule: The hub eats its own dogfood

Decided 2026-12-12: our own command line creates our examples and lints our schemas and contracts.

- The messages under `examples/` are written by `docsie example generate`: `make examples-gen` runs it
  for each example a contract lists, and a second run changes no file
- `make check` runs `docsie lint` and `docsie example check` on `examples/`, and is red when one is
- A step on a contract that the command line does not have is a command to add, with its rule here; until it is
  built it is a line of dogfood owed in the release's `automation.md`

### Rule: The pipeline builds a command line a user downloads

- A release tag: the pipeline puts the command line on the release on GitHub
- A user checks the repository out and builds it: `make install`, then `docsie --help`, the same command
  line

**Questions**

12. An example names what it shows, `with-consignee`, `sea-freight-fas`, and a generated message holds
    `consignee-1`. A contract says the values of an example beside its name, `with:` and `without:`, and
    `example generate` writes the file from them, or the hand-written examples stay and only the new ones are
    generated?
13. A written rule has no value that breaks it unless someone gives one. The contract says it per rule, a
    `breaks:` with the fields and their values, so that every rule has its refused example generated, or it is
    given on the command line only?
14. The Event Adapter Specs have examples too, a message of a System of Records with what it comes to.
    `docsie` plays them, `docsie spec check`, in this release or the next?
15. Answered 2026-12-12: the command line is built in `data-contract-cli/`, a build of its own, with the parser
    of arguments written by hand, as `archie` of `solution-architecture-tools` has it, and no dependency for it.

## The contract container stands alone, and who a user is stays outside it

**Goal:** the service is the mechanics of a data contract and nothing else, shipped as one container: anyone in
our ecosystem starts it and has a local, portable contract to work with and test against. Who a user is, and
what a user may do, is the editor's.

Drafted 2026-12-12, from themathmagician's words: two roles, a viewer, who is asked for a name for now, and a
Data Steward, who creates a workspace, a branch, and a pull request; the mechanics of the rules and the specs
are separated from things like login; the contract container ships standalone.

- The service holds no user today: it reads the specifications from a folder, `CONFIG_DIR`, or from a branch,
  `CONFIG_REPO` and `CONFIG_REF`, and a workspace from a branch of the same repository
- The browser talks to the editor's server only, and the editor's server to the service, by one setting,
  `NUXT_RULES_SPECS_URL`, `rules-editor/nuxt.config.ts:43`
- Two routes of the service write outside it: `POST /contracts/register`, to a schema registry, and
  `POST /config/refresh`. The plays compute and write nothing

**Story:** I start one container and have the data contracts of my team on my machine, to read, to play a rule
on, and to hold my message against, with no login, no editor, and nothing else running.

### Rule: The contract container is the service, and runs alone

- `docker run` of the image `data-contract-hub`, with nothing else started: `GET /contracts` lists the examples
  of the hub, and a play of a rule answers
- The same with a folder of one's own mounted and named by `CONFIG_DIR`: it serves that folder's contracts
- It calls nothing when it starts: no broker, no schema registry, no repository, no provider of a login
- A team bakes its contracts into an image of its own, from the hub's image and its folder, and hands that
  image to who tests against it: the same contracts at the same version on every machine

### Rule: The service knows no user

- No route of the service asks who calls: it has no login, no session, no role, and no setting of a provider
- What the service does is a function of the configuration it reads and the message it is given
- A check that a caller may do something is never in the service. It is in the editor's server, before the
  service is asked

### Rule: The editor knows two roles, a viewer and a Data Steward

- A viewer is asked for a name, and gives one: the editor shows it, and the viewer reads every contract and
  plays every rule
- A Data Steward does what a viewer does, and creates a workspace, a branch of the configuration's repository,
  and a pull request from it
- A viewer who asks for a workspace or a pull request is refused by the editor, with what a Data Steward is
- A route of the editor's server is guarded by a role, never by how the user signed in

### Rule: How a user signs in is one place of the editor, replaced without touching a route

- The name a viewer gives is the first way to sign in. A second one, an account of GitHub or of a Keycloak
  realm, gives the same two roles from what it knows of the user, and changes no route and no page but the one
  that asks
- The service, the SDK, and the command line are built and tested with no way to sign in on their classpath

### Rule: The demo bends nothing

Decided 2026-12-13, themathmagician: the goal is the hub installed on a company's cluster by a deploy of
Argo CD, [release 0.0.3](../release-0.0.3/discovery.md). The demo on Cloudflare proves that the parts run, and
takes little time.

- The demo takes a part as a cluster takes it: its image, its environment, and the blueprint of a service
- Nothing of the demo is in a part: no check of the gateway, no path of the gateway, no setting of Cloudflare.
  A part that would have to change for the demo is a finding, and the demo waits

### Rule: DEV is the one environment the hub runs, and it is on Cloudflare

Decided 2026-12-13, themathmagician: Cloudflare is DEV, and nothing more. DEV is the environment of
[ADR002](../../adr/adr002-workflows-send-a-release-candidate-through-stages.md), and the demo is DEV.

- DEV is `data-contract-hub.mathmagicians.dk`: the gateway, a Worker, and a container per part, on the account
  of Mathmagicians
- DEV is deployed by the pipeline, the job `cd`, with `wrangler`: a pull request deploys its candidate, the
  merge the release. No one deploys DEV from a machine but to try the deploy itself
- After the deploy the pipeline asks `/info` of the gateway and of each part, and holds the commit against the
  candidate's
- DEV serves `examples/` and nothing else: no contract of a company, no schema of a company
- DEV promises nothing: it sleeps, it is replaced by the next pull request, and what a person does there is gone
  with the next deploy
- Cloudflare is no place for another environment of the hub. A TEST or a PROD is of who installs the hub, on a
  platform of their own, [release 0.0.3](../release-0.0.3/discovery.md)
- The token the deploy uses, `CLOUDFLARE_API_TOKEN`, is a secret of the GitHub environment `DEV`, and of no
  other job than `cd`

### Rule: The demo opens with a GitHub login, for who is invited, and what it costs has a ceiling

Decided 2026-12-12: the demo is not open to anyone, so that nothing runs up the account. Decided 2026-12-13: a
person signs in with GitHub, in place of the magic link of the day before. The demo lives at
`data-contract-hub.mathmagicians.dk`.

- Who is invited is an outside collaborator of this repository, with the role read: no seat, and no membership
  of the organization. Inviting and removing a person is done on GitHub, and nowhere else
- A gateway stands in front of the hub, with a path per part: `/hub/`, `/editor/`, `/catalog/`
- A person signs in with GitHub and is asked for no scope. The gateway asks GitHub whether the login is a
  collaborator, with a token of its own, and keeps the answer in a signed cookie that ends
- A request without a cookie, or of a login that is no collaborator: the page that says how to ask for an
  invitation, behind a Turnstile check, and no instance is woken
- The token of the gateway, the secret of its GitHub application, and the secret of Turnstile are secrets of the
  gateway. None is a line of this repository
- The check is of what stands in front of the hub where it is public, never of the service or the editor: the
  contract container on a machine of one's own asks for no login
- The public demo runs one instance of a part at most, and sleeps when nobody asks: the most a month costs is
  those instances awake for all of it
- Requests of one login above a number in a window are refused with 429 before they reach the instance
- The setup of the gateway follows what `theslope` does with `wrangler`, read 2026-12-13:
  - `wrangler` is a pinned dependency of the gateway's `package.json`, called as `npx wrangler` by make targets
    only: `demo-deploy`, `demo-logs`
  - one configuration file, with the compatibility date pinned, the logs and the traces switched on, and the
    host as a route of the zone; what is not secret is a variable of that file
  - a secret is never in the file: it is set on Cloudflare with `wrangler secret put`, and in the pipeline it
    is a secret of a GitHub environment, with `CLOUDFLARE_API_TOKEN` the one token the deploy uses
  - the job that deploys needs the jobs that test, has read permission only, and writes the version, the
    commit, and the address it deployed to into its summary and an artifact
  - the version and the commit are given to the deploy, and the gateway says them on `/info`
- A request that is no read and no play, or whose body is above a few kilobytes, is refused before it reaches
  the instance

**Questions**

18. A Data Steward creates a branch and a pull request, which a repository takes from an account it knows. For
    now a Data Steward is asked for a name as a viewer is, and the editor writes with a token of its own, or a
    Data Steward signs in with GitHub from the start, and the branch and the pull request are theirs?
19. The branch and the pull request are written by the editor's server, so the service stays free of a
    repository's token, or by a third part beside the two?
20. `POST /contracts/register` writes to a schema registry. It stays in the contract container, switched off
    unless a registry is named, or it moves out, to the command line, `docsie register`?
21. To test against: a client holds a message against the contract over HTTP. The route for it is the play of an
    example today. A route of its own, a message in, a verdict out, as `docsie validate` gives it, in
    this release?
22. Answered 2026-12-13: the demo keeps no keys. Who may enter is who GitHub holds as an outside collaborator of
    this repository.

## A deck explains the anatomy of a data contract, and what the hub provides

**Goal:** the repository answers for itself: a deck that a solution architect presents, of what a data contract
is made of, and of what the hub provides, the catalog, the editor, the service, the command line, with what is
built today.

**Story:** I open the deck of the hub and see the anatomy of a data contract and what I get, so that I decide
to use it without reading its sources.

### Rule: The deck shows the anatomy of a data contract on the examples of the hub

- A slide per part of a contract, each shown on Booking: the entity, a major version and its semantic versions,
  the schema, the domain rules, the migration rules, the reference data, the examples
- What a slide shows is read from `examples/`, by a path and a part of the file, never typed again on the slide

### Rule: The deck says what the hub provides, and what is built

- A slide per part the hub provides, by [its name](release-0.0.1.md#the-names), with what it does for a user
- A part that is not built says so on its slide, as its help does

### Rule: The words of the hub are a vocabulary of their own

Decided 2026-12-12: nothing company specific enters; the hub has a domain vocabulary that is clean, and that
maps exactly into the work for a client.

- The words are in the README, one table: a data contract, an entity, a major version, a domain rule, a migration
  rule, a conversion rule, reference data, an Event Adapter Spec, a System of Records, a Data Steward
- A word of the hub has exactly one word in the vocabulary of who uses it. That mapping is the user's, kept in
  the user's repository; the hub holds none
- A name of a record, a namespace, a field, or a list in `examples/` is of the invented example. A namespace or
  an abbreviation of a company in a file that moves is replaced before the file is committed

**Questions**

16. The deck is written as Markdown and played by Slidev, as the decks of `data-contracts-poc` are, with
    `archie slidev build --base /data-contract-hub/` once it has run, which writes a deck as a static site into
    `build/site/<deck>/`, beside the page `make site-build` lays there, or by a make target of the hub?
17. The decks of `data-contracts-poc` on the data contract: the hub's deck is written new on the invented
    example, taking their drawings where nothing of the company is in them, or it starts from none of them?
