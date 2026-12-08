
package demo.Pong;



import src.Actions.Translation;
import src.Controller.PlayerController;
import src.Controller.Bindings;
import src.Inputs.Input;
import src.Inputs.JframeInput;
import src.Physical.Physical;
import src.World.Map;
import src.World.MapReader;
import src.World.World;
import src.Systems.ControllerSystem;
import src.Systems.GameLoop;
import src.Draw;

import java.io.IOException;
import java.util.Vector;

/**
 * Demonstrates a two-player Pong game.
 *
 * @author fabriziocasillas
 * @version 0.1
 */
public class DemoPong {

    public static void main(String[] args) throws IOException, InterruptedException {

        // Load the map.
        Map map = MapReader.read("demo/maps/pong.txt");

        // Create the physical objects.
        Vector<Physical> physicals = new Vector<>();

        Paddle player1 = new Paddle(2, 5, '|', 5);
        Paddle player2 = new Paddle(27, 5, '|', 5);
        Ball ball = new Ball(15, 10, 'O', 1, 1);

        physicals.addAll(player1.getSegments());   // every segment goes into the world
        physicals.addAll(player2.getSegments());
        physicals.add(ball);


        // Create the world.
        World world = new World(map, physicals);

        // Create the input source.
        Input input = new JframeInput();

        // Create player controllers.
        Vector<src.Controller.Controller> controllers = new Vector<>();

        PlayerController c1 = new PlayerController(player1, input, Bindings.wasd())
                .on("UP", new PaddleMove(-1))
                .on("DOWN", new PaddleMove(1));

        PlayerController c2 = new PlayerController(player2, input, Bindings.arrows())
                .onHeld("UP", new PaddleMove(-1))
                .onHeld("DOWN", new PaddleMove(1));

        controllers.add(c1);
        controllers.add(c2);

        // Create the drawing system.
        Draw draw = new Draw(world, (JframeInput) input);
        draw.drawMap();

        System.out.println("PONG!");
        System.out.println("Player 1: W / S");
        System.out.println("Player 2: UP / DOWN");

        // Start the game.
        GameLoop game = new GameLoop(world, draw);

        game.addSystem(new ControllerSystem(controllers));
        game.addSystem(new PongSystem(ball, player1, player2, draw));

        game.start();
    }
}
