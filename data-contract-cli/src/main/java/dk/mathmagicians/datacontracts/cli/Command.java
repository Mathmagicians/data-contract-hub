package dk.mathmagicians.datacontracts.cli;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/// A command of the tool: the words that name it, what it takes, what it does, and its help. The
/// help of the tool and the help of a command are written from here.
enum Command {
    LINT(
            "lint",
            "",
            false,
            "Say whether the data contracts hold together, a line per finding",
            List.of(Flag.CONFIG),
            List.of("lint", "lint --config examples")),
    SHOW(
            "show",
            "<entity>",
            false,
            "A data contract by its parts",
            List.of(Flag.CONFIG),
            List.of("show booking")),
    EXAMPLE_LIST(
            "example list",
            "<entity>",
            false,
            "The examples a data contract lists, a line each",
            List.of(Flag.CONFIG),
            List.of("example list booking")),
    EXAMPLE_CHECK(
            "example check",
            "<entity>",
            false,
            "Play the examples a data contract lists: a valid one is accepted, a refused one is"
                    + " refused by the rule it names",
            List.of(Flag.CONFIG),
            List.of("example check booking")),
    EXAMPLE_GENERATE(
            "example generate",
            "<entity>",
            false,
            "Write a message every domain rule accepts, or with --rejects one that the rule refuses",
            List.of(Flag.CONFIG, Flag.MAJOR, Flag.REJECTS, Flag.WITH, Flag.WITHOUT),
            List.of(
                    "example generate booking",
                    "example generate booking --major 1 --without consignee",
                    "example generate booking --rejects dimensions-are-positive --with"
                            + " totalDimensions.height=0",
                    "example generate booking | docsie validate booking -")),
    VALIDATE(
            "validate",
            "<entity>",
            true,
            "Hold a message against the schema and the domain rules of a data contract",
            List.of(Flag.CONFIG),
            List.of("validate booking -- message.json")),
    MIGRATE(
            "migrate",
            "<entity>",
            true,
            "A message in another major version, carried there by the migration rules",
            List.of(Flag.CONFIG, Flag.TO),
            List.of("migrate booking --to 1 -- message.json")),
    WRAPPER(
            "wrapper",
            "",
            false,
            "Write docsiew into this folder, to commit: ./docsiew runs docsie without an install",
            List.of(),
            List.of("wrapper"));

    private static final String HELP_FLAG = "-h, --help";

    final String words;
    private final String subject;
    private final boolean files;
    final String does;
    final List<Flag> flags;
    private final List<String> examples;

    /// @param subject what the command is about, after its words; empty for a command about every
    ///   contract
    /// @param files whether the command reads messages from files, or from the pipe
    /// @param examples lines a user types, without the name of the tool
    Command(
            String words,
            String subject,
            boolean files,
            String does,
            List<Flag> flags,
            List<String> examples) {
        this.words = words;
        this.subject = subject;
        this.files = files;
        this.does = does;
        this.flags = flags;
        this.examples = examples;
    }

    /// The command the words name: its own words come first, and what follows is its to read.
    static Optional<Command> of(List<String> typed) {
        return Arrays.stream(values()).filter(command -> command.isNamedBy(typed)).findFirst();
    }

    /// The commands that start with the word, `example` for the three of the examples.
    static List<Command> startingWith(String word) {
        return Arrays.stream(values())
                .filter(command -> command.named().getFirst().equals(word))
                .toList();
    }

    private List<String> named() {
        return List.of(words.split(" "));
    }

    /// Whether what was typed holds more than the words of the command: a subject, a file.
    boolean isFollowedIn(List<String> typed) {
        return typed.size() > named().size();
    }

    private boolean isNamedBy(List<String> typed) {
        List<String> named = named();
        return typed.size() >= named.size() && typed.subList(0, named.size()).equals(named);
    }

    /// The line that says how the command is typed.
    String usage() {
        return DataContract.NAME
                + " "
                + words
                + (subject.isEmpty() ? "" : " " + subject)
                + " [flags]"
                + (files ? " [--] <file>..." : "");
    }

    /// What the command does, its usage, its flags, and its examples.
    String help() {
        int width =
                Math.max(
                        HELP_FLAG.length(),
                        flags.stream().mapToInt(flag -> flag.usage().length() + 4).max().orElse(0));
        StringBuilder help = new StringBuilder();
        help.append(does).append(".\n\nUSAGE\n  ").append(usage()).append("\n\nFLAGS\n");
        String row = "  %-" + width + "s   %s\n";
        for (Flag flag : flags) {
            help.append(row.formatted("    " + flag.usage(), flag.says));
        }
        help.append(row.formatted(HELP_FLAG, "Show this help"));
        help.append("\nEXAMPLES\n");
        for (String example : examples) {
            help.append("  $ ").append(DataContract.NAME).append(' ').append(example).append('\n');
        }
        return help.toString();
    }
}
