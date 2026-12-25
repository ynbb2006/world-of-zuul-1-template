package cn.edu.whut.sept.zuul;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/** 检查命令表、帮助列表和实际执行结果是否一致。 */
class CommandWordsTest {
    @Test
    void registeringOneCommandUpdatesHelpAndDispatch() {
        CommandWords commands = new CommandWords();
        List<String> marks = new ArrayList<>();
        commands.register("mark", "Mark a place.", (game, command) -> {
            marks.add(command.getSecondWord());
            return false;
        });

        String output = play(new Room("at the gate"), commands, "help\nmark gate\nquit\n");

        assertTrue(output.contains("go  quit  help  look  back  mark  "));
        assertEquals(List.of("gate"), marks);
        assertFalse(new CommandWords().isCommand("mark"));
    }

    @Test
    void duplicateRegistrationKeepsOriginalHandler() {
        CommandWords commands = new CommandWords();
        CommandWords.Handler original = commands.find("go");
        String originalUsage = commands.usageFor("go");

        assertThrows(IllegalArgumentException.class, () -> commands.register("go", "End the game.", Game::quit));
        assertSame(original, commands.find("go"));
        assertEquals(originalUsage, commands.usageFor("go"));
    }

    @Test
    void registeredUsageAppearsInBothKindsOfHelp() {
        CommandWords commands = new CommandWords();
        List<String> marks = new ArrayList<>();
        commands.register("mark", "Mark a place.", (game, command) -> marks.add("called"));

        String output = play(new Room("at the gate"), commands, "help\nhelp mark\nquit\n");

        assertTrue(output.contains("\nMark a place.\n"));
        assertTrue(output.contains("\n> Mark a place.\n> Thank you for playing."));
        assertTrue(marks.isEmpty());
    }

    @Test
    void missingUsageLeavesTheCommandUnregistered() {
        CommandWords commands = new CommandWords();

        assertThrows(IllegalArgumentException.class, () -> commands.register("mark", "  ", Game::quit));
        assertThrows(IllegalArgumentException.class, () -> commands.register("mark", null, Game::quit));
        assertFalse(commands.isCommand("mark"));
    }

    @Test
    void invalidCommandWordsAreRejected() {
        CommandWords commands = new CommandWords();

        assertThrows(IllegalArgumentException.class, () -> commands.register("", "Stop.", Game::quit));
        assertThrows(IllegalArgumentException.class, () -> commands.register("go home", "Stop.", Game::quit));
    }

    @Test
    void goFollowsOnlyTheExitsOfTheSuppliedMap() {
        Room gate = new Room("at the gate");
        gate.setExit("north", new Room("in the garden"));

        String output = play(gate, new CommandWords(), "go north\ngo south\nquit\n");

        assertTrue(output.contains("You are in the garden.\nExits:\n> There is no door!"));
    }

    /** 用一张小地图运行一段输入，不占用实际控制台。 */
    private String play(Room start, CommandWords commands, String input) {
        ByteArrayOutputStream transcript = new ByteArrayOutputStream();
        try (PrintStream output = new PrintStream(transcript, true, UTF_8)) {
            Game game = new Game(start, commands, new ByteArrayInputStream(input.getBytes(UTF_8)), output);
            game.play();
        }
        return transcript.toString(UTF_8).replace("\r\n", "\n");
    }
}
