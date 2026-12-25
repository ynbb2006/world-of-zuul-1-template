package cn.edu.whut.sept.zuul;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 从控制台入口检查一局游戏，确保重构前后玩家看到的结果一致。 */
@Isolated
class GameTest {
    private static final String OUTSIDE = "You are outside the main entrance of the university.";
    private static final String LAB = "You are in a computing lab.";
    private static final String GOODBYE = "Thank you for playing.  Good bye.";

    @Test
    void canWalkThroughAllEightOriginalExits() {
        String output = play("go east", "go west", "go west", "go east",
                "go south", "go east", "go west", "go north", "quit");

        List<String> visits = output.lines()
                .map(line -> line.startsWith("> ") ? line.substring(2) : line)
                .filter(line -> line.startsWith("You are "))
                .toList();
        assertEquals(List.of(OUTSIDE, "You are in a lecture theater.", OUTSIDE,
                "You are in the campus pub.", OUTSIDE, LAB,
                "You are in the computing admin office.", LAB, OUTSIDE), visits);
    }

    @Test
    void blockedDirectionLeavesPlayerAtEntrance() {
        String output = play("go north", "go south", "quit");

        assertTrue(output.contains("There is no door!\n> " + LAB));
    }

    @Test
    void goWithoutDirectionAsksForOneAndKeepsPlaying() {
        String output = play("go", "go south", "quit");

        assertTrue(output.contains("Go where?\n> " + LAB));
    }

    @Test
    void blankAndUnknownCommandsDoNotEndGame() {
        String output = play("   ", "dance", "quit");

        assertEquals(2, output.lines().filter("> I don't know what you mean..."::equals).count());
        assertTrue(output.endsWith(GOODBYE + "\n"));
    }

    @Test
    void helpListsAvailableCommandsInOrder() {
        String output = play("help", "quit");

        assertTrue(output.contains("Your command words are:\ngo  quit  help  look  back  \n"));
        assertTrue(output.contains("Type 'back' to retrace your steps, one room at a time."));
        assertTrue(output.contains("Go west from the computing lab to try the teleport room."));
        assertTrue(output.contains("Type 'look' to see the room, its exits and any items."));
    }

    @ParameterizedTest
    @CsvSource({
        "go, go <direction>, move through an exit",
        "quit, quit, end the game",
        "help, help <command>, show how to use one command",
        "look, look, see the room",
        "back, back, retrace your steps"
    })
    void helpForOneCommandOnlyPrintsItsUsage(String word, String syntax, String purpose) {
        String output = play("help " + word, "quit");

        assertTrue(output.contains("> Type '" + syntax + "' to " + purpose));
        assertFalse(output.contains("Your command words are:"));
        assertTrue(output.endsWith(GOODBYE + "\n"));
    }

    @Test
    void askingForHelpDoesNotMoveOrConsumeHistory() {
        String output = play("go south", "help back", "help dance", "look", "back", "back", "quit");

        assertTrue(output.contains("No help for 'dance'. Type 'help' to list commands.\n> " + LAB));
        assertTrue(output.contains("\n> " + OUTSIDE + "\nExits:"));
        assertTrue(output.contains("There is no previous room.\n> " + GOODBYE));
    }

    @Test
    void lookShowsBothLabItemsWithTheirWeightsAndDescriptions() {
        String output = play("go south", "look", "quit");

        assertTrue(output.contains("> " + LAB + "\nExits: "));
        assertTrue(output.contains("Items:\n  USB drive (15 g) - The label reads 'Zuul'.\n"
                + "  Lab notebook (320 g) - The admin office is east of the lab.\n> " + GOODBYE));
        assertFalse(output.contains("Campus map"));
    }

    @Test
    void lookInEmptyOfficeShowsExitAndNoItems() {
        String output = play("go south", "go east", "look", "quit");

        assertTrue(output.contains("> You are in the computing admin office.\n"
                + "Exits: west\nThere are no items here.\n> " + GOODBYE));
        assertFalse(output.contains("USB drive"));
    }

    @Test
    void repeatedLookKeepsPlayerAtEntrance() {
        // 按提示符分开每条命令的输出，第一段是开场白。
        String[] turns = play("look", "look", "go south", "quit").split("> ");

        assertTrue(turns[1].startsWith(OUTSIDE + "\nExits: "));
        assertTrue(turns[1].contains("Campus map (40 g)"));
        assertEquals(turns[1], turns[2]);
        assertTrue(turns[3].startsWith(LAB + "\nExits: "));
    }

    @Test
    void returningToLabShowsTheSameItems() {
        String[] turns = play("go south", "look", "go east", "look",
                "go west", "look", "quit").split("> ");

        assertTrue(turns[2].contains("USB drive (15 g)"));
        assertTrue(turns[4].contains("There are no items here."));
        assertEquals(turns[2], turns[6]);
    }

    @Test
    void lookWithArgumentGivesUsageAndDoesNotMove() {
        String output = play("look east", "go south", "quit");

        assertTrue(output.contains("Type 'look' without any arguments.\n> " + LAB));
        assertFalse(output.contains("Items:"));
    }

    @Test
    void quitWithArgumentDoesNotExit() {
        String output = play("quit now", "go south", "quit");

        assertTrue(output.contains("Quit what?\n> " + LAB));
        assertTrue(output.endsWith(GOODBYE + "\n"));
    }

    @Test
    void quitStopsBeforeReadingNextCommand() {
        String output = play("quit", "go south");

        assertFalse(output.contains(LAB));
        assertTrue(output.endsWith(GOODBYE + "\n"));
    }

    /** 临时替换控制台输入和输出，结束后恢复，避免影响其他测试。 */
    private String play(String... commands) {
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream transcript = new ByteArrayOutputStream();
        String input = String.join("\n", commands) + "\n";
        try (PrintStream output = new PrintStream(transcript, true, UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(UTF_8)));
            System.setOut(output);
            Main.main(new String[0]);
        } finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }
        return transcript.toString(UTF_8).replace("\r\n", "\n");
    }
}
