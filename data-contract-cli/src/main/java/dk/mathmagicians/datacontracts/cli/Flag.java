package dk.mathmagicians.datacontracts.cli;

import java.util.Arrays;
import java.util.Optional;

/// A flag that takes a value: how it is spelled, what its value is, and what it says to a command.
enum Flag {
    CONFIG(
            "--config",
            "<folder>",
            "The folder that holds data-contracts/; the folder the command runs in without it"),
    MAJOR("--major", "<n>", "The major version; the highest without it"),
    REJECTS("--rejects", "<rule>", "The domain rule that refuses the message"),
    WITH("--with", "<field>=<value>", "The field, by its path, holds the value; once per field"),
    WITHOUT("--without", "<field>", "The field, by its path, holds nothing; once per field"),
    TO("--to", "<n>", "The major version the message is carried to");

    final String spelling;
    final String value;
    final String says;

    Flag(String spelling, String value, String says) {
        this.spelling = spelling;
        this.value = value;
        this.says = says;
    }

    /// The flag with its value, as a usage shows it: `--major <n>`.
    String usage() {
        return spelling + " " + value;
    }

    static Optional<Flag> of(String spelling) {
        return Arrays.stream(values()).filter(flag -> flag.spelling.equals(spelling)).findFirst();
    }
}
