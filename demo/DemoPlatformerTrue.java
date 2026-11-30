package demo;

import src.Controller.Controller;
import src.Inputs.Input;
import src.Inputs.JframeInput;
import src.Physical.Physical;
import src.Physical.Potion;
import src.World.Map;
import src.World.MapReader;
import src.World.World;
import src.Draw;
import src.Audio.AudioPlayer;
import src.Systems.ControllerSystem;
import src.Systems.GameLoop;
import src.Systems.GameSystem;
import src.Systems.PlatformerPhysicsSystem;
import src.Controller.PlatformerController;

import java.io.IOException;
import java.util.Vector;

/**
 * Tests movement, collectible interactions, and win logic via GameSystems.
 *
 * @author fabriziocasillas, thrinkler
 * @version 0.3
 */
public class DemoPlatformerTrue {

    public static void main(String[] args) throws IOException, InterruptedException {

        // Load the map.
        Map map = MapReader.read("demo/maps/map.txt");

        // Create physical objects and controllers.
        Vector<Physical> physicals = new Vector<>();
        Vector<Controller> controllers = new Vector<>();

        Potion potion = new Potion(5, 1);
        Potion secondPotion = new Potion(2, 4);

        Physical enemy = new Physical(7, 4, '@');
        Physical character = new Physical(2, 1, 'o');

        physicals.add(potion);
        physicals.add(secondPotion);
        physicals.add(enemy);
        physicals.add(character);

        // Configure keyboard input.
        Input input = new JframeInput();
        PlatformerController controller =
                new PlatformerController(character, input);

        controllers.add(controller);

        // Create the world.
        World world = new World(map, physicals);

        // Create and display the game window.
        Draw draw = new Draw(world, (JframeInput) input);
        draw.drawMap();

        System.out.println("Collect all the potions (*) to win!");

        // 1. Crear el GameLoop (Motor). 
        // Nota: Eliminamos el while(true) extra que tenías aquí.
        GameLoop game = new GameLoop(world, draw);

        // 2. Agregar los sistemas (Controles y Físicas)
        game.addSystem(new ControllerSystem(controllers));
        game.addSystem(new PlatformerPhysicsSystem(character, controller));

        // 3. Sistema de Victoria (Reemplazo directo de WinCondition)
        game.addSystem(new GameSystem() {
            private boolean won = false;

            @Override
            public void update(World world) {
                if (won) return; // Si ya ganó, salir rápido para ahorrar procesamiento

                // Lógica directa: revisar si quedan pociones en el Vector de físicos
                boolean hasPotions = false;
                for (Physical p : world.getPhysicals()) {
                    if (p instanceof Potion) {
                        hasPotions = true;
                        break; // Todavía queda al menos una, dejamos de buscar
                    }
                }

                // Si recorrió todo el mundo y no encontró pociones, el jugador ganó
                if (!hasPotions) {
                    won = true;
                    draw.showMessage("¡Ganaste!");
                    AudioPlayer.play("demo/sounds/victory.wav");
                }
            }
        });

        // 4. Iniciar el ciclo. El método start() ya tiene el while(true) por dentro.
        game.start();
    }
}