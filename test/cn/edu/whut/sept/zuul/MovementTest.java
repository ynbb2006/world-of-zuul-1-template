package cn.edu.whut.sept.zuul;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Iterator;
import java.util.List;

import org.junit.jupiter.api.Test;

/** 从每条命令的回显检查返回路线，不读取游戏内部的历史栈。 */
class MovementTest {
    private static final String NO_HISTORY = "There is no previous room.";

    @Test
    void backAtStartLeavesPlayerAtTheGate() {
        Room gate = Campus.create();
        String[] turns = play(gate, "back", "look", "go south");

        assertEquals(NO_HISTORY, turns[1]);
        assertTrue(turns[2].startsWith(gate.getLongDescription()));
        assertEquals(gate.getExit("south").getLongDescription(), turns[3]);
    }

    @Test
    void twoBacksRetraceTheRouteFromOfficeToGate() {
        Room gate = Campus.create();
        Room lab = gate.getExit("south");
        String[] turns = play(gate, "go south", "go east", "back", "back", "back");

        assertEquals(lab.getExit("east").getLongDescription(), turns[2]);
        assertEquals(lab.getLongDescription(), turns[3]);
        assertEquals(gate.getLongDescription(), turns[4]);
        assertEquals(NO_HISTORY, turns[5]);
    }

    @Test
    void failedMovesAndOtherCommandsDoNotAddSteps() {
        Room gate = Campus.create();
        String[] turns = play(gate, "go south", "go", "go down", "look", "help", "dance", "back", "back");

        assertEquals("Go where?", turns[2]);
        assertEquals("There is no door!", turns[3]);
        assertEquals(gate.getLongDescription(), turns[7]);
        assertEquals(NO_HISTORY, turns[8]);
    }

    @Test
    void invalidBackDoesNotConsumeAStep() {
        Room gate = Campus.create();
        String[] turns = play(gate, "go east", "back north", "look", "back");

        assertEquals("Type 'back' without any arguments.", turns[2]);
        assertTrue(turns[3].startsWith(gate.getExit("east").getLongDescription()));
        assertEquals(gate.getLongDescription(), turns[4]);
    }

    @Test
    void walkingBackThroughAnExitStillCountsAsAMove() {
        Room gate = Campus.create();
        String[] turns = play(gate, "go east", "go west", "back", "back", "back");

        assertEquals(gate.getExit("east").getLongDescription(), turns[3]);
        assertEquals(gate.getLongDescription(), turns[4]);
        assertEquals(NO_HISTORY, turns[5]);
    }

    @Test
    void newRouteAfterBackDoesNotRestoreTheDiscardedStep() {
        Room start = new Room("at the gate");
        start.setExit("east", new Room("in a hall"));
        start.setExit("west", new Room("in a garden"));
        String[] turns = play(start, "go east", "back", "go west", "back", "back");

        assertEquals(start.getLongDescription(), turns[2]);
        assertEquals(start.getExit("west").getLongDescription(), turns[3]);
        assertEquals(start.getLongDescription(), turns[4]);
        assertEquals(NO_HISTORY, turns[5]);
    }

    @Test
    void teleportAndLookUseOneHistoryEntry() {
        Room gate = Campus.create(count -> 2);
        Room lab = gate.getExit("south");
        Room pub = gate.getExit("west");
        String[] turns = play(gate, "go south", "go west", "look", "back", "look", "back", "back");

        assertTrue(turns[2].startsWith("You enter the teleport room."));
        assertTrue(turns[2].endsWith(pub.getLongDescription()));
        assertTrue(turns[3].contains("Coffee mug (280 g)"));
        assertEquals(lab.getLongDescription(), turns[4]);
        assertTrue(turns[5].contains("USB drive (15 g)"));
        assertEquals(gate.getLongDescription(), turns[6]);
        assertEquals(NO_HISTORY, turns[7]);
    }

    @Test
    void landingAtTheGateDoesNotClearHistory() {
        Room gate = Campus.create(count -> 0);
        String[] turns = play(gate, "go south", "go west", "go down", "back", "back");

        assertTrue(turns[2].endsWith(gate.getLongDescription()));
        assertEquals("There is no door!", turns[3]);
        assertEquals(gate.getExit("south").getLongDescription(), turns[4]);
        assertEquals(gate.getLongDescription(), turns[5]);
    }

    @Test
    void walkingAfterTeleportPreservesTheLandingRoom() {
        Room gate = Campus.create(count -> 1);
        String[] turns = play(gate, "go south", "go west", "go west", "back", "back", "back");

        assertEquals(gate.getLongDescription(), turns[3]);
        assertEquals(gate.getExit("east").getLongDescription(), turns[4]);
        assertEquals(gate.getExit("south").getLongDescription(), turns[5]);
        assertEquals(gate.getLongDescription(), turns[6]);
    }

    @Test
    void returningToLabDoesNotTriggerAnotherTeleport() {
        Iterator<Integer> choices = List.of(3, 2).iterator();
        Room gate = Campus.create(count -> choices.next());
        Room lab = gate.getExit("south");
        String[] turns = play(gate, "go south", "go west", "back", "go west", "back", "back");

        assertTrue(turns[2].endsWith(lab.getExit("east").getLongDescription()));
        assertEquals(lab.getLongDescription(), turns[3]);
        assertTrue(turns[4].endsWith(gate.getExit("west").getLongDescription()));
        assertEquals(lab.getLongDescription(), turns[5]);
        assertEquals(gate.getLongDescription(), turns[6]);
    }

    @Test
    void ordinaryMovesNeverSelectADestination() {
        Room gate = Campus.create(count -> {
            throw new AssertionError("A normal move triggered a teleport.");
        });
        String[] turns = play(gate, "go south", "look", "go east", "back", "back");

        assertEquals(gate.getExit("south").getLongDescription(), turns[4]);
        assertEquals(gate.getLongDescription(), turns[5]);
    }

    /**
     * 依次执行命令并自动退出。下标 0 对应欢迎语，下标 1 起对应每条命令的输出。
     *
     * @param start 起点
     * @param commands 退出前要执行的命令
     * @return 按输入提示符分隔的输出
     */
    private String[] play(Room start, String... commands) {
        String input = String.join("\n", commands) + "\nquit\n";
        ByteArrayOutputStream transcript = new ByteArrayOutputStream();
        try (PrintStream output = new PrintStream(transcript, true, UTF_8)) {
            ByteArrayInputStream stream = new ByteArrayInputStream(input.getBytes(UTF_8));
            new Game(start, new CommandWords(), stream, output).play();
        }
        return transcript.toString(UTF_8).replace("\r\n", "\n").split("\n> ");
    }
}
