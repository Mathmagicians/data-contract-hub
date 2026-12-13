# data-contract-hub: a catalog of data contracts, an editor for their rules, a service that serves them, and a
# command line. `make` lists the targets.
#
# The repository on GitHub is created once, by hand, the commands at gh-init; after the first push, make gh-init
# applies its settings, the protection of main, and GitHub Pages.
# A setting changes in its file under .github/, then its target runs: make gh-settings, make gh-main-protection.

# the name of the repository and of its service
NAME := data-contract-hub
# the command line, and its build
CLI := docsie
GRADLE_CLI := ./gradlew -p data-contract-cli
# the version of the command line, from git tags, evaluated once, on first use
VERSION = $(eval VERSION := $(shell $(GRADLE_CLI) -q version))$(VERSION)
# the logo, the one the tool's help prints
LOGO := data-contract-cli/src/main/resources/dk/mathmagicians/datacontracts/cli/logo.txt
# where make pages-build lays the site, and the path GitHub Pages serves it under: /<repository>/
SITE ?= build/site
BASE ?= /$(NAME)/
# the checkout of data-contracts-poc that make carve takes the parts from
POC ?= ../data-contracts-poc
# archie, of solution-architecture-tools, which builds a deck as a static site: the one on the path
ARCHIE ?= archie
# where make install puts the command line: PREFIX/lib/docsie, and its launcher linked as PREFIX/bin/docsie
PREFIX ?= $(HOME)/.local
# owner/name of the repository on GitHub, read from the remote origin
GITHUB_REPO = $(eval GITHUB_REPO := $(shell git remote -v 2>/dev/null | awk '/^origin.*\(fetch\)/ { print $$2 }' | sed -E 's|.*github.com[:/]||; s|\.git$$||'))$(GITHUB_REPO)

.DEFAULT_GOAL := help
.PHONY: help check build test format clean version install run uninstall carve slides-lock slides-up pages-index pages-build pages-publish gh-init gh-settings gh-main-protection gh-pages

# sections are the ##@ lines, targets the ## comments
help:      ## this list, with the logo
	@cat $(LOGO)
	@printf '%s\n' "$(NAME)"
	@sed -nE 's/^##@ (.*)/\n\1/p; s/^([a-z-]+):.*## *(.*)/  \1\t\2/p' $(MAKEFILE_LIST) | expand -t 22
	@echo

##@ Build, the CI gate
check: build   ## the build, what the pipeline runs

build:     ## the command line: format the Java sources that are off, compile, unit tests, jar; with CI set the formatting is checked only
	@$(GRADLE_CLI) build

test:      ## the unit tests of the command line
	@$(GRADLE_CLI) test

format:    ## format the Java sources in place, without a build
	@$(GRADLE_CLI) spotlessApply

clean:     ## remove build output
	@$(GRADLE_CLI) clean

version:   ## from git tags: 1.2.3 at tag v1.2.3, 1.2.4-SNAPSHOT after it
	@echo $(VERSION)

##@ The command line
install:   ## build docsie from this checkout and put it under PREFIX, default ~/.local: PREFIX/lib/docsie, and PREFIX/bin/docsie, which is to be on the path
	@$(GRADLE_CLI) -q installDist
	@mkdir -p $(PREFIX)/lib $(PREFIX)/bin
	@rm -rf $(PREFIX)/lib/$(CLI)
	@cp -R data-contract-cli/build/install/$(CLI) $(PREFIX)/lib/$(CLI)
	@ln -sf $(PREFIX)/lib/$(CLI)/bin/$(CLI) $(PREFIX)/bin/$(CLI)
	@echo "$(PREFIX)/bin/$(CLI)"

run:       ## install docsie, then run it: ARGS='<command>', the help without
	@$(MAKE) --no-print-directory install > /dev/null
	@$(PREFIX)/bin/$(CLI) $(ARGS)

uninstall:   ## remove what make install put under PREFIX
	@rm -rf $(PREFIX)/lib/$(CLI) $(PREFIX)/bin/$(CLI)

##@ The carve out
# What moved is not committed before the names of a company in examples/ are replaced.
carve:     ## take the reader, the SDK, the artifacts, the catalog, and the examples out of data-contracts-poc at COMMIT=<commit>, under their names here; POC=<folder>, default ../data-contracts-poc; then list the files left for an edit
	@test -n "$(COMMIT)" || { echo "name the commit to take the parts from: make carve COMMIT=<commit>"; exit 1; }
	@sh scripts/carve.sh $(POC) $(COMMIT) $(CURDIR)

##@ The site on GitHub Pages, its decks built by archie: archie and Docker are what the machine needs
slides-lock:   ## write slides/package-lock.json from slides/package.json, with the npm of the image the decks play in; after a change to package.json
	@docker run --rm -v $(CURDIR)/slides:/slides -w /slides --entrypoint npm mcr.microsoft.com/playwright:v1.64.1-noble install --package-lock-only --ignore-scripts --no-audit --no-fund

