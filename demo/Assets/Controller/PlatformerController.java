package src.Controller;

import src.Actions.Jump;
import src.Actions.Translation;
import src.Inputs.Input;
import src.Physical.Physical;
import src.Systems.PlatformerPhysicsSystem;

/**
 * Controller for a platformer.
 * A and D move horizontally; SPACE requests a jump.
 *
 * @author fabriziocasillas
 * @version 0.3
 */
public class PlatformerController extends Controller {

    private static final Action LEFT = new Translation(-1, 0);
    private static final Action RIGHT = new Translation(1, 0);

    private final Input input;
    private final Action jump;

    public PlatformerController(Physical physical, Input input,
                                PlatformerPhysicsSystem physics) {
        super(physical);
        this.input = input;
        this.jump = new Jump(physics);
    }

    @Override
    public Action action() {
        String command = input.getNextCommand();
        if (command == null || command.isEmpty()) {
            return null;
        }

        return switch (command.toUpperCase()) {
            case "A" -> LEFT;
            case "D" -> RIGHT;
            case "SPACE" -> jump;
            default -> null;
        };
    }
}