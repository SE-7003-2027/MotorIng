package test.World;

import org.junit.jupiter.api.Test;

import src.Physical.Physical;
import src.World.CollisionInfo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link CollisionInfo}.
 *
 * @author memolokote
 * @version 0.1
 */
public class CollisionInfoTest {

    @Test
    void aNewCollisionInfoIsEmpty() {
        CollisionInfo info = new CollisionInfo();

        assertFalse(info.hasCollisions());
        assertTrue(info.getTouchedTiles().isEmpty());
        assertTrue(info.getTouchedPhysicals().isEmpty());
    }

    @Test
    void aTileCountsAsACollision() {
        CollisionInfo info = new CollisionInfo();
        info.addTile('#');

        assertTrue(info.hasCollisions());
    }

    @Test
    void aPhysicalCountsAsACollision() {
        CollisionInfo info = new CollisionInfo();
        info.addPhysical(new Physical(0, 0, 'o'));

        assertTrue(info.hasCollisions());
    }

    @Test
    void repeatedTilesAreStoredOnce() {
        CollisionInfo info = new CollisionInfo();
        info.addTile('#');
        info.addTile('#');
        info.addTile('.');

        assertEquals(2, info.getTouchedTiles().size());
    }

    @Test
    void repeatedPhysicalsAreStoredOnce() {
        CollisionInfo info = new CollisionInfo();
        Physical enemy = new Physical(0, 0, '@');
        info.addPhysical(enemy);
        info.addPhysical(enemy);

        assertEquals(1, info.getTouchedPhysicals().size());
    }
}
