package dk.mathmagicians.datacontracts.cli;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/// What a user typed after the name of the tool.
///
/// @param words the words of the command and what follows them, an entity and files, in the order
///   given; after `--` every word is one of them, and `-` alone, the pipe, always is
/// @param flags the flags that take a value, each with its values in the order given
/// @param help whether `--help` or `-h` is among them
/// @param version whether `--version` is among them
record Arguments(List<String> words, Map<Flag, List<String>> flags, boolean help, boolean version) {

    private static final String END_OF_FLAGS = "--";
    private static final String PIPE = "-";

    /// @throws Refused for a flag the tool does not know, and for a flag without its value
    static Arguments of(String... typed) {
        List<String> words = new ArrayList<>();
        Map<Flag, List<String>> flags = new EnumMap<>(Flag.class);
        boolean help = false;
        boolean version = false;
        boolean flagsEnded = false;
        for (int at = 0; at < typed.length; at++) {
            String word = typed[at];
            if (flagsEnded || !word.startsWith("-") || word.equals(PIPE)) {
                words.add(word);
            } else if (word.equals(END_OF_FLAGS)) {
                flagsEnded = true;
            } else if (word.equals("--help") || word.equals("-h")) {
                help = true;
            } else if (word.equals("--version")) {
                version = true;
            } else {
                // --major 2 and --major=2 say the same
                int equals = word.indexOf('=');
                String spelling = equals < 0 ? word : word.substring(0, equals);
                Flag flag =
                        Flag.of(spelling)
                                .orElseThrow(() -> Refused.unknown("unknown flag: " + spelling));
                if (equals < 0 && at + 1 == typed.length) {
                    throw new Refused(flag.spelling + " takes a value: " + flag.usage());
                }
                flags.computeIfAbsent(flag, first -> new ArrayList<>())
                        .add(equals < 0 ? typed[++at] : word.substring(equals + 1));
            }
        }
        return new Arguments(List.copyOf(words), flags, help, version);
    }
}
