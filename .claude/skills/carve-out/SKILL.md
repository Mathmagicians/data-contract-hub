---
name: carve-out
description: How a reusable tool is carved out of the project that grew it, into a repository of its own - the IPR protected, the tool separated from the project's mess, a proof of concept taken to production. Use when a part is about to move from the project into the hub, when a file from the project is read, copied, or renamed, when deciding what is the tool's and what is the project's, when the project is to take the tool back as a dependency, and before the first commit and the first push of what moved.
---

# Carve out

A project grows a tool while it solves its own problem. The carve out gives the tool a repository of its own: what
is reusable is ours, and public; what is the project's stays with the project, and the project installs the tool
as anyone would. The hub is carved out of `data-contracts-poc` this way, as `archie` was out of its project.

Three things are won, in this order: the IPR is protected, the tool is separated from the mess of the project,
and a proof of concept becomes something that runs in production.

## Protect the IPR

- The line is drawn before a file moves: what the tool is, by its parts and their new names, in the release's
  plan. What is not on the list stays.
- Nothing of a company enters: no host, no id, no name of a person, a client, or a system, no real schema, no
  real contract, no commit. `CLAUDE.md`, `Nothing of a company`, holds the rule.
- The history stays behind. A part arrives as files at a commit that is named, never as commits.
- An invented example replaces the real one, with a clean vocabulary that maps word for word into the project's.
  The mapping is kept by the project, not here.
- A finding that names something of a company is told in chat, never written into a file.
- The licence, and the licences of what the tool is built on, are read before the repository is public.
- The tree that holds what moved is not committed before the names of the company are replaced, and not pushed
  before themathmagician's review.

## Separate the tool from the mess

- Read what the code does before it moves. The project's names for it are not the tool's.
- A yardstick first: the tests of the part, run in the project at the commit, their counts kept outside the
  repository. The part is in when its tests are green here at the same counts.
- The first slice changes no behaviour: the part moves under its new name and the hub's root package, with its
  tests, and nothing else. A cleanup is a change of its own, after.
- What the part needs from the rest of the project is found by building and testing it alone. Each need is
  either brought, replaced, or named as left behind with what it needed.
- A fact gets one home on the way in, the `dry` skill: a language, a version, a name defined once.
- The mechanics of the tool know nothing of who the user is, where it runs, or which platform is beneath it.
  Sign-in, a registry, a cloud are at the edge, replaceable.
- The project that is being carved from is not disturbed: nothing is written into its folder, what is needed is
  asked of its session, and a part that is still changing there is taken after its release is merged.

## From proof of concept to production

- The tool has a command line that others install, and the hub is its first user, the `eat-our-own-dogfood`
  skill: what the hub needs done to its examples, a command does.
- Every part runs alone: a build of its own, an image of its own, an example compose, no universe required.
- What ships has a version, from a tag, and a place to take it from: libraries, images, a download.
- The settings of the repository, the pipeline, and the site are files, applied by make targets, the `iac`
  skill.
- The spec moves with the code: the maps and the decisions of the parts that moved are written into the hub's
  plan, with nothing of the company in them.
- The documentation is for a stranger: a README that says what it is and how to get it, a site, a deck, a demo.

## The return

The carve out is done when the project takes the tool back as a dependency: its builds take the hub's libraries
and images under their new names, its own configuration is its seed, the features that needed its universe play
there, and the folders that moved are removed from it. Until then the tool lives in two places, and the plan
says which one is ahead.

## In review

- A name, a host, a namespace, or a schema of a company in a file of the hub: blocker.
- A part moved without its yardstick, or green at other counts: blocker.
- A behaviour changed in the slice that moves a part: its own change.
- A part that reaches into the project, or knows who the user is: a finding, with what replaces it.
