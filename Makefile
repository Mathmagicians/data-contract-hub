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
# the version to release, the SNAPSHOT without its suffix, and the commit a build is made from
RELEASE = $(eval RELEASE := $(shell $(GRADLE_CLI) -q nextVersion))$(RELEASE)
SHA ?= $(shell git rev-parse HEAD 2>/dev/null)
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
# gh without a pager, so what a target prints reaches the shell
GH := GH_PAGER= gh
# owner/name of the repository on GitHub, read from the remote origin
GITHUB_REPO = $(eval GITHUB_REPO := $(shell git remote -v 2>/dev/null | awk '/^origin.*\(fetch\)/ { print $$2 }' | sed -E 's|.*github.com[:/]||; s|\.git$$||'))$(GITHUB_REPO)

.DEFAULT_GOAL := help
.PHONY: help check build test format clean version install run uninstall jar jar-check next-version git-tag-local git-tag gh-release release-files release-files-fetch release-files-check gh-release-jar carve meet-docsie pages-index pages-build pages-publish pages-init gh-init gh-settings gh-main-protection gh-check gh-settings-check gh-main-protection-check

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

# the one jar of the command line, the file a release carries
JAR = data-contract-cli/build/distributions/$(CLI)-$(VERSION).jar

jar:       ## the one jar of the command line, data-contract-cli/build/distributions/docsie-<version>.jar, which java -jar runs on a Java 25: what ./docsiew downloads; then its version and its commit, said by the jar
	@$(GRADLE_CLI) -q runnableJar
	@java -jar $(JAR) --version
	@echo "$(JAR), $$(du -h $(JAR) | cut -f1)"

# the jar is built once, by make jar: jar-check and release-files take the file that is there, and build nothing
jar-check:   ## the jar that make jar built, held against the build it comes from: the version and the commit, SHA=<commit>, default HEAD, in what it prints, the wrapper it writes, and ./docsiew running that jar by its SHA-256
	@test -f $(JAR) || { echo "no jar at $(JAR): make jar builds it"; exit 1; }
	@test "$$(java -jar $(JAR) --version)" = "$(CLI) $(VERSION) $(SHA)" || { echo "the jar says $$(java -jar $(JAR) --version), not $(CLI) $(VERSION) $(SHA)"; exit 1; }
	@rm -rf build/jar-check && mkdir -p build/jar-check/home build/jar-check/repository
	@cp $(JAR) build/jar-check/home/
	@cd build/jar-check/repository && java -jar $(CURDIR)/$(JAR) wrapper > /dev/null
	@test "$$(cd build/jar-check/repository && DOCSIEW_HOME=$(CURDIR)/build/jar-check/home ./docsiew --version)" = "$(CLI) $(VERSION) $(SHA)" || { echo "./docsiew does not run the jar it was written by"; exit 1; }
	@echo "the jar says $(CLI) $(VERSION) $(SHA), and ./docsiew runs it"

##@ The release, what the pipeline runs on main
next-version:   ## the version to release: the SNAPSHOT without its suffix, or the version of a tagged commit
	@echo $(RELEASE)

# A release is a git tag v<RELEASE> on HEAD. The pipeline tags on the runner, builds and checks on that tag, and
# pushes the tag when the build is green
git-tag-local:   ## tag v<RELEASE> on HEAD, on this machine only, so a build says the version it is released as; a tag that is there is left as it is
	@git rev-parse -q --verify refs/tags/v$(RELEASE) > /dev/null || git tag -a v$(RELEASE) -m "release $(RELEASE)"

git-tag: git-tag-local   ## tag v<RELEASE> on HEAD and push it; a tag that is there is left as it is; RELEASE defaults to the version of a tagged HEAD, else the next
	@git push -q origin v$(RELEASE)

gh-release:   ## the release v<RELEASE> on GitHub Releases, where the jar is put; the tag is there, make git-tag; a release that is there is left as it is
	@gh release view v$(RELEASE) > /dev/null 2>&1 || gh release create v$(RELEASE) --verify-tag --title "$(CLI) $(RELEASE)" --generate-notes
	@gh release view v$(RELEASE) --json url --jq '"released: \(.url)"'

# CI lays the files of a release under build/release and delivers them; CD takes them from there and builds nothing
release-files:   ## the files of a release, under build/release: the jar that make jar built, its SHA-256 beside it, and the jar as docsie.jar, the name the latest release is taken by
	@test -f $(JAR) || { echo "no jar at $(JAR): make jar builds it"; exit 1; }
	@rm -rf build/release && mkdir -p build/release && cp $(JAR) build/release/$(CLI)-$(VERSION).jar && cp $(JAR) build/release/$(CLI).jar
	@cd build/release && shasum -a 256 $(CLI)-$(VERSION).jar > $(CLI)-$(VERSION).jar.sha256 && cat $(CLI)-$(VERSION).jar.sha256

release-files-fetch:   ## the files of a release a run of the workflow cicd delivered, into build/release: RUN=<the run's id>
	@test -n "$(RUN)" || { echo "name the run: make release-files-fetch RUN=<the run's id>"; exit 1; }
	@rm -rf build/release && gh run download $(RUN) --repo $(GITHUB_REPO) --name release --dir build/release

