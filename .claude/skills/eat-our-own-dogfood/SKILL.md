---
name: eat-our-own-dogfood
description: The hub's own command line, docsie, is what creates, lints, and plays the hub's examples. Use before writing or changing anything under examples/, a schema, a contract.yaml, a rule, an example message, or a reference data file, before adding a make target or a test that reads them, and when a step is about to be done by hand, by a script, or by a test of its own that a command of docsie does or should do.
---

# Eat our own dogfood

What a user of the hub does to a data contract, we do to ours, with the same command line. `examples/` is the
first repository that uses `docsie`, and the hub's build is its first pipeline.

## The rule

- An example message is generated, never typed: `docsie example generate` writes it, valid, or refused by
  the rule it names. A message written by hand is a finding.
- A schema, a `contract.yaml`, a rule, and a reference data file are linted by `docsie lint`, the same
  run a user gets. `make check` calls it on `examples/`, and is red when it is.
- The examples a contract lists are played by `docsie example check`: a valid one is accepted, a refused
  one is refused by the rule it names and by no other.
- A step we need and the command line does not have is a command to add, with its map in the release's
  `discovery.md`, never a script beside it, a test that does the same in Java, or a make recipe of its own.
- What the command line does, it does through the SDK. A check written in the command line that the service or a
  client needs too is a missing method of the SDK.

## Before a change under examples/

1. Name the command that makes the change or proves it. It is in the help: `docsie --help`.
2. The command is built: run it through its make target, and keep what it printed for the report.
3. The command is not built: say so, in one line, with the command it should be. The change waits for it, or is
   made by hand and listed as dogfood owed, themathmagician's decision.

## Dogfood owed

A place where the hub does by hand, by a script, or in a test of its own what its command line is for. Each is a
line of the release's `automation.md`, with the command that replaces it, and is gone when that command runs in
`make check`.

## In review

A change under `examples/` names the command that produced or checked it. The `review-standard` skill ranks a
hand-typed example, a private script, and a check outside the SDK as findings against this skill.

## What it is not

- Not a reason to build a command nobody outside would run. A command earns its place by a story of a user, the
  `discovery` skill.
- Not a second home for a rule of a contract. The reader and the SDK hold what a contract is; the command line
  prints it, the `dry` skill.
