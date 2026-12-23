package test.Systems;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import src.Scenery;
import src.Systems.GameLoop;
import src.Systems.GameSystem;
import src.World.Map;
import src.World.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Unit tests for updating the game: one tick of {@link GameLoop}.
 *
 * <p>{@link GameLoop#start()} runs forever, so only
 * {@link GameLoop#update()} is tested.</p>
 *
 * @author memolokote
 * @version 0.1
 */
public class GameLoopTest {

    private World world;
    private CountingScenery scenery;
    private GameLoop loop;
    private List<String> calls;

    @BeforeEach
    void setUp() {
        world = new World(new Map(new char[][]{{'.'}}), new Vector<>());
        scenery = new CountingScenery(world);
        loop = new GameLoop(world, scenery);
        calls = new ArrayList<>();
    }

    @Test
    void updateWithoutSystemsStillRefreshesTheScene() {
        loop.update();

        assertEquals(1, scenery.shows);
    }

    @Test
    void updateRunsEverySystemOnce() {
        loop.addSystem(w -> calls.add("A"));
        loop.addSystem(w -> calls.add("B"));

        loop.update();

        assertEquals(List.of("A", "B"), calls);
    }

    @Test
    void systemsRunInTheOrderTheyWereAdded() {
        loop.addSystem(w -> calls.add("first"));
        loop.addSystem(w -> calls.add("second"));
        loop.addSystem(w -> calls.add("third"));

        loop.update();

        assertEquals(List.of("first", "second", "third"), calls);
    }

    @Test
    void systemsReceiveTheWorldOfTheLoop() {
        List<World> received = new ArrayList<>();
        loop.addSystem(received::add);

        loop.update();

        assertEquals(1, received.size());
        assertSame(world, received.get(0));
    }

    @Test
    void theSceneIsRefreshedAfterTheSystems() {
        GameSystem checkNotShownYet =
                w -> calls.add("system, shows=" + scenery.shows);
        loop.addSystem(checkNotShownYet);

        loop.update();

        assertEquals(List.of("system, shows=0"), calls);
        assertEquals(1, scenery.shows);
    }

    @Test
    void eachUpdateIsOneTick() {
        int[] ticks = {0};
        loop.addSystem(w -> ticks[0]++);

        loop.update();
        loop.update();
        loop.update();

        assertEquals(3, ticks[0]);
        assertEquals(3, scenery.shows);
    }

    /**
     * Scenery that draws nothing and only counts how many times
     * it was refreshed.
     */
    static class CountingScenery extends Scenery {

        int shows = 0;

        CountingScenery(World world) {
            super(world);
        }

        @Override
        public void show() {
            shows++;
        }
    }
}
