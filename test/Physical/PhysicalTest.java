package test.Physical;

import org.junit.jupiter.api.Test;

import src.Physical.Physical;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for single-cell {@link Physical} objects.
 *
 * @author memolokote
 * @version 0.1
 */
public class PhysicalTest {

    @Test
    void constructorStoresPositionAndSprite() {
        Physical p = new Physical(3, 4, 'o');

        assertEquals(3, p.getX());
        assertEquals(4, p.getY());
        assertEquals('o', p.getSprite());
    }

    @Test
    void updatePosChangesThePosition() {
        Physical p = new Physical(3, 4, 'o');
        p.updatePos(7, 1);

        assertEquals(7, p.getX());
        assertEquals(1, p.getY());
    }

    @Test
    void aPhysicalOccupiesExactlyOneCell() {
        Physical p = new Physical(3, 4, 'o');

        assertEquals(1, p.getWidth());
        assertEquals(1, p.getHeight());
        assertTrue(p.occupies(3, 4));
        assertFalse(p.occupies(4, 4));
        assertFalse(p.occupies(3, 5));
    }

    @Test
    void getCellsReturnsItsOnlyCell() {
        Physical p = new Physical(3, 4, 'o');
        int[][] cells = p.getCells();

        assertEquals(1, cells.length);
        assertEquals(3, cells[0][0]);
        assertEquals(4, cells[0][1]);
    }

    @Test
    void getCellsFollowsThePosition() {
        Physical p = new Physical(3, 4, 'o');
        p.updatePos(5, 6);

        assertEquals(5, p.getCells()[0][0]);
        assertEquals(6, p.getCells()[0][1]);
        assertTrue(p.occupies(5, 6));
        assertFalse(p.occupies(3, 4));
    }

    @Test
    void getSpriteAtReturnsTheSprite() {
        Physical p = new Physical(3, 4, 'o');

        assertEquals('o', p.getSpriteAt(3, 4));
    }

    @Test
    void thereIsNoCollisionInfoUntilTheWorldSetsIt() {
        assertNull(new Physical(0, 0, 'o').getTrackCollision());
    }
}
