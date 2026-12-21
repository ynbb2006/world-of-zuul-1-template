package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** 检查独立房间的出口、描述和物品，不依赖校园地图。 */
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

    @Test
    void roomsKeepSeparateItemLists() {
        Room hall = new Room("in a hall");
        Room office = new Room("in an office");
        hall.addItem(new Item("Key", "A brass key.", 25));

        assertEquals("Items:\n  Key (25 g) - A brass key.", hall.getItemDescription());
        assertEquals("There are no items here.", office.getItemDescription());
    }

    @Test
    void sameNameDoesNotOverwriteAnEarlierItem() {
        Room room = new Room("in a lab");
        room.addItem(new Item("Pen", "Blue ink.", 12));
        room.addItem(new Item("Pen", "Red ink.", 14));

        String items = "Items:\n  Pen (12 g) - Blue ink.\n  Pen (14 g) - Red ink.";
        assertEquals(items, room.getItemDescription());
        assertEquals(items, room.getItemDescription());
        assertEquals("You are in a lab.\nExits:", room.getLongDescription());
    }

    @Test
    void rejectsNullItemWithoutChangingRoom() {
        Room room = new Room("in a lab");

        assertThrows(NullPointerException.class, () -> room.addItem(null));
        assertEquals("There are no items here.", room.getItemDescription());
    }
}
