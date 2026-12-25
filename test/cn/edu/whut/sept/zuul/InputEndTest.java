package cn.edu.whut.sept.zuul;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** 用有限长度的输入流区分空行、输入结束和主动退出。 */
class InputEndTest {
    private static final String GOODBYE = "Thank you for playing.  Good bye.";
    private static final String UNKNOWN = "I don't know what you mean...";
    private static final String LAB = "You are in a computing lab.";

    @Test
    void parserDistinguishesBlankLineFromEndOfInput() {
        try (PrintStream output = new PrintStream(new ByteArrayOutputStream())) {
            Parser parser = new Parser(new CommandWords(), input("\n"), output);

            assertTrue(parser.getCommand().isUnknown());
            assertNull(parser.getCommand());
        }
    }

    @Test
    void emptyInputFinishesWithoutAnUnknownCommand() {
        String output = play("");

        assertFalse(output.contains(UNKNOWN));
        assertTrue(output.contains("You are outside the main entrance of the university."));
    }

    @ParameterizedTest
    @ValueSource(strings = {"go south\n", "go south"})
    void lastCommandRunsOnceWithOrWithoutTrailingNewline(String commands) {
        String output = play(commands);

        assertEquals(1, output.lines().filter(line -> line.endsWith(LAB)).count());
        assertFalse(output.contains(UNKNOWN));
    }

    @Test
    void oneBlankLineStillProducesOneUnknownCommand() {
        String output = play("\n");

        assertEquals(1, output.lines().filter(line -> line.endsWith(UNKNOWN)).count());
    }

    @Test
    void blankLineKeepsPlayingAndQuitStopsBeforeTheNextMove() {
        String output = play("\nquit\ngo south\n");

        assertTrue(output.contains(UNKNOWN + "\n> " + GOODBYE));
        assertFalse(output.contains(LAB));
    }

    /** 每个样例都从校门外开始，原样传入全部字节，不自动追加换行或 quit。 */
    private String play(String commands) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream output = new PrintStream(buffer, true, UTF_8)) {
            new Game(Campus.create(), new CommandWords(), input(commands), output).play();
        }
        String transcript = buffer.toString(UTF_8).replace("\r\n", "\n");
        assertTrue(transcript.endsWith(GOODBYE + "\n"));
        assertEquals(1, transcript.lines().filter(line -> line.endsWith(GOODBYE)).count());
        return transcript;
    }

    private ByteArrayInputStream input(String commands) {
        return new ByteArrayInputStream(commands.getBytes(UTF_8));
    }
}
