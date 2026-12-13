package dk.mathmagicians.datacontracts.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.Attributes;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/// What `docsie wrapper` writes, and `./docsiew` as a checkout runs it: the jar is in the folder of
/// the user already, so nothing is downloaded, and the Java it starts is a script that prints what
/// it was given and ends with [#CODE_OF_THE_TOOL].
class WrapperTest {

    private static final int CODE_OF_THE_TOOL = 3;

    /// The repository the two files are committed in.
    @TempDir Path repository;

    /// What stands in for the folder of the user, `~/.cache/docsiew`.
    @TempDir Path home;

    /// What stands in for the Java 25 of the machine.
    @TempDir Path java;

    private Path downloaded;

    @BeforeEach
    void theJarOfTheReleaseIsDownloadedAndAJavaIsOnTheMachine() throws IOException {
        downloaded = home.resolve("docsie-" + DataContract.version() + ".jar");
        jar(downloaded, true);
        Path launcher = Files.createDirectory(java.resolve("bin")).resolve("java");
        Files.writeString(launcher, "#!/bin/sh\necho \"$@\"\nexit " + CODE_OF_THE_TOOL + "\n");
        Files.setPosixFilePermissions(launcher, PosixFilePermissions.fromString("rwxr-xr-x"));
    }

    @Test
    void theJarThatWroteTheWrapperIsRunWithTheArgumentsAndEndsTheWrapperWithItsCode()
            throws Exception {
        Wrapper.write(repository, downloaded, nowhere());

        Run run = docsiew("lint", "--config", "examples");

        assertEquals("-jar " + downloaded + " lint --config examples\n", run.out);
        assertEquals("", run.err);
        assertEquals(CODE_OF_THE_TOOL, run.code);
    }

    @Test
    void anInstallOfSeveralJarsWritesNoSha256AndTheWrapperRunsNothingWithoutOne() throws Exception {
        Path installed = jar(repository.resolve("data-contract-cli.jar"), false);
        Wrapper.write(repository, installed, nowhere());

        Run run = docsiew("lint");

        assertTrue(properties().endsWith("\nsha256=\n"), properties());
        assertEquals(DataContract.REFUSED, run.code);
        assertEquals("", run.out);
        assertTrue(run.err.startsWith("docsiew: "), run.err);
        assertTrue(run.err.contains("names no SHA-256"), run.err);
        assertTrue(Files.notExists(downloaded));
    }

    @Test
    void aJarThatIsNotTheOneThePropertiesNameIsNeverRun() throws Exception {
        Wrapper.write(repository, downloaded, nowhere());
        Files.write(downloaded, new byte[] {0});

        Run run = docsiew("lint");

        assertEquals(DataContract.REFUSED, run.code);
        assertEquals("", run.out);
        assertTrue(run.err.contains("has the SHA-256"), run.err);
        assertTrue(Files.notExists(downloaded));
    }

    @Test
    void withoutItsPropertiesTheWrapperSaysWhatWritesThem() throws Exception {
        Wrapper.write(repository, downloaded, nowhere());
        Files.delete(repository.resolve("docsiew.properties"));

        Run run = docsiew("lint");

        assertEquals(DataContract.REFUSED, run.code);
        assertTrue(run.err.contains("docsie wrapper writes it"), run.err);
    }

    private String properties() throws IOException {
        return Files.readString(repository.resolve("docsiew.properties"));
    }

    /// A jar at the path: the one jar of a release, which `java -jar` runs, or a jar of an install.
    private static Path jar(Path path, boolean runnable) throws IOException {
        Manifest manifest = new Manifest();
        manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
        if (runnable) {
            manifest.getMainAttributes()
                    .put(Attributes.Name.MAIN_CLASS, DataContract.class.getName());
        }
        try (OutputStream file = Files.newOutputStream(path)) {
            new JarOutputStream(file, manifest).close();
        }
        return path;
    }

    private static PrintStream nowhere() {
        return new PrintStream(OutputStream.nullOutputStream());
    }

    /// What `./docsiew` printed, said, and ended with.
    private record Run(String out, String err, int code) {}

    private Run docsiew(String... arguments) throws IOException, InterruptedException {
        List<String> line = new ArrayList<>(List.of(repository.resolve("docsiew").toString()));
        line.addAll(List.of(arguments));
        Path out = repository.resolve("out");
        Path err = repository.resolve("err");
        ProcessBuilder script = new ProcessBuilder(line).redirectOutput(out.toFile());
        script.redirectError(err.toFile());
        script.environment().put("DOCSIEW_HOME", home.toString());
        script.environment().put("JAVA_HOME", java.toString());
        int code = script.start().waitFor();
        return new Run(Files.readString(out), Files.readString(err), code);
    }
}
