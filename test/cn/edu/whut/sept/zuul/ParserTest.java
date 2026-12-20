package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 直接解析一行文字，检查命令词和参数的边界情况。 */
class ParserTest {
    private final Parser parser = new Parser();

    @Test
    void blankLineHasNeitherCommandNorArgument() {
        Command command = parser.parse(" \t ");

        assertTrue(command.isUnknown());
        assertFalse(command.hasSecondWord());
    }

    @Test
    void missingDirectionStillLeavesAValidGoCommand() {
        Command command = parser.parse("go");

        assertFalse(command.isUnknown());
        assertEquals("go", command.getCommandWord());
        assertNull(command.getSecondWord());
    }

    @Test
    void onlyFirstTwoWordsCount() {
        Command command = parser.parse("  go\t  east  please ");

        assertEquals("go", command.getCommandWord());
        assertEquals("east", command.getSecondWord());
    }

    @Test
    void unknownCommandKeepsItsArgument() {
        Command command = parser.parse("dance north");

        assertTrue(command.isUnknown());
        assertEquals("north", command.getSecondWord());
    }

    @Test
    void commandWordsAreCaseSensitive() {
        assertTrue(parser.parse("GO east").isUnknown());
        assertFalse(parser.parse("go east").isUnknown());
    }
}
