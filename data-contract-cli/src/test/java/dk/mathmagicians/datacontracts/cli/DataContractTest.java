package dk.mathmagicians.datacontracts.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

/// The command line as a user runs it: what it prints, where, and the code it ends with.
class DataContractTest {

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();
    private final DataContract tool = tool(false);

    /// The folder the commands run in.
    @TempDir static Path folder;

    private DataContract tool(boolean onATerminal) {
        return new DataContract(
                new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8),
                onATerminal,
                folder);
    }

    @Test
    void helloPrintsTheGnomeWhoSaysHerNameAndWhatSheDoes() {
        int code = tool.run("hello");

        assertEquals(DataContract.OK, code);
        assertEquals(DataContract.logo(), printed(out));
        assertTrue(
                printed(out)
                        .contains(
                                "Hello, I am Docsie Gnomenclature, the gnome who makes your data"
                                        + " contract dreams"),
                printed(out));
        assertEquals("", printed(err));
    }

    @Test
    void theHelpOnATerminalOpensWithTheGnomeThenTheVersionAndTheUsage() {
        int code = tool(true).run("help");

        assertEquals(DataContract.OK, code);
        assertTrue(
                printed(out).startsWith(DataContract.logo() + "docsie " + DataContract.version()),
                printed(out));
        assertTrue(printed(out).contains(DataContract.USAGE), printed(out));
    }

    @Test
    void theHelpThatIsPipedHoldsNoGnome() {
        tool.run("help");

        assertTrue(!printed(out).contains("Docsie Gnomenclature"), printed(out));
    }

    @ParameterizedTest
    @ValueSource(strings = {"help", "--help", "-h"})
    void theHelpPrintsTheVersionTheUsageAndEveryCommand(String spelling) {
        int code = tool.run(spelling);

        assertEquals(DataContract.OK, code);
        assertTrue(printed(out).startsWith("docsie " + DataContract.version()), printed(out));
        assertTrue(printed(out).contains(DataContract.USAGE), printed(out));
        for (Command command : Command.values()) {
            assertTrue(printed(out).contains("  " + command.words + ":"), printed(out));
        }
        assertEquals("", printed(err));
    }

    @Test
    void noCommandPrintsTheHelp() {
        int code = tool.run();
        String none = printed(out);
        out.reset();
        tool.run("help");

        assertEquals(DataContract.OK, code);
        assertEquals(printed(out), none);
    }

    @ParameterizedTest
    @ValueSource(strings = {"--version", "version"})
    void versionPrintsTheNameTheVersionAndTheCommitOfTheBuild(String spelling) {
        int code = tool.run(spelling);

        assertEquals(DataContract.OK, code);
        String version = "\\d+\\.\\d+\\.\\d+(-SNAPSHOT)?";
        String commit = "([0-9a-f]{40}|unknown)";
        assertTrue(printed(out).matches("docsie " + version + " " + commit + "\\R"), printed(out));
    }

    @Test
    void wrapperWritesTheScriptThatRunsAndThePropertiesThatNameTheVersion() throws IOException {
        int code = tool.run("wrapper");

        assertEquals(DataContract.OK, code);
        assertEquals("docsiew\ndocsiew.properties\n", printed(out));
        assertTrue(Files.isExecutable(folder.resolve("docsiew")));
        assertTrue(
                Files.readString(folder.resolve("docsiew.properties"))
                        .contains("\nversion=" + DataContract.version() + "\n"));
        assertEquals("", printed(err));
    }

    @Test
    void wrapperTakesNoArgument() {
        int code = tool.run("wrapper", "here");

        assertEquals(DataContract.UNKNOWN, code);
        assertTrue(printed(err).startsWith("docsie: wrapper takes no argument"), printed(err));
        assertTrue(printed(err).contains(Command.WRAPPER.usage()), printed(err));
        assertEquals("", printed(out));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {"help example generate", "example generate --help", "example generate -h"})
    void theHelpOfACommandSaysItsUsageItsFlagsAndAnExampleAndRunsNothing(String line) {
        int code = tool.run(line.split(" "));

        assertEquals(DataContract.OK, code);
        assertTrue(printed(out).contains("docsie example generate <entity> [flags]"), printed(out));
        assertTrue(printed(out).contains("--rejects <rule>"), printed(out));
        assertTrue(printed(out).contains("$ docsie example generate booking"), printed(out));
        assertEquals("", printed(err));
    }

    @Test
    void theFirstWordOfSeveralCommandsListsThem() {
        int code = tool.run("example");

        assertEquals(DataContract.OK, code);
        for (Command command :
                new Command[] {
                    Command.EXAMPLE_LIST, Command.EXAMPLE_CHECK, Command.EXAMPLE_GENERATE
                }) {
            assertTrue(printed(out).contains(command.usage()), printed(out));
        }
        assertEquals("", printed(err));
    }

    @ParameterizedTest
    @EnumSource(value = Command.class, mode = EnumSource.Mode.EXCLUDE, names = "WRAPPER")
    void aCommandThatIsNotBuiltYetSaysSoAndEndsRed(Command command) {
        int code = tool.run(command.words.split(" "));

        assertEquals(DataContract.REFUSED, code);
        assertEquals("docsie: `docsie " + command.words + "` is not built yet\n", printed(err));
        assertEquals("", printed(out));
    }

    @ParameterizedTest
    @ValueSource(strings = {"fly", "example fly"})
    void aCommandTheToolDoesNotKnowPrintsTheUsageAsAnErrorAndEndsWithTwo(String line) {
        int code = tool.run(line.split(" "));

        assertEquals(DataContract.UNKNOWN, code);
        assertTrue(printed(err).startsWith("docsie: '" + line + "' is no command"), printed(err));
        assertTrue(printed(err).contains(DataContract.USAGE), printed(err));
        assertEquals("", printed(out));
    }

    @Test
    void aFlagTheToolDoesNotKnowEndsWithTwo() {
        int code = tool.run("lint", "--fly");

        assertEquals(DataContract.UNKNOWN, code);
        assertTrue(printed(err).startsWith("docsie: unknown flag: --fly"), printed(err));
        assertEquals("", printed(out));
    }

    @Test
    void aFlagOfAnotherCommandEndsWithTwoAndSaysTheUsageOfTheCommand() {
        int code = tool.run("lint", "--major", "2");

        assertEquals(DataContract.UNKNOWN, code);
        assertTrue(printed(err).startsWith("docsie: lint takes no flag --major"), printed(err));
        assertTrue(printed(err).contains(Command.LINT.usage()), printed(err));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {"example generate booking --major 1", "example generate --major=1 booking"})
    void aFlagWithAValueIsNoWordOfTheCommand(String line) {
        int code = tool.run(line.split(" "));

        // the flag is read and the command is found: it is refused as one that is not built
        assertEquals(DataContract.REFUSED, code);
        assertTrue(printed(err).contains("is not built yet"), printed(err));
    }

    @Test
    void aFlagWithoutItsValueIsRefusedWithWhatItTakes() {
        int code = tool.run("example", "generate", "booking", "--major");

        assertEquals(DataContract.REFUSED, code);
        assertEquals("docsie: --major takes a value: --major <n>\n", printed(err));
    }

    @ParameterizedTest
    @ValueSource(strings = {"validate booking -- --help", "validate booking -"})
    void afterTwoDashesAWordIsAFileAndOneDashIsThePipe(String line) {
        int code = tool.run(line.split(" "));

        // neither the help nor an unknown flag: the command is found
        assertEquals(DataContract.REFUSED, code);
        assertTrue(printed(err).contains("is not built yet"), printed(err));
        assertEquals("", printed(out));
    }

    private static String printed(ByteArrayOutputStream stream) {
        return stream.toString(StandardCharsets.UTF_8);
    }
}
