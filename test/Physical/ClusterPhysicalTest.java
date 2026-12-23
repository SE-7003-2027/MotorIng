package test.Physical;

import org.junit.jupiter.api.Test;

import src.Physical.ClusterPhysical;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for multi-cell objects ({@link ClusterPhysical}).
 *
 * @author memolokote
 * @version 0.1
 */
public class ClusterPhysicalTest {

    @Test
    void filledRectangleOccupiesAllItsCells() {
        ClusterPhysical box = new ClusterPhysical(2, 3, 3, 2, 'B');

        assertEquals(3, box.getWidth());
        assertEquals(2, box.getHeight());
        assertEquals(6, box.getCells().length);

        for (int y = 3; y < 5; y++) {
            for (int x = 2; x < 5; x++) {
                assertTrue(box.occupies(x, y), x + "," + y);
            }
        }

        assertFalse(box.occupies(5, 3));
        assertFalse(box.occupies(2, 5));
        assertFalse(box.occupies(1, 3));
    }

    @Test
    void spacesInTheShapeAreNotOccupied() {
        // L shape:
        // X
        // XX
        ClusterPhysical l = new ClusterPhysical(0, 0, "X", "XX");

        assertTrue(l.occupies(0, 0));
        assertFalse(l.occupies(1, 0));
        assertTrue(l.occupies(0, 1));
        assertTrue(l.occupies(1, 1));
        assertEquals(3, l.getCells().length);
    }

    @Test
    void explicitEmptyCellsAreSkipped() {
        ClusterPhysical t = new ClusterPhysical(0, 0, "TTT", " T ");

        assertFalse(t.occupies(0, 1));
        assertTrue(t.occupies(1, 1));
        assertFalse(t.occupies(2, 1));
        assertEquals(4, t.getCells().length);
    }

    @Test
    void widthIsTheLongestRow() {
        ClusterPhysical shape = new ClusterPhysical(0, 0, "A", "AAAA", "AA");

        assertEquals(4, shape.getWidth());
        assertEquals(3, shape.getHeight());
    }

    @Test
    void cellsAreInWorldCoordinates() {
        ClusterPhysical box = new ClusterPhysical(5, 7, 2, 1, 'B');
        int[][] cells = box.getCells();

        assertEquals(5, cells[0][0]);
        assertEquals(7, cells[0][1]);
        assertEquals(6, cells[1][0]);
        assertEquals(7, cells[1][1]);
    }

    @Test
    void movingTheClusterMovesItsShape() {
        ClusterPhysical box = new ClusterPhysical(0, 0, 2, 2, 'B');
        box.updatePos(10, 10);

        assertTrue(box.occupies(10, 10));
        assertTrue(box.occupies(11, 11));
        assertFalse(box.occupies(0, 0));
    }

    @Test
    void getSpriteAtReturnsTheCharacterOfThatCell() {
        ClusterPhysical face = new ClusterPhysical(1, 1, "ab", "cd");

        assertEquals('a', face.getSpriteAt(1, 1));
        assertEquals('b', face.getSpriteAt(2, 1));
        assertEquals('c', face.getSpriteAt(1, 2));
        assertEquals('d', face.getSpriteAt(2, 2));
    }

    @Test
    void theDefaultSpriteIsTheFirstNonEmptyCharacter() {
        ClusterPhysical shape = new ClusterPhysical(0, 0, "  ", " Z");

        assertEquals('Z', shape.getSprite());
    }
}
