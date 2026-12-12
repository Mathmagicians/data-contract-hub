# data-contract-hub

A catalog to see data contracts in, an editor for their rules, a service that serves them, and a command line,
`docsie`. Open source, under the [MIT licence](LICENSE).

## Where to see more

[mathmagicians.github.io/data-contract-hub](https://mathmagicians.github.io/data-contract-hub/) is the site of the
hub: what it provides, its deck, and the way to the live demo.

## The command line

```
make install      builds docsie from this checkout and puts it under ~/.local
docsie            the help: the commands, a line each
docsie hello      Docsie Gnomenclature, the gnome of the tool, says who she is
```

`docsie` says of a command that is not built yet that it is not, and ends with 1.

## Build

`make` lists the targets. `make check` is what the pipeline runs: the formatting, the compile with every warning
an error, and the unit tests.

## The site

`make pages-build` builds the site under `build/site`: the decks of `slides/`, each a static site of its own,
built by `archie` of [solution-architecture-tools](https://github.com/Mathmagicians/solution-architecture-tools)
in Docker, and the page `site/index.html` that lists them. `make pages-publish` puts it on the branch `gh-pages`,
which GitHub Pages serves. `make slides-up` plays a deck in the browser.

## The plan

[Release 0.0.1](docs/releases/release-0.0.1/release-0.0.1.md) holds the features and their states, and
[its maps](docs/releases/release-0.0.1/discovery.md) the rules of each.
