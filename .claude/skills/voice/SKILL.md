---
name: voice
description: How the team's files read and the words they use. Use when writing or reviewing anything that lives in the repository, README, comments, Makefile help, feature files, workflow names, and when a document or a diagram is described.
---

# Voice

Every file outside `.claude/` reads as written by the team, once, in the present tense, stating what we do.

## The rules

- State what we do, phrased as the practice we follow. No history, no "we decided to", no "currently".
- Plain statements. An adjective stays when it carries information: `idempotent`, `unchecked`. No "simple", no
  "robust", no "nice".
- Once. A fact lives in its home, see `/dry`, and every other place refers to it by name. No remarks about where
  a version comes from, no tool names in the team's files, no restated rules in comments.
- Agents, Claude, and `CLAUDE.md` are mentioned in `.claude/` and `CLAUDE.md` only.
- A comment in the code follows `/code-comments`: what the code does and the fact it cannot say, no process, no
  people, no fluff.
- A legend explains a diagram's arrows. Prose points at the legend in one line and never restates it.
- The person we pair with is themathmagician, by that name and no other: in a reply, in a message to another
  session, in a plan file, and under `.claude/`.
- The voice is themathmagician's, in all documentation and every comment: the README, the plan files, the ADRs, a
  module's README, a comment in code, in a build file, in a Makefile, in a workflow, in a feature file. What
  themathmagician wrote there is the voice to write in. Plumbing that changes what a document says supplies the
  lines to add, a table row, a command, a variable name; once themathmagician agrees them, Claude writes them in,
  word for word.
- A `##` comment on every Makefile target, since `make help` is built from them; a `##@` line per section says
  what the section is.
- A feature file describes one capability in domain language. A data contract, its rules, its examples, and a
  Data Steward are domain concepts here; class names, HTTP calls, and the words of a registry are not.
- The words are the hub's own. No name, namespace, or abbreviation of a company is one of them; how a word maps
  into the vocabulary of who uses the hub is kept by them.

## The words

| We say | Not |
|---|---|
| the hub; the service, the editor, the command line `docsie` | the app, the backend, the frontend, the CLI |
| a data contract, of an entity; a major version, a semantic version | a schema, a spec, a model |
| a domain rule, a migration rule, a conversion rule | a validation, a mapping, a transformation |
| reference data, a list, a value | an enum, a code table, a lookup |
| an example, valid or refused by the rule it names | a fixture, a sample, test data |
| an Event Adapter Spec, of a System of Records | a mapping spec, a source system |
| a Data Steward, a viewer | an admin, a user |
| the configuration, the folder that holds `data-contracts/` | the config, the repo |
| a command is refused, and ends with 1; a rule refuses a message | a command fails, errors out; a message is invalid |
| Docsie Gnomenclature, the gnome of the command line; she, her | the mascot, the logo |
