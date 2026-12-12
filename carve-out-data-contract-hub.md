# Carve out: data-contract-hub

The spec of one carve out of [the split](discovery-split.md), written to be read alone: what lets a user see a
catalog of data contracts, read and edit their rules, and have the contracts served from a service leaves
`data-contracts-poc` and becomes `data-contract-hub`, a new repository of Mathmagicians, public, open source.
`data-contracts-poc` stays the company's, with its configuration, and takes the hub as a dependency. Who carves it
out refines it there, from [the work package](#the-work-package) and the questions parked with it.

Decided 2026-12-12, by themathmagician:

- the repository is `data-contract-hub`, and it has a command line
- it starts on a git history of its own
- Booking 1.0.0 and 2.0.0 of today stay with it, as its test examples
- `data-contracts-poc` gets the real schemas, the ones of the seed under [`data-contracts/`](../../../data-contracts)

## What moves, and what stays

| Today, in `data-contracts-poc` | Is | Goes to |
|---|---|---|
| [`rules-specs/`](../../../rules-specs) | the service: the contracts over HTTP, the play of an example, a rule, and a flow, the registration | the hub |
| [`rules-editor/`](../../../rules-editor), [`compose.rules-editor.yaml`](../../../compose.rules-editor.yaml) | the web application, with its features | the hub |
| [`data-contract-reader/`](../../../data-contract-reader) | the library that reads a data contract | the hub |
| [`migration/`](../../../migration) | the SDK: checks a message, migrates it, builds a sample; the stored format of a Booking | the hub |
| [`data-contract-artifacts/`](../../../data-contract-artifacts) | the build that packs a contract's files as an artifact, and the BOM | the hub, the build; the artifacts of the company's contracts are built in `data-contracts-poc` |
| [`catalog/`](../../../catalog), [`compose.catalog.yaml`](../../../compose.catalog.yaml), the `catalog-*` targets | the load of the contracts into the catalog, OpenMetadata | the hub |
| [`mapping-specs/`](../../../mapping-specs) | Booking 1.0.0 and 2.0.0, Event, the Event Adapter Specs of CargoLink, the clients TMS and CargoLink, the ontology | the hub, as its examples, once nothing of the company is in them |
| planned, [0.0.4, automation.md](../release-0.0.4/automation.md), the row of the SDK's command line | the command line `data-contract` | the hub |
| [`data-contracts/`](../../../data-contracts) | the seed: the real schemas, their contracts, the real clients | stays, as the configuration |
| [`docs/atlassian`](../../atlassian) | the pages and the issues | stays |
| `platform/`, `stories/`, `app/`, `connect/`, `connect-transform/`, `gateway/`, `examples/tms/`, the confluent universe, the root features, `slides/` | the company's setup: the runtime of the PoC, the confluent universe it plays on, and its talks | stays; the carve out takes from it what a part of the hub needs |

- The builds that are named in the last row take what moves as published artifacts already, never as a project of
  the same build: `connect-transform` takes `rules-specs` and `migration`,
  [`connect-transform/build.gradle:19`](../../../connect-transform/build.gradle#L19); `gateway`, `platform`, and
  `examples/tms` take `migration`, [`gateway/build.gradle:20`](../../../gateway/build.gradle#L20),
  [`platform/build.gradle:21`](../../../platform/build.gradle#L21),
  [`examples/tms/build.gradle:34`](../../../examples/tms/build.gradle#L34).
- `rules-specs` takes the reader and `migration`, [`rules-specs/build.gradle:68`](../../../rules-specs/build.gradle#L68);
  `migration` takes the reader, [`migration/build.gradle:21`](../../../migration/build.gradle#L21).
- The editor's image is built with the icons of the decks, `slides/public/images`,
  [`compose.rules-editor.yaml:17`](../../../compose.rules-editor.yaml#L17).
- The service runs as a service of the universe, [`compose.confluent.yaml:346`](../../../compose.confluent.yaml#L346),
  registers the contracts in Schema Registry, and the catalog reads the topics from the broker and the registry.
- The service reads the specifications from a folder, `CONFIG_DIR`, or from a branch of a repository,
  `CONFIG_REPO` and `CONFIG_REF`, and a workspace from a branch of the same repository.

## The hub stands alone

**Story:** I clone `data-contract-hub`, start it, and see a catalog of data contracts, read and play their rules
in the editor, and get a contract from the service, with nothing of another repository on my machine.

### Rule: The hub brings what its parts need, and runs the tests it needs

Decided 2026-12-12: the carve out brings what is needed for its parts and is able to run the tests it needs. The
confluent universe is the company's setup and stays with the company.

- A fresh clone, with no access to `data-contracts-poc` and no confluent universe: `make` builds the libraries,
  the service, and the editor, and `make check` is green
- `make up`: the service and the editor are up on the examples of the hub, each on its address, started by a
  compose of the hub's own
- What a part of the hub needs from the rest of this repository comes with it: the make and Gradle conventions
  its builds stand on, the image of a Boot application, the icons the editor shows, the test fixtures its tests
  use. The carve out finds each by building and testing the part alone
- The tests of the hub play on what the hub brings: the unit tests, on the SDK's registry in memory, and the
  editor's features, the five folders of
  [`rules-editor/tests/e2e/features`](../../../rules-editor/tests/e2e/features), `client`, `contract`, `flow`,
  `spec`, `workspace`, in the browser against the service and the editor of the hub
- A scenario that needs more than the hub brings, a broker, the Inbound Event Adapter, the object store, is the
  company's and stays behind: the carve out names each one it leaves, with what it needed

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

- The hub's `examples/`, today's `mapping-specs/`: the data contracts of Booking, major versions 1 and 2, and of
  Event, the Event Adapter Specs of CargoLink, the clients TMS and CargoLink, the ontology
- The service of a fresh clone serves them: `GET /contracts/booking` answers both major versions

### Rule: Nothing of a company is in the hub

- The repository starts on a history of its own: no commit of `data-contracts-poc` is carried over
- Its sources, tests, examples, documents, and pictures hold no name of the company, of its clients, or of its
  systems, no host, and no id. Today the company is named in these files that move:
  - [`Event.1.0.0.avsc`](../../../mapping-specs/data-contracts/event/v1/schema/Event.1.0.0.avsc),
    [`event/entity.yaml`](../../../mapping-specs/data-contracts/event/entity.yaml), and the two ODCS documents
    generated from them
  - [`TMS.1.0.0.odps.yaml`](../../../mapping-specs/clients/tms/TMS.1.0.0.odps.yaml),
    [`CargoLink.1.0.0.odps.yaml`](../../../mapping-specs/clients/cargolink/CargoLink.1.0.0.odps.yaml)
  - [`cargolink-event-ourown.spec.yaml`](../../../mapping-specs/specs/cargolink/cargolink-event-ourown.spec.yaml)
  - `OdcsTest` and `ClientsTest` of `rules-specs`, `useClientValidation.unit.spec.ts` of the editor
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
- YAEL is today's OUROWN trimmed until it is not recognised: a grammar of a few lines, a read of
  a value and one condition, a visitor for it, and one small rule of an example written in it. The grammar and
  the engine of the original, a colleague's work that gave the idea, do not move, and neither do the two original
  specs, [`cargolink-booking-ourown.spec.yaml`](../../../mapping-specs/specs/cargolink/cargolink-booking-ourown.spec.yaml)
  and [`cargolink-event-ourown.spec.yaml`](../../../mapping-specs/specs/cargolink/cargolink-event-ourown.spec.yaml),
  or `make rules-specs-generate`
- The example language taken out of where it is defined: the hub builds, and the editor shows the tabs CEL and
  JSONata, with no other change
- The README says how a language is added: the grammar, the visitor, the one place it is defined

### Rule: The hub serves the configuration of a repository it is pointed at

- The service started with `CONFIG_REPO` and `CONFIG_REF` of another repository: it serves that repository's
  data contracts, and the editor shows them, the workspaces of that repository among them
- The service started with neither: it serves the hub's examples

### Rule: The hub has a command line, data-contract

- `data-contract validate <file>`, `sample`, `rejected-example`, `migrate`, `show`, as planned in 0.0.4 on the
  SDK, whose builder of samples and check are built,
  [`SampleBuilder`](../../../migration/src/main/java/dk/mathmagicians/datacontracts/poc/sdk/SampleBuilder.java),
  [`EntityContract`](../../../migration/src/main/java/dk/mathmagicians/datacontracts/poc/sdk/EntityContract.java)
- built by the hub's pipeline into a command line a user downloads from the releases on GitHub, or builds from a
  checkout, as [`arch-tool`](carve-out-arch-tool.md) is

## data-contracts-poc takes the hub as a dependency

**Story:** I keep my company's data contracts in my repository and see, play, and serve them with the hub, at a
version I name, so that my repository holds my configuration and none of the hub's code.

### Rule: The repository holds the configuration, and no code of the hub

- After the cut: the folders of the table above that go to the hub are out of `data-contracts-poc`
- The configuration is the real schemas with their contracts and the real clients, from the seed

### Rule: The hub comes as published libraries and images, each version named once

- A build that stays and takes a library today takes it under the hub's group, at a version the build names
- `make rules-editor-up`, or the target that takes its place: the images of the hub's service and editor, pulled
  at the version named, on the configuration of this repository

### Rule: The hub shows the company's contracts

- The service pointed at this repository's configuration: `GET /contracts` lists the real entities, and the
  editor opens each
- The catalog loaded from the same: a data product per major version of each real entity

## The work package

| Slice | Where | Task |
|---|---|---|
| 1. The cut | `data-contract-hub` | the repository, public, on a history of its own, with its licence, its build, and its pipeline |
| | | what the table names moves in, under the hub's group and root package |
| | | the languages defined in one place, JSONata and CEL, and the skeleton of a language of one's own with its trimmed example, YAEL |
| | | `examples/`, from `mapping-specs/`, with nothing of the company in it |
| | | what each part needs from the rest of this repository, found by building and testing the part alone, comes with it |
| | | a compose of the hub's own for the service and the editor, without the confluent universe |
| | | the editor's features, green in the hub; each scenario left behind is named, with what it needed |
| | | the README, from the sections of this repository's README that describe what moved |
| | | the libraries and the images published under a version |
| | | the review of the carve out, once, before the repository is public: themathmagician's |
| 2. The dependency | `data-contracts-poc` | the builds that stay take the hub's libraries under their new names |
| | | the configuration is the seed's, in the layout the hub's reader reads, question 3 |
| | | the targets that start the service, the editor, and the catalog take the hub's images, on the company's universe |
| | | the features the hub left behind play here, on the universe |
| | | the folders that moved are removed, and the README, the workflows, and the plan follow |
| 3. The command line | `data-contract-hub` | `data-contract`, on the SDK, built by the pipeline into a download |

**Parked with the work package, 2026-12-12:** every question below goes with it to who carves the hub out and
refines it there. Where a question says "as drawn", that is the start.

**Questions**

1. Answered 2026-12-12: the runtime of the PoC and the confluent universe are the company's and stay. The hub
   brings what its parts need and runs its own tests; the company uses what the hub brings and adds what it
   needs.
2. The catalog in the hub: OpenMetadata reads topics from a broker, which the hub does not bring. The hub's own
   tests hold the load against its examples without a broker, as drawn, or the catalog's features stay with the
   company?
3. The seed is laid out for Maven, `booking/`, `event/`, `clients/`, `service.yaml` at its root, and the reader
   reads `data-contracts/<entity>/` beside `specs/` and `clients/`. Which of the two layouts is the
   configuration's?
4. Answered 2026-12-12: the original OUROWN does not go with the hub. It is a colleague's work that gave the
   idea. The hub keeps the way to add a language, ANTLR and a visitor, as a skeleton with a trimmed example, and
   supports JSONata and CEL.
5. Answered 2026-12-12: the hub supports CEL beside JSONata. The decision of 2026-12-11, JSONata only once the
   branch is merged, gives way to it for the hub.
6. Confluent's libraries the SDK is built on, the serializers and `kafka-schema-rules`: their licences are read
   before the hub is public. Not checked.
7. The licence of `data-contract-hub`?
8. Answered 2026-12-12: the names of the parts are agreed, [the names](discovery-split.md#the-names).
