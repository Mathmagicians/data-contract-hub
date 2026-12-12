package dk.mathmagicians.datacontracts.cli;

/// A command does not do what it was asked: the message says why, and the command ends with the
/// code, [DataContract#REFUSED], or [DataContract#UNKNOWN] for a command or a flag the tool does
/// not know.
final class Refused extends RuntimeException {

    final int code;

    Refused(String message) {
        this(message, DataContract.REFUSED);
    }

    private Refused(String message, int code) {
        super(message);
        this.code = code;
    }

    /// The refusal of a command or a flag the tool does not know.
    static Refused unknown(String message) {
        return new Refused(message, DataContract.UNKNOWN);
    }

    /// The refusal of a command the tool names and does not do yet.
    static Refused notYet(Command command) {
        return new Refused("`" + DataContract.NAME + " " + command.words + "` is not built yet");
    }
}
