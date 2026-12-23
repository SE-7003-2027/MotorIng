package test.World;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import src.Physical.ClusterPhysical;
import src.Physical.Physical;
import src.Physical.Potion;
import src.World.CollisionInfo;
import src.World.Map;
import src.World.World;

import java.util.Vector;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the queries of {@link World}: limits of the map,
 * walls, lookup of physical objects and collision detection.
 *
 * <p>Movement itself is tested in {@link MovementTest}.</p>
 *
 * @author memolokote
 * @version 0.1
 */
public class WorldTest {

    /*
     * Test map (x grows to the right, y grows downwards):
     *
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

    /**
     * Builds a map directly from lines of text, so the tests do not
     * depend on external files.
     *
     * @param rows the rows of the map
     * @return the resulting map
     */
    static Map mapOf(String... rows) {
        char[][] tiles = new char[rows.length][];

        for (int i = 0; i < rows.length; i++) {
            tiles[i] = rows[i].toCharArray();
        }

        return new Map(tiles);
    }

    @BeforeEach
    void setUp() {
        physicals = new Vector<>();
        world = new World(mapOf(ROWS), physicals);
    }

    // ---------------------------------------------------------------
    // inBounds
    // ---------------------------------------------------------------

    @Test
    void inBoundsIsTrueForCellsInsideTheMap() {
        assertTrue(world.inBounds(0, 0));
        assertTrue(world.inBounds(3, 2));
        assertTrue(world.inBounds(6, 4));
    }

    @Test
    void inBoundsIsFalseForNegativeCoordinates() {
        assertFalse(world.inBounds(-1, 0));
        assertFalse(world.inBounds(0, -1));
    }

    @Test
    void inBoundsIsFalseBeyondTheLastRowOrColumn() {
        assertFalse(world.inBounds(7, 0));
        assertFalse(world.inBounds(0, 5));
    }

    @Test
    void inBoundsChecksTheLengthOfEachRow() {
        World jagged = new World(
                mapOf("####", "#.", "####"),
                new Vector<>()
        );

        assertTrue(jagged.inBounds(1, 1));
        assertFalse(jagged.inBounds(2, 1)); // row 1 only has 2 columns
        assertTrue(jagged.inBounds(3, 2));
    }

    // ---------------------------------------------------------------
    // isWall
    // ---------------------------------------------------------------

    @Test
    void isWallDetectsWallTiles() {
        assertTrue(world.isWall(0, 0));
        assertTrue(world.isWall(3, 2));
    }

    @Test
    void isWallIsFalseForFloorTiles() {
        assertFalse(world.isWall(1, 1));
        assertFalse(world.isWall(2, 2));
    }

    // ---------------------------------------------------------------
    // getPhysicalAt / removePhysical
    // ---------------------------------------------------------------

    @Test
    void getPhysicalAtReturnsTheObjectInTheCell() {
        Physical player = new Physical(1, 1, 'o');
        physicals.add(player);

        assertSame(player, world.getPhysicalAt(1, 1));
    }

    @Test
    void getPhysicalAtReturnsNullForAnEmptyCell() {
        physicals.add(new Physical(1, 1, 'o'));

        assertNull(world.getPhysicalAt(2, 1));
    }

    @Test
    void getPhysicalAtFindsEveryCellOfACluster() {
        ClusterPhysical box = new ClusterPhysical(1, 1, 2, 2, 'B');
        physicals.add(box);

        assertSame(box, world.getPhysicalAt(1, 1));
        assertSame(box, world.getPhysicalAt(2, 1));
        assertSame(box, world.getPhysicalAt(1, 2));
        assertSame(box, world.getPhysicalAt(2, 2));
        assertNull(world.getPhysicalAt(3, 1));
    }

    @Test
    void removePhysicalTakesTheObjectOutOfTheWorld() {
        Physical player = new Physical(1, 1, 'o');
        physicals.add(player);

        assertTrue(world.removePhysical(player));
        assertNull(world.getPhysicalAt(1, 1));
        assertEquals(0, world.getPhysicals().size());
    }

    @Test
    void removePhysicalReturnsFalseIfTheObjectIsNotInTheWorld() {
        assertFalse(world.removePhysical(new Physical(1, 1, 'o')));
    }

    // ---------------------------------------------------------------
    // canMove
    // ---------------------------------------------------------------

    @Test
    void canMoveToAFreeFloorCell() {
        Physical player = new Physical(1, 1, 'o');
        physicals.add(player);

        assertTrue(world.canMove(player, 1, 0));
        assertTrue(world.canMove(player, 0, 1));
    }

    @Test
    void cannotMoveIntoAWall() {
        Physical player = new Physical(1, 1, 'o');
        physicals.add(player);

        assertFalse(world.canMove(player, -1, 0));
        assertFalse(world.canMove(player, 0, -1));
    }

    @Test
    void cannotMoveOutsideTheMap() {
        // An object placed on the border, outside the walls.
        Physical ghost = new Physical(0, 0, 'g');
        physicals.add(ghost);

        assertFalse(world.canMove(ghost, -1, 0));
        assertFalse(world.canMove(ghost, 0, -1));
    }

    @Test
    void cannotMoveIntoAnotherSolidObject() {
        Physical player = new Physical(1, 1, 'o');
        Physical enemy = new Physical(2, 1, '@');
        physicals.add(player);
        physicals.add(enemy);

        assertFalse(world.canMove(player, 1, 0));
    }

    @Test
    void canMoveIntoAnInteractuableObject() {
        Physical player = new Physical(1, 1, 'o');
        physicals.add(player);
        physicals.add(new Potion(2, 1));

        assertTrue(world.canMove(player, 1, 0));
    }

    @Test
    void canMoveDoesNotChangeThePosition() {
        Physical player = new Physical(1, 1, 'o');
        physicals.add(player);

        world.canMove(player, 1, 0);

        assertEquals(1, player.getX());
        assertEquals(1, player.getY());
    }

    // ---------------------------------------------------------------
    // detectCollisions
    // ---------------------------------------------------------------

    @Test
    void detectCollisionsReportsTheTargetTile() {
        Physical player = new Physical(1, 1, 'o');
        physicals.add(player);

        CollisionInfo info = world.detectCollisions(player, -1, 0);

        assertTrue(info.getTouchedTiles().contains(World.WALL));
        assertTrue(info.getTouchedPhysicals().isEmpty());
    }

    @Test
    void detectCollisionsTreatsOutsideTheMapAsWall() {
        Physical ghost = new Physical(0, 0, 'g');
        physicals.add(ghost);

        CollisionInfo info = world.detectCollisions(ghost, -1, 0);

        assertTrue(info.getTouchedTiles().contains(World.WALL));
    }

    @Test
    void detectCollisionsReportsOtherObjectsButNotItself() {
        Physical player = new Physical(1, 1, 'o');
        Physical enemy = new Physical(2, 1, '@');
        physicals.add(player);
        physicals.add(enemy);

        CollisionInfo info = world.detectCollisions(player, 1, 0);

        assertEquals(1, info.getTouchedPhysicals().size());
        assertSame(enemy, info.getTouchedPhysicals().get(0));
    }

    @Test
    void detectCollisionsOfAClusterIgnoresItsOwnCells() {
        ClusterPhysical box = new ClusterPhysical(1, 1, 2, 1, 'B');
        physicals.add(box);

        // Moving right, the left cell lands on the right one.
        CollisionInfo info = world.detectCollisions(box, 1, 0);

        assertTrue(info.getTouchedPhysicals().isEmpty());
    }
}
