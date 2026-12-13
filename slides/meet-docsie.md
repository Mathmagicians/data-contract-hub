---
theme: default
title: Meet docsie
info: Docsie Gnomenclature, the command line of the data-contract-hub, and what she keeps in order.
transition: slide-left
layout: cover
---

# docsie ✨

The gnome who makes your data contract dreams come true

```
          /\
         / ** \
        /______\
       d(o)-(o)b       Hello, I am Docsie Gnomenclature.
         \ ~~ /        Press space. I have contracts to show you.
```

---

# What is in a name

<v-clicks>

- `docsie`. Spell it backwards? Nobody can. Shuffle it: **DOCS**, **ODCS**.
- ODCS is the Open Data Contract Standard. Docsie is sooooo compliant.
- She speaks ODPS too, the Open Data Product Standard, for who uses a contract.
- Gnomenclature: the words of a contract, kept by a gnome.

</v-clicks>

---

# The anatomy of a data contract

<v-clicks>

- An **entity**, Booking, and its **major versions**, 1 and 2
- A **schema** per major version: what a message holds
- **Domain rules**: what a message has to say to be accepted
- **Migration rules**: how a message is carried between major versions
- **Reference data**: the lists a field takes its value from
- **Examples**: a valid one, and one refused by each rule, so every rule is proven

</v-clicks>

---

# The shape of every command

```bash
docsie <command> <subcommand> [flags] [--] [<file>...]
```

<v-clicks>

- What a command gives goes to standard output, what it has to say to standard error. So it pipes.
- It ends with `0` when it did the thing, `1` when it refused, `2` when it does not know the command.
- `--help` works after every command.

</v-clicks>

---

# What she keeps in order

```bash
docsie lint                          # do the contracts hold together, a line per finding
docsie example generate booking      # a message every domain rule accepts
docsie example check booking         # play the examples a contract lists
docsie validate booking -- msg.json  # hold a message against the schema and the rules
docsie migrate booking --to 1 -- msg.json
```

<div v-click class="mt-6 text-sm opacity-70">

Today she says hello and knows her commands by name. Pick one that is not built, and she tells you so herself.

</div>

---
layout: center
---

# Say hello

```bash
make install
docsie hello
```

<div class="mt-10 text-sm opacity-70">

✨ Psst, a builder? Want to build me? [All of me is on GitHub](https://github.com/Mathmagicians/data-contract-hub) ;)

</div>
