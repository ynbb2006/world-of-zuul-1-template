package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

/** 检查独立房间的出口和描述，不依赖校园地图。 */
class RoomTest {
    @Test
    void anExitOnlyWorksInTheConfiguredDirection() {
        Room entrance = new Room("at the entrance");
        Room hall = new Room("in a hall");

        entrance.setExit("east", hall);

        assertSame(hall, entrance.getExit("east"));
        assertNull(entrance.getExit("north"));
        assertNull(hall.getExit("west"));
    }

    @Test
    void changingAnExitReplacesItsDestination() {
        Room hall = new Room("in a hall");
        Room office = new Room("in an office");
        hall.setExit("east", new Room("in a lab"));
        hall.setExit("east", office);

        assertSame(office, hall.getExit("east"));
        assertEquals("You are in a hall.\nExits: east", hall.getLongDescription());
    }

    @Test
    void roomWithNoExitsStillHasADescription() {
        Room room = new Room("in a lab");

        assertEquals("in a lab", room.getShortDescription());
        assertEquals("You are in a lab.\nExits:", room.getLongDescription());
    }
}
