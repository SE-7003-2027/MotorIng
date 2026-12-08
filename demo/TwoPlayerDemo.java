
package demo;

import src.Controller.Controller;
import src.Controller.PlayerController;
import src.Controller.Bindings;
import src.Inputs.Input;
import src.Inputs.JframeInput;
import src.Physical.Physical;
import src.Physical.Potion;
import src.World.Map;
import src.World.MapReader;
import src.World.World;
import src.Systems.ControllerSystem;
import src.Systems.GameLoop;
import src.Systems.GameSystem;
import src.Draw;
import src.Actions.*;

import java.io.IOException;
import java.util.Vector;



/**
 * Demonstrates two-player movement using a shared input source
 * and independent keyboard bindings.
 *
 * Player 1 uses WASD, while Player 2 uses the arrow keys.
 *
 * Also demonstrates collectible interactions and win logic.
 *
 * @author fabriziocasillas
 * @version 0.4
 */
public class TwoPlayerDemo {

    /**
     * Loads a map, creates two players with independent controllers,
     * and starts the game.
     *
     * @param args command-line arguments
     * @throws IOException if the map file cannot be read
     * @throws InterruptedException if the game thread is interrupted
     */
    public static void main(String[] args)
            throws IOException, InterruptedException {

        // Load the map.
        Map map = MapReader.read("demo/maps/map.txt");

        // Create physical objects.
        Vector<Physical> physicals = new Vector<>();
        Vector<Controller> controllers = new Vector<>();

        Potion potion = new Potion(5, 1);
        Potion secondPotion = new Potion(2, 4);

        Physical enemy = new Physical(7, 4, '@');

        // Create both players.
        Physical player1 = new Physical(2, 1, 'o');
        Physical player2 = new Physical(4, 1, 'x');

        physicals.add(potion);
        physicals.add(secondPotion);
        physicals.add(enemy);
        physicals.add(player1);
        physicals.add(player2);

        // despite being in different controllers, they share the same input
        Input input = new JframeInput();

        // Player 1: WASD controls.
        PlayerController c1 = new PlayerController(
                player1, input, Bindings.wasd()
        )
                .on("UP", new Translation(0, -1))
                .on("DOWN", new Translation(0, 1))
                .on("LEFT", new Translation(-1, 0))
                .on("RIGHT", new Translation(1, 0));

        // Player 2: Arrow key controls.
        PlayerController c2 = new PlayerController(
                player2, input, Bindings.arrows()
        )
                .on("UP", new Translation(0, -1))
                .on("DOWN", new Translation(0, 1))
                .on("LEFT", new Translation(-1, 0))
                .on("RIGHT", new Translation(1, 0));

        controllers.add(c1);
        controllers.add(c2);

        // Create the world.
        World world = new World(map, physicals);

        // Create and display the game window.
        Draw draw = new Draw(world, (JframeInput) input);
        draw.drawMap();

        System.out.println("Two-player movement demo!");
        System.out.println("Player 1 (o): WASD");
        System.out.println("Player 2 (x): Arrow keys");
        System.out.println("Collect all the potions (*) to win!");

        // Initialize the game loop.
        GameLoop game = new GameLoop(world, draw);

        // Register the controller system.
        game.addSystem(new ControllerSystem(controllers));

        // Register the win condition.
        game.addSystem(new GameSystem() {
            private boolean won = false;

            @Override
            public void update(World world) {
                if (won) return;

                boolean hasPotions = false;

                for (Physical p : world.getPhysicals()) {
                    if (p instanceof Potion) {
                        hasPotions = true;
                        break;
                    }
                }

                if (!hasPotions) {
                    won = true;
                    draw.showMessage("¡Ganaron!");
                }
            }
        });

        // Start the game.
        game.start();
    }
}
