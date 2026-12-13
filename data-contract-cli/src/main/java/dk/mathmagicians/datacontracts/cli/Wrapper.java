package dk.mathmagicians.datacontracts.cli;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import java.util.jar.Manifest;

/// `docsie wrapper`: the tool in a repository, without an install. It writes `docsiew`, a script
/// that downloads the jar of one version of the tool once and runs it, and `docsiew.properties`,
/// which names that version. Both are committed, so a checkout runs the tool with `./docsiew`.
final class Wrapper {

    private static final String SCRIPT = "docsiew";
    private static final String PROPERTIES = "docsiew.properties";
    private static final String RUNS = "rwxr-xr-x";
    private static final String VERSIONED =
            """
            # The version of docsie ./docsiew runs, and the SHA-256 of its jar on the release. Without the SHA-256,
            # ./docsiew runs nothing, and says the one of the jar it downloaded. docsie wrapper writes this file.
            version=%s
            sha256=%s
            """;

    private Wrapper() {}

    /// Writes the script and its properties into the folder, for the jar the tool runs from, and
    /// prints the two files.
    static void write(Path folder, PrintStream out) {
        try {
            write(folder, whereTheToolRunsFrom(), out);
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Path whereTheToolRunsFrom() throws URISyntaxException {
        return Path.of(Wrapper.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    }

    /// Writes the script and its properties into the folder, and prints the two files.
    ///
    /// @param runsFrom where the classes of the tool are: the jar of a release, a jar of an
    ///   install, or a folder of a build
    static void write(Path folder, Path runsFrom, PrintStream out) {
        Path script = folder.resolve(SCRIPT);
        try (InputStream brought = DataContract.resource(SCRIPT)) {
            Files.write(script, brought.readAllBytes());
            try {
                Files.setPosixFilePermissions(script, PosixFilePermissions.fromString(RUNS));
            } catch (UnsupportedOperationException e) {
                // Windows knows no such right: the script is run by the sh of git there
            }
            Files.writeString(
                    folder.resolve(PROPERTIES),
                    VERSIONED.formatted(DataContract.version(), sha256OfTheJar(runsFrom)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        out.println(SCRIPT);
        out.println(PROPERTIES);
    }

    /// The SHA-256 of the jar, where it is the jar of the release: the one `java -jar` runs, which
    /// names its main class. Empty for a jar of an install and for a folder of a build, which are
    /// not what `./docsiew` downloads.
    private static String sha256OfTheJar(Path runsFrom) throws IOException {
        if (!Files.isRegularFile(runsFrom)) {
            return "";
        }
        try (JarFile jar = new JarFile(runsFrom.toFile())) {
            Manifest manifest = jar.getManifest();
            if (manifest == null
                    || manifest.getMainAttributes().getValue(Attributes.Name.MAIN_CLASS) == null) {
                return "";
            }
        }
        try {
            return HexFormat.of()
                    .formatHex(
                            MessageDigest.getInstance("SHA-256")
                                    .digest(Files.readAllBytes(runsFrom)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
