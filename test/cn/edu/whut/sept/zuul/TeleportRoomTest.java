package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** 固定传送下标，逐一验证校园地图的落点及传送房的限制。 */
class TeleportRoomTest {
    @Test
    void ordinaryRoomKeepsPlayerInPlace() {
        Room hall = new Room("in a hall");

        assertSame(hall, hall.enter());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3})
    void eachCampusDestinationCanBeSelected(int index) {
        Room gate = Campus.create(count -> {
            assertEquals(4, count);
            return index;
        });
        Room lab = gate.getExit("south");
        Room portal = lab.getExit("west");
        List<Room> expected = List.of(gate, gate.getExit("east"), gate.getExit("west"), lab.getExit("east"));

        assertSame(expected.get(index), portal.enter());
    }

    @Test
    void eachVisitMakesANewChoice() {
        Room gate = new Room("at the gate");
        Room garden = new Room("in a garden");
        Iterator<Integer> choices = List.of(1, 0).iterator();
        Room portal = new TeleportRoom(List.of(gate, garden), count -> choices.next());

        assertSame(garden, portal.enter());
        assertSame(gate, portal.enter());
    }

    @Test
    void emptyDestinationListIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new TeleportRoom(List.of(), count -> 0));
    }

    @Test
    void teleportRoomCannotBeADestination() {
        Room hall = new Room("in a hall");
        Room portal = new TeleportRoom(List.of(hall), count -> 0);

        assertThrows(IllegalArgumentException.class,
                () -> new TeleportRoom(List.of(hall, portal), count -> 1));
    }

    @Test
    void changingSourceListDoesNotChangeDestinations() {
        Room hall = new Room("in a hall");
        List<Room> rooms = new ArrayList<>(List.of(hall));
        Room portal = new TeleportRoom(rooms, count -> 0);

        rooms.clear();

        assertSame(hall, portal.enter());
    }
}
