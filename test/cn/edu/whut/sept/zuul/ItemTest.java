package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** 检查物品信息和重量的取值范围。 */
class ItemTest {
    @Test
    void storesNameDescriptionAndWeightInGrams() {
        Item key = new Item(" Key ", " A small brass key. ", 25);

        assertEquals("Key", key.getName());
        assertEquals("A small brass key.", key.getDescription());
        assertEquals(25, key.getWeightGrams());
    }

    @Test
    void rejectsMissingNameOrDescription() {
        assertThrows(IllegalArgumentException.class, () -> new Item(" ", "A key.", 25));
        assertThrows(IllegalArgumentException.class, () -> new Item(null, "A key.", 25));
        assertThrows(IllegalArgumentException.class, () -> new Item("Key", "\t", 25));
        assertThrows(IllegalArgumentException.class, () -> new Item("Key", null, 25));
    }

    @Test
    void rejectsZeroAndNegativeWeights() {
        assertThrows(IllegalArgumentException.class, () -> new Item("Key", "A key.", 0));
        assertThrows(IllegalArgumentException.class, () -> new Item("Key", "A key.", -1));
    }
}
