package dk.mathmagicians.datacontracts.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/// What a user typed, read into the words of the command, its files, and its flags.
class ArgumentsTest {

    @Test
    void aFlagGivenMoreThanOnceHoldsEveryValueInTheOrderGiven() {
        Arguments arguments =
                Arguments.of(
                        "example",
                        "generate",
                        "booking",
                        "--with",
                        "totalDimensions.height=0",
                        "--with=incoterms=FAS");

        assertEquals(List.of("example", "generate", "booking"), arguments.words());
        assertEquals(
                Map.of(Flag.WITH, List.of("totalDimensions.height=0", "incoterms=FAS")),
                arguments.flags());
    }

    @Test
    void afterTwoDashesNothingIsAFlag() {
        Arguments arguments = Arguments.of("validate", "booking", "--", "--major", "-h");

        assertEquals(List.of("validate", "booking", "--major", "-h"), arguments.words());
        assertTrue(arguments.flags().isEmpty());
        assertTrue(!arguments.help());
    }
}
