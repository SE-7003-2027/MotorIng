package test.World;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import src.Physical.ClusterPhysical;
import src.Physical.Interactuable;
import src.Physical.Physical;
import src.Physical.Potion;
import src.World.World;

import java.util.Vector;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for movable objects: moving a {@link Physical} through
 * {@link World#move(Physical, int, int)} so that it always respects
 * the map, other objects and interactions.
 *
 * @author memolokote
 * @version 0.1
 */
public class MovementTest {

    /*
     *   0123456
     * 0 #######
     * 1 #.....#
     * 2 #..#..#
     * 3 #.....#
     * 4 #######
     */
    private static final String[] ROWS = {
            "#######",
            "#.....#",
            "#..#..#",
            "#.....#",
            "#######"
    };

    private Vector<Physical> physicals;
    private World world;

    @BeforeEach
    void setUp() {
        physicals = new Vector<>();
        world = new World(WorldTest.mapOf(ROWS), physicals);
    }

    private static void assertPosition(Physical p, int x, int y) {
        assertEquals(x, p.getX(), "x");
        assertEquals(y, p.getY(), "y");
    }

    // ---------------------------------------------------------------
    // Single-cell objects
    // ---------------------------------------------------------------

    @Test
    void moveToAFreeCellUpdatesThePosition() {
        Physical player = new Physical(1, 1, 'o');
        physicals.add(player);

        assertTrue(world.move(player, 1, 0));
        assertPosition(player, 2, 1);
    }

    @Test
    void moveWorksInEveryDirection() {
        Physical player = new Physical(2, 1, 'o');
        physicals.add(player);

        assertTrue(world.move(player, 0, 1));   // down
        assertTrue(world.move(player, -1, 0));  // left
        assertTrue(world.move(player, 0, -1));  // up
        assertTrue(world.move(player, 1, 0));   // right

        assertPosition(player, 2, 1);
    }

    @Test
    void moveDiagonallyToAFreeCell() {
        Physical player = new Physical(1, 1, 'o');
        physicals.add(player);

        assertTrue(world.move(player, 1, 1));
        assertPosition(player, 2, 2);
    }

    @Test
    void moveIntoAWallIsRejectedAndThePositionStaysTheSame() {
        Physical player = new Physical(1, 1, 'o');
        physicals.add(player);

        assertFalse(world.move(player, -1, 0));
        assertPosition(player, 1, 1);
    }

    @Test
    void moveIntoAnInnerWallIsRejected() {
        Physical player = new Physical(2, 2, 'o');
        physicals.add(player);

        assertFalse(world.move(player, 1, 0)); // (3,2) is a wall
        assertPosition(player, 2, 2);
    }

    @Test
    void moveIntoAnotherSolidObjectIsRejected() {
        Physical player = new Physical(1, 1, 'o');
        Physical enemy = new Physical(2, 1, '@');
        physicals.add(player);
        physicals.add(enemy);

        assertFalse(world.move(player, 1, 0));
        assertPosition(player, 1, 1);
        assertPosition(enemy, 2, 1);
    }

    @Test
    void walkingAlongACorridorStopsAtTheWall() {
        Physical player = new Physical(1, 1, 'o');
        physicals.add(player);

        int steps = 0;
        while (world.move(player, 1, 0)) {
            steps++;
        }

        assertEquals(4, steps);
        assertPosition(player, 5, 1);
    }

    // ---------------------------------------------------------------
    // Moving only with the map
    // ---------------------------------------------------------------

    @Test
    void updatePosIgnoresTheMapButMoveDoesNot() {
        Physical player = new Physical(1, 1, 'o');
        physicals.add(player);

        // world.move respects the wall...
        assertFalse(world.move(player, -1, 0));
        assertPosition(player, 1, 1);

        // ...while updatePos just places the object, with no checks.
        // That is why games must move objects through the World.
        player.updatePos(0, 1);
        assertPosition(player, 0, 1);
        assertTrue(world.isWall(player.getX(), player.getY()));
    }

    @Test
    void moveUpdatesCollisionInfoEvenWhenBlocked() {
        Physical player = new Physical(1, 1, 'o');
        physicals.add(player);

        world.move(player, -1, 0);

        assertNotNull(player.getTrackCollision());
        assertTrue(player.getTrackCollision()
                .getTouchedTiles().contains(World.WALL));
    }

    // ---------------------------------------------------------------
    // Interactions
    // ---------------------------------------------------------------

    @Test
    void walkingOntoAPotionCollectsIt() {
        Physical player = new Physical(1, 1, 'o');
        Potion potion = new Potion(2, 1);
        physicals.add(player);
        physicals.add(potion);

        assertTrue(world.move(player, 1, 0));
        assertPosition(player, 2, 1);
        assertFalse(world.getPhysicals().contains(potion));
    }

    @Test
    void interactReceivesTheMovingObjectAndTheWorld() {
        Physical player = new Physical(1, 1, 'o');
        RecordingInteractuable button = new RecordingInteractuable(2, 1);
        physicals.add(player);
        physicals.add(button);

        world.move(player, 1, 0);

        assertEquals(1, button.calls);
        assertSame(player, button.lastOther);
        assertSame(world, button.lastWorld);
    }

    @Test
    void noInteractionHappensWhenTheMoveIsBlocked() {
        // A 2x1 object at (1,1)-(2,1) moving down would land on the
        // button at (1,2) and on a solid rock at (2,2). The rock blocks
        // the move, so the button must not be triggered.
        ClusterPhysical wide = new ClusterPhysical(1, 1, 2, 1, 'W');
        RecordingInteractuable button = new RecordingInteractuable(1, 2);
        Physical rock = new Physical(2, 2, 'R');
        physicals.add(wide);
        physicals.add(button);
        physicals.add(rock);

        assertFalse(world.move(wide, 0, 1));
        assertEquals(0, button.calls);
        assertPosition(wide, 1, 1);
    }

    /**
     * Interactuable object that only records how it was called.
     */
    static class RecordingInteractuable extends Interactuable {

        int calls = 0;
        Physical lastOther;
        World lastWorld;

        RecordingInteractuable(int x, int y) {
            super(x, y, '?');
        }

        @Override
        public void interact(Physical other, World world) {
            calls++;
            lastOther = other;
            lastWorld = world;
        }
    }

    // ---------------------------------------------------------------
    // Multi-cell objects
    // ---------------------------------------------------------------

    @Test
    void aClusterMovesAllItsCells() {
        ClusterPhysical box = new ClusterPhysical(1, 1, 2, 2, 'B');
        physicals.add(box);

        assertTrue(world.move(box, 0, 1));

        assertPosition(box, 1, 2);
        assertTrue(box.occupies(1, 3));
        assertTrue(box.occupies(2, 3));
        assertFalse(box.occupies(1, 1));
    }

    @Test
    void aClusterIsBlockedIfAnyOfItsCellsHitsAWall() {
        // The box covers (2,1)-(3,1). Moving down, (2,2) is floor
        // but (3,2) is a wall, so the whole move is rejected.
        ClusterPhysical box = new ClusterPhysical(2, 1, 2, 1, 'B');
        physicals.add(box);

        assertFalse(world.move(box, 0, 1));
        assertPosition(box, 2, 1);
    }

    @Test
    void aClusterCanOverlapItsOwnPreviousCells() {
        ClusterPhysical box = new ClusterPhysical(1, 1, 3, 1, 'B');
        physicals.add(box);

        assertTrue(world.move(box, 1, 0));
        assertPosition(box, 2, 1);
    }
}
