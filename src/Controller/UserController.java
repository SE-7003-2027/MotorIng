package src.Controller;

import src.Inputs.Input;
import src.Physical.Physical;

import java.util.Map;

/**
 * Represents input received from the user. 
 *
 * <p>This class is currently an example of how to implement 
 * a controller for user input. It defines the actions that can
 *  be performed on a physical object based on user commands.
 *  The actions are defined as translations in different directions
 *  (up, down, left, right) and are associated with specific
 *  commands (W, S, A, D).</p>
 *
 * @author thrinkler
 * @version 0.1
 */
public class UserController extends Controller {

    private static final Map<Character, Action> DEFAULT_KEYMAP = Map.of(
            'W', new Translation(0, -1), // Up
            'S', new Translation(0, 1),  // Down
            'A', new Translation(-1, 0), // Left
            'D', new Translation(1, 0)   // Right
    );

    private final Input input;
    private final Map<Character, Action> keymap;
    private boolean inputTaken;

    public UserController(Physical physical, Input input) {
        this(physical, input, DEFAULT_KEYMAP);
    }

    /**
     * Creates a controller with custom key bindings.
     *
     * @param keymap map from uppercase key character to the action it triggers
     */
    public UserController(Physical physical, Input input, Map<Character, Action> keymap) {
        super(physical);
        this.input = input;
        this.keymap = keymap;
    }

    @Override
    public Action action() {
        String command = input.getInput();

        // No key pressed: release the "held key" lock.
        if (command == null || command.isEmpty()) {
            inputTaken = false;
            return null;
        }

        // Key still held from a previous tick: ignore it.
        if (inputTaken) {
            return null;
        }

        Action action = keymap.get(Character.toUpperCase(command.charAt(0)));
        if (action != null) {
            inputTaken = true; // only lock when the key actually did something
        }
        return action;
    }
}