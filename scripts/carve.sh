#!/bin/sh
# Takes the parts of the hub out of data-contracts-poc, at a commit, into this repository, each under its name
# here, and renames the root package. It reads the commit, never the working tree there, and writes here only.
# make carve runs it.
#
#   sh scripts/carve.sh <data-contracts-poc> <commit> <data-contract-hub>
#
# What it leaves for an edit, reviewed as a diff: the group in the build files, the paths between the builds,
# mapping-specs named in a comment, and everything of a company in examples/.
set -eu

FROM=$1
AT=$2
TO=$3

# <folder there> <folder here>: the folder as the commit has it, without what a build wrote
take() {
    mkdir -p "$TO/$2"
    git -C "$FROM" archive "$AT" "$1" | tar -x -C "$TO/$2" --strip-components=1
    echo "$1 -> $2"
}

take data-contract-reader data-contract-reader
take migration data-contract-sdk
take data-contract-artifacts data-contract-artifacts
take catalog data-contract-catalog
take mapping-specs examples

# the specs in the third language do not move
rm -f "$TO"/examples/specs/*/*-ourown.spec.yaml

# the root package loses .poc: the folders, then the text
for part in data-contract-reader data-contract-sdk data-contract-artifacts; do
    find "$TO/$part" -type d -path '*/dk/mathmagicians/datacontracts/poc' | while read -r poc; do
        mv "$poc"/* "$(dirname "$poc")"/
        rmdir "$poc"
    done
    grep -rl 'dk\.mathmagicians\.datacontracts\.poc' "$TO/$part" | while read -r file; do
        perl -pi -e 's/dk\.mathmagicians\.datacontracts\.poc/dk.mathmagicians.datacontracts/g' "$file"
    done
done

echo "the files that still name the old repository, its folders, or its group, for an edit:"
grep -rlE 'mapping-specs|data-contracts-poc|datacontractspoc|platformGradle|rules-specs' \
    "$TO/data-contract-reader" "$TO/data-contract-sdk" "$TO/data-contract-artifacts" \
    "$TO/data-contract-catalog" "$TO/examples" || true