release-files-check:   ## the files under build/release hold together: the jar has the SHA-256 written beside it, docsie.jar is the same file, and java -jar runs it, as a download is run
	@cd build/release && shasum -a 256 -c $(CLI)-*.jar.sha256 && cmp $(CLI)-*.jar $(CLI).jar
	@java -jar build/release/$(CLI).jar --version

gh-release-jar: release-files-check   ## put the files under build/release on the release v<RELEASE>, after their check; a file that is there is put again
	@gh release upload v$(RELEASE) build/release/$(CLI)-$(RELEASE).jar build/release/$(CLI)-$(RELEASE).jar.sha256 build/release/$(CLI).jar --clobber
	@gh release view v$(RELEASE) --json url,assets --jq '"released: \(.url)", (.assets[] | "  \(.name)")'

##@ The carve out
# What moved is not committed before the names of a company in examples/ are replaced.
carve:     ## take the reader, the SDK, the artifacts, the catalog, and the examples out of data-contracts-poc at COMMIT=<commit>, under their names here; POC=<folder>, default ../data-contracts-poc; then list the files left for an edit
	@test -n "$(COMMIT)" || { echo "name the commit to take the parts from: make carve COMMIT=<commit>"; exit 1; }
	@sh scripts/carve.sh $(POC) $(COMMIT) $(CURDIR)

##@ The site on GitHub Pages, its decks built by archie: archie and Docker are what the machine needs
meet-docsie:   ## the deck Meet docsie in the browser, played by archie; archie slidev down stops it
	@$(ARCHIE) slidev up meet-docsie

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
gh-init: gh-settings gh-main-protection pages-init   ## the settings of the repository on GitHub, the protection of main, and GitHub Pages on the branch gh-pages, after the first push; run again, it applies them again

gh-settings:   ## apply .github/repository.json to the repository on GitHub: how a pull request merges, what the repository offers; then print them as GitHub holds them
	@$(GH) api --silent --method PATCH repos/$(GITHUB_REPO) --input .github/repository.json
	@$(MAKE) --no-print-directory gh-settings-check

gh-main-protection:   ## apply .github/branch-protection.json to main; main is on GitHub, after the first push; then print the protection as GitHub holds it
	@$(GH) api --silent --method PUT repos/$(GITHUB_REPO)/branches/main/protection --input .github/branch-protection.json
	@$(MAKE) --no-print-directory gh-main-protection-check

gh-check: gh-settings-check gh-main-protection-check   ## the settings and the protection of main as GitHub holds them, a line each; nothing is changed

gh-settings-check:   ## the settings of the repository as GitHub holds them, a line each
	@$(GH) api repos/$(GITHUB_REPO) --jq '"$(GITHUB_REPO), \(.visibility)", "  description: \(.description)", "  homepage: \(.homepage)", "  wiki: \(.has_wiki)", "  projects: \(.has_projects)", "  squash merge: \(.allow_squash_merge)", "  merge commit: \(.allow_merge_commit)", "  rebase merge: \(.allow_rebase_merge)", "  auto merge: \(.allow_auto_merge)", "  delete branch on merge: \(.delete_branch_on_merge)"'

gh-main-protection-check:   ## the protection of main as GitHub holds it, a line each; red when main is not protected
	@$(GH) api repos/$(GITHUB_REPO)/branches/main/protection --jq '"main is protected", "  required checks: \(.required_status_checks.contexts | join(", "))", "  branch up to date before merge: \(.required_status_checks.strict)", "  admins included: \(.enforce_admins.enabled)", "  approving reviews: \(.required_pull_request_reviews.required_approving_review_count)", "  linear history: \(.required_linear_history.enabled)", "  force push: \(.allow_force_pushes.enabled)", "  deletions: \(.allow_deletions.enabled)"'

# Pages serves a branch that is there: where origin has no gh-pages, an empty commit starts it, made without a
# checkout, and make pages-publish puts the site on top
pages-init:   ## have GitHub Pages serve the branch gh-pages, as .github/pages.json says, and start the branch, empty, where origin has none; then print where the site is
	@git ls-remote --exit-code -q origin gh-pages > /dev/null 2>&1 || { tree=$$(git hash-object -w -t tree /dev/null) \
	  && commit=$$(git commit-tree $$tree -m "site: the branch GitHub Pages serves") \
	  && git push -q origin $$commit:refs/heads/gh-pages && echo "the branch gh-pages is on origin, empty"; }
	@gh api --silent --method POST repos/$(GITHUB_REPO)/pages --input .github/pages.json 2>/dev/null || gh api --silent --method PUT repos/$(GITHUB_REPO)/pages --input .github/pages.json
	@gh api repos/$(GITHUB_REPO)/pages --jq '"pages: \(.html_url)", "  branch: \(.source.branch)", "  folder: \(.source.path)", "  status: \(.status)"'

# what stays on the machine, beside this file
-include .make.private
