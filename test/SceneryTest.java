package test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import src.Physical.Physical;
import src.Scenery;
import src.World.Map;
import src.World.World;

import java.util.Vector;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Unit tests for {@link Scenery} as a pure view: it keeps a world and
 * a message, refreshes when the message changes, and never modifies
 * the world it shows.
 *
 * <p>A fake scenery is used instead of {@code Draw}, so no window
 * is opened while testing.</p>
 *
 * @author memolokote
 * @version 0.1
 */
public class SceneryTest {

    private World world;
    private FakeScenery scenery;

    @BeforeEach
    void setUp() {
        world = new World(new Map(new char[][]{{'.', '.'}}), new Vector<>());
        scenery = new FakeScenery(world);
    }

    @Test
    void aNewSceneryShowsItsWorldAndNoMessage() {
        assertSame(world, scenery.getWorld());
        assertNull(scenery.getMessage());
        assertEquals(0, scenery.shows);
    }

    @Test
    void showMessageStoresTheMessageAndRefreshes() {
        scenery.showMessage("You win!");

        assertEquals("You win!", scenery.getMessage());
        assertEquals(1, scenery.shows);
    }

    @Test
    void clearMessageRemovesTheMessageAndRefreshes() {
        scenery.showMessage("You win!");
        scenery.clearMessage();

        assertNull(scenery.getMessage());
        assertEquals(2, scenery.shows);
    }

    @Test
    void aNewMessageReplacesTheOldOne() {
        scenery.showMessage("first");
        scenery.showMessage("second");

        assertEquals("second", scenery.getMessage());
    }

    @Test
    void changeWorldSwitchesTheWorldShown() {
        World other = new World(new Map(new char[][]{{'#'}}), new Vector<>());
        scenery.changeWorld(other);

        assertSame(other, scenery.getWorld());
    }

    @Test
    void showingTheSceneDoesNotModifyTheWorld() {
        Physical player = new Physical(1, 0, 'o');
        world.getPhysicals().add(player);

        scenery.show();
        scenery.showMessage("hello");
        scenery.clearMessage();

        assertEquals(1, world.getPhysicals().size());
        assertEquals(1, player.getX());
        assertEquals(0, player.getY());
    }

    /**
     * Scenery that draws nothing and only counts how many times
     * it was refreshed.
     */
    static class FakeScenery extends Scenery {

        int shows = 0;

        FakeScenery(World world) {
            super(world);
        }

        @Override
        public void show() {
            shows++;
        }
    }
}
