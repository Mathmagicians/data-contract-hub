# Release 0.0.2

| **Version** | **Date** | **Updated** | **Branch** |
|-------------|----------|-------------|------------|
| 0.0.2 | | 2026-12-12 | not started |

What is parked here, and the backlog handed over, wait for [release 0.0.1](../release-0.0.1/release-0.0.1.md).

| Feature | Issue | State | Examples agreed | Spec signed | Spec green | Map |
|---------|-------|-------|-----------------|-------------|------------|-----|
| The documentation of the hub is a site, generated from its docs | | Parked | | | | |
| A part is held against the blueprint of a service by a check | | Parked | | | | |

## The backlog handed over, 2026-12-12

What was planned in `data-contracts-poc` for the parts that move is the hub's from here on. Each line is named
here and waits for its map, which moves in with its part, from the commit of the merge. The work goes the
JSONata path first; no work on CEL is planned from this list.

| What | State when handed over | With which part |
|---|---|---|
| A change is tried before it is proposed: the edit in the browser, on top of the workspace compared with what is live | Discovery | the editor |
| Apply is a pull request: an edit is a branch, a publish a pull request; the editor shows Edit and Publish disabled | Discovery | the editor |
| What a Data Steward may change, a conversion rule, a domain rule, or both, and where a change is tried, on the examples of the Event Adapter Spec or on a message the Data Steward gives | open questions | the editor |
| A consumer verifies what comes in with its quality rules, through the SDK | Discovery | the SDK |
| The command line on the SDK: the builder of samples and the check are built | go given, not started | `docsie`, [0.0.1](../release-0.0.1/discovery.md#the-hub-has-a-command-line-docsie) |
| The SDK is the one place that runs a contract: it registers it in a registry in memory, checks a message, migrates it, and builds a sample; the fixtures of the tests take their registration and their examples from it | go given, not started | the SDK |
| One engine answers "is this message valid": the play of a contract's example asks the SDK's check | found, to be designed and shown first | the service |
| A flow drawn from the documents: the service gives a flow as PlantUML, an overview with a context diagram per producer and consumer, and the detail, the steps of a flow | go given, not started | the service |
| The journey of the data: a file of the user's own in place of an example | not started | the editor |
| The copies of one rule per item of a list in an Event Adapter Spec, as one expression over a table | not started | `examples/` |
| Two of the five examples of Event name a file that is not in the repository, and answer 422 when played | open | `examples/` |
| The data contract of an entity is a package: its open tasks, and those done in part | Automation | the reader, the SDK, the service |
| The workflow of the editor, with no required check. Run once on GitHub in `data-contracts-poc`: the runner had no space left on its disk after lint, types, and the unit tests, when the features were to start in the browser on the editor's image and the confluent universe. The hub plays the features without the universe, and the first run of its workflow shows whether the disk holds | open | the editor |
| The prefix of a workspace's branch has two homes: the service answers it, and the editor types it and does not read the answer | the service's half done | the editor |
| The editor's blocks show after about a second in a browser on the machine, and after four to nine in the container | found | the editor |
| A played step of a flow gives the value at each part of its rules in JSONata; a rule in CEL gives none | built for JSONata | the service |
| Confluent's `JsonataExecutor` keeps a parsed expression between records, and is asked for one record at a time | fixed; a fact for who shares an executor | the SDK |

Two tasks touch both repositories and stay in the plan of `data-contracts-poc`, each with a half here:

- The major version an application reads has one home, in the reader; the hub's migration reads it there.
- A domain rule rejects a message, where the editor's feature says "refused" today: two lines of the feature,
  and the description of the example one of them quotes.

## Parked

- The documentation of the hub is a site, generated from its docs. Parked 2026-12-12. The site of 0.0.1 is one
  page, `site/index.html`, and the decks. What generates the documentation is open: Nuxt Content with Nuxt UI
  is what was looked at, and is an external that gets its security review before it is proposed.
- A part is held against [ADR001](../../adr/adr001-service-blueprint.md) by a check. Parked 2026-12-13. A target
  `blueprint-check URL=<part>` asks a running part its routes, the codes, the headers, and what `/info` says,
  with what the machine has; a linter of the OpenAPI document with rules of ours is an external, and gets its
  security review before it is proposed.
