---
name: wonderland-generate-story
description: Build a command of docsie from its specification. Use when a command has its map in the release's discovery.md and its feature file, and no code yet; a part of the specification that is missing is written first, with themathmagician, as step 0. The run ends when make check is green and the command's help says what it does. The README holds the standards, this skill the order of work and the gates.
---

# Generate a command

A command is specified before its code: its map with rules and examples in the release's `discovery.md`, and its
feature in domain language. This skill turns the specification into the code the checks accept, nothing more.

## Input

- The map of the command in `docs/releases/<release>/discovery.md`: the story, each rule with its examples.
- The feature file of the command, where the release has reached Formulation.
- `DataContract`, `Command`, `Flag`, and `DataContractTest`, read in full before writing: how a command is named,
  its help, its flags, and its refusals.

## Step 0, when a part of the specification is missing

Before any code: the map exists and its examples are agreed, or the run stops and writes them with
themathmagician, one rule at a time, each after their yes. A draft is shown in full and written after the yes.

## Write, in this order

1. The test of the first example, red: `<Command>Test`, the name of a test the rule it proves, in the domain's
   words.
2. The class of the command, package-private where one package holds it: `HELP`, in the sections of the tool's
   help, USAGE, SUBCOMMANDS, FLAGS, EXAMPLES, and `run`, which gets the folder, the stream it prints to, and its
   words.
3. The dispatch in `DataContract`: the command's entry in `Command`, its help on `--help`, its line under COMMANDS.
4. A flag the command reads: its entry in `Flag`, with what it takes and what it says.
5. The next example, red, then green, until the map's examples are tests.
6. The README's command list.

The command follows the tool's conventions: `docsie <command> <subcommand> [flags] [--] [<file>...]`, what it
gives on standard output and what it has to say on standard error, 0 when it did what it was asked, 1 with a
`Refused` when it did not, 2 for a command or a flag it does not know. A command that is named and not built yet
answers with `Refused.notYet`.

No new dependency. Nothing of a company. The names are the specification's, never a synonym.

## Gates, in this order

| Gate | Red says |
|---|---|
| `make check` | a compile error, a failing unit test, a format violation |
| `make run ARGS='<command> --help'` | the help does not say what the command does |
| `docsie lint` and `docsie example check` on `examples/`, once they are built | a contract of the hub that does not hold together, an example that plays other than it says |

A red gate names what to change; change the code, never the specification or the features, and run the gates
again from the first.

## What the run reports

Outcome first, then the gates' outputs, then the files written, one line each, then what was left out and why.
Nothing to stage: themathmagician stages and commits.