slides-up:   ## a deck in the browser, live reload and presenter notes: DECK=<deck>, default meet-docsie
	@$(ARCHIE) slidev up $(or $(DECK),meet-docsie)

# site/index.html is the page: @LOGO@ is the line the logo goes in, @DECKS@ the one the decks go in, by their titles
pages-index:   ## the page of the site, under SITE: the files of site/, its index.html with the logo and the list of the decks; no Docker
	@mkdir -p $(SITE) build/pages && cp -R site/. $(SITE)/ && touch $(SITE)/.nojekyll
	@sed 's/&/\&amp;/g; s/</\&lt;/g' $(LOGO) > build/pages/logo
	@for d in slides/*.md; do n=$$(basename $$d .md); echo "    <li><a href=\"$$n/\">$$(sed -n 's/^title: *//p' $$d | sed -n 1p)</a></li>"; done > build/pages/decks
	@sed -e '/@LOGO@/r build/pages/logo' -e '/@LOGO@/d' -e '/@DECKS@/r build/pages/decks' -e '/@DECKS@/d' site/index.html > $(SITE)/index.html
	@if [ -n "$(DOMAIN)" ]; then echo "$(DOMAIN)" > $(SITE)/CNAME; fi
	@echo "$(SITE)/index.html"

pages-build:   ## the site GitHub Pages serves, under SITE, default build/site: every deck of slides/ as a static site of its own, served under BASE, and the page that lists them; DOMAIN=<host> names a custom domain
	@rm -rf $(SITE) && mkdir -p $(SITE)
	@$(ARCHIE) slidev build --base $(BASE)
	@$(MAKE) --no-print-directory pages-index

pages-publish: pages-build   ## publish SITE as the content of the branch gh-pages on origin, which GitHub Pages serves; no branch is checked out
	@git fetch -q origin gh-pages 2>/dev/null || true
	@cd $(SITE) && export GIT_DIR=$(CURDIR)/.git GIT_WORK_TREE=. GIT_INDEX_FILE=$$(mktemp -u) \
	  && git add -A -f . && tree=$$(git write-tree) && rm -f $$GIT_INDEX_FILE \
	  && parent=$$(git rev-parse -q --verify origin/gh-pages || true) \
	  && if [ -n "$$parent" ] && [ "$$tree" = "$$(git rev-parse "$$parent^{tree}")" ]; then echo "the branch gh-pages holds the site already"; \
	     else commit=$$(git commit-tree $$tree $${parent:+-p $$parent} -m "site: published from $$(git rev-parse --short HEAD)") \
	       && git push -q origin $$commit:refs/heads/gh-pages && echo "the branch gh-pages is at $$commit"; fi
	@echo "the site: $(if $(DOMAIN),https://$(DOMAIN)/,https://$(shell echo $(dir $(GITHUB_REPO)) | tr -d / | tr A-Z a-z).github.io/$(notdir $(GITHUB_REPO))/)"

##@ Repository, the settings on GitHub
# The repository on GitHub is created once, by hand, and no target does it:
#   git init -b main
#   gh repo create Mathmagicians/data-contract-hub --public --source=. --remote=origin
gh-init: gh-settings gh-main-protection gh-pages   ## the settings of the repository on GitHub, the protection of main, and GitHub Pages on the branch gh-pages, after the first push; run again, it applies them again

gh-settings:   ## apply .github/repository.json to the repository on GitHub: how a pull request merges, what the repository offers
	@gh api --method PATCH repos/$(GITHUB_REPO) --input .github/repository.json --jq .full_name

gh-main-protection:   ## apply .github/branch-protection.json to main; main is on GitHub, after the first push
	@gh api --method PUT repos/$(GITHUB_REPO)/branches/main/protection --input .github/branch-protection.json --jq .url

# Pages serves a branch that is there: where origin has no gh-pages, an empty commit starts it, made without a
# checkout, and make pages-publish puts the site on top
gh-pages:   ## have GitHub Pages serve the branch gh-pages, as .github/pages.json says, and start the branch, empty, where origin has none; then print where the site is
	@git ls-remote --exit-code -q origin gh-pages > /dev/null 2>&1 || { tree=$$(git hash-object -w -t tree /dev/null) \
	  && commit=$$(git commit-tree $$tree -m "site: the branch GitHub Pages serves") \
	  && git push -q origin $$commit:refs/heads/gh-pages && echo "the branch gh-pages is on origin, empty"; }
	@gh api --silent --method POST repos/$(GITHUB_REPO)/pages --input .github/pages.json 2>/dev/null || gh api --silent --method PUT repos/$(GITHUB_REPO)/pages --input .github/pages.json
	@gh api repos/$(GITHUB_REPO)/pages --jq '"pages: \(.html_url)", "  branch: \(.source.branch)", "  folder: \(.source.path)", "  status: \(.status)"'

# what stays on the machine, beside this file
-include .make.private
