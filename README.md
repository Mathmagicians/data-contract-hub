# data-contract-hub

A catalog to see data contracts in, an editor for their rules, a service that serves them, and a command line,
`docsie`. Open source, under the [MIT licence](LICENSE).

## Where to see more

[mathmagicians.github.io/data-contract-hub](https://mathmagicians.github.io/data-contract-hub/) is the site of the
hub: what it provides, its deck, and the way to the live demo.

## How to get docsie

The command line is one jar, `docsie-<version>.jar`, on
[the releases](https://github.com/Mathmagicians/data-contract-hub/releases). It runs on the Java 25 of your
machine, the same file on macOS, Linux, and Windows.

In a repository, the command line comes with the checkout, and nobody installs it:

1. Once, in the repository, one line takes the jar of the latest release and has it write the wrapper:

   ```bash
   curl -fsSLO https://github.com/Mathmagicians/data-contract-hub/releases/latest/download/docsie.jar && java -jar docsie.jar wrapper && rm docsie.jar
   ```

2. Commit the two files it wrote, `docsiew` and `docsiew.properties`. The properties name the version and the
   SHA-256 of the jar that wrote them; compare it with the `.sha256` file the release carries beside the jar.

3. Everyone runs the command line through the wrapper, on Windows in the shell git brings:

   ```bash
   ./docsiew --version
   ./docsiew help
   ```

- `./docsiew` downloads the jar of that version once, into `~/.cache/docsiew`, and checks it against the
  SHA-256 on every run. Without the SHA-256 it runs nothing.
- A new version of the command line is a change of those two lines.

On a machine of your own, the jar runs as it is: `java -jar docsie-<version>.jar help`.

## The command line

```
docsie            the help: the commands, a line each
docsie hello      Docsie Gnomenclature, the gnome of the tool, says who she is
docsie wrapper    writes docsiew, which runs docsie in a repository without an install
docsie --version  the version, and the commit it was built from
make install      for who builds the hub: docsie from this checkout, under ~/.local
```

`docsie` says of a command that is not built yet that it is not, and ends with 1.

## Build

`make` lists the targets. `make check` is what the pipeline runs: the formatting, the compile with every warning
an error, and the unit tests.

The pipeline is `cicd.yaml`, and it runs on a pull request, and again on the merge to `main`. Its job `ci` runs
`make check`, then `make jar`, the one jar, `make jar-check` on that file, and delivers the file with its
SHA-256. Its job `cd` takes that file from the run, checks its SHA-256, and runs it as a download is run: it
builds nothing. `main` requires both of a pull request. The merge is a release: `ci` builds the jar at the
version it is released as, and the job `tag` tags the version and puts the file `cd` checked on the release.

## The site

`make pages-build` builds the site under `build/site`: the decks of `slides/`, each a static site of its own,
built by `archie` of [solution-architecture-tools](https://github.com/Mathmagicians/solution-architecture-tools)
in Docker, and the page `site/index.html` that lists them. `make pages-publish` puts it on the branch `gh-pages`,
which GitHub Pages serves. `make meet-docsie` plays the deck in the browser, and
`archie slidev down` stops it.

## The plan

[Release 0.0.1](docs/releases/release-0.0.1/release-0.0.1.md) holds the features and their states, and
[its maps](docs/releases/release-0.0.1/discovery.md) the rules of each.
[Release 0.0.3](docs/releases/release-0.0.3/release-0.0.3.md) is the deploy of the hub to a Kubernetes cluster by
Argo CD. The architecture decisions are under [`docs/adr`](docs/adr):
[ADR001](docs/adr/adr001-service-blueprint.md) is what every part that answers over HTTP provides, its probes,
its info, and its OpenAPI document.
