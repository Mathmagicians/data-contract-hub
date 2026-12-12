package dk.mathmagicians.datacontracts.cli;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Properties;

/// The command line `docsie`: it reads the command, prints what the command gives to standard
/// output and what it has to say to standard error, and ends with [#OK], with [#REFUSED] for a
/// command that does not do what it was asked, or with [#UNKNOWN] for a command or a flag it does
/// not know.
public final class DataContract {

    static final String NAME = "docsie";
    static final int OK = 0;
    static final int REFUSED = 1;
    static final int UNKNOWN = 2;

    static final String USAGE = NAME + " <command> <subcommand> [flags] [--] [<file>...]";

    private static final String ABOUT =
            """

            Write a data contract and prove it before anything is registered: lint its files,
            generate the examples its rules are proven on, valid test data among them, and play a
            message through it, with no service started and no registry called.
            """;

    private static final String FLAGS_AND_MORE =
            """

            FLAGS
              -h, --help      Show help for a command
                  --version   Show the version of the tool

            EXAMPLES
              $ docsie lint
              $ docsie example generate booking
              $ docsie example generate booking | docsie validate booking -

            LEARN MORE
              Use `docsie <command> --help` for more about a command.
              What a command gives goes to standard output, what it has to say to standard error.
              It ends with 0, with 1 when it does not do what it was asked, and with 2 for a
              command or a flag it does not know.
            """;

    private final PrintStream out;
    private final PrintStream err;
    private final boolean onATerminal;

    /// `onATerminal` says a person reads the output: the help opens with the logo. Piped, it holds
    /// what the tool is for as text only.
    DataContract(PrintStream out, PrintStream err, boolean onATerminal) {
        this.out = out;
        this.err = err;
        this.onATerminal = onATerminal;
    }

    public static void main(String[] args) {
        boolean onATerminal = System.console() != null && System.console().isTerminal();
        System.exit(new DataContract(System.out, System.err, onATerminal).run(args));
    }

    /// Runs one command, the help when none is named, and gives the code the process ends with.
    int run(String... typed) {
        try {
            return run(Arguments.of(typed));
        } catch (Refused refused) {
            err.println(NAME + ": " + refused.getMessage());
            return refused.code;
        }
    }

    private int run(Arguments arguments) {
        boolean help = arguments.help();
        List<String> words = arguments.words();
        if (!words.isEmpty() && words.getFirst().equals("help")) {
            help = true;
            words = words.subList(1, words.size());
        }
        if (arguments.version() || words.equals(List.of("version"))) {
            out.println(NAME + " " + version());
            return OK;
        }
        if (words.equals(List.of("hello"))) {
            out.print(logo());
            return OK;
        }
        if (words.isEmpty()) {
            out.print(help());
            return OK;
        }
        Command command = Command.of(words).orElse(null);
        if (command == null) {
            List<Command> group = Command.startingWith(words.getFirst());
            if (words.size() > 1 || group.isEmpty()) {
                throw Refused.unknown(
                        "'%s' is no command of %s\nusage: %s"
                                .formatted(String.join(" ", words), NAME, USAGE));
            }
            group.forEach(each -> out.println(each.usage()));
            return OK;
        }
        for (Flag flag : arguments.flags().keySet()) {
            if (!command.flags.contains(flag)) {
                throw Refused.unknown(
                        "%s takes no flag %s\nusage: %s"
                                .formatted(command.words, flag.spelling, command.usage()));
            }
        }
        if (help) {
            out.print(command.help());
            return OK;
        }
        throw Refused.notYet(command);
    }

    /// The help of the tool: its version, what it is for, and its commands, a line each.
    private String help() {
        StringBuilder help = new StringBuilder();
        if (onATerminal) {
            help.append(logo());
        }
        help.append(NAME).append(' ').append(version()).append('\n');
        if (!onATerminal) {
            help.append(ABOUT);
        }
        help.append("\nUSAGE\n  ").append(USAGE).append("\n\nCOMMANDS\n");
        for (Command command : Command.values()) {
            help.append(listed(command.words, command.does));
        }
        help.append(listed("hello", "The gnome of the tool says who she is"));
        help.append(listed("help", "Help about a command"));
        help.append(listed("version", "The version of the tool"));
        return help.append(FLAGS_AND_MORE).toString();
    }

    private static String listed(String words, String does) {
        return "  %-19s%s\n".formatted(words + ":", does);
    }

    /// The logo, the one `make help` prints: the gnome, and what she says the tool is for.
    static String logo() {
        try (InputStream logo = resource("logo.txt")) {
            return new String(logo.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// The version of the build, which Gradle writes into `build.properties`.
    static String version() {
        Properties build = new Properties();
        try (InputStream properties = resource("build.properties")) {
            build.load(properties);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return build.getProperty("version");
    }

    /// A file the tool brings, beside its classes.
    private static InputStream resource(String name) {
        InputStream resource = DataContract.class.getResourceAsStream(name);
        if (resource == null) {
            throw new IllegalStateException(name + " is not in the tool");
        }
        return resource;
    }
}
