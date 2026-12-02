package src.Controller;

import src.Actions.Translation;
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

    /**
     * Default keyboard bindings using WASD for movement.
     */
    private static final Map<Character, Action> DEFAULT_KEYMAP = Map.of(
            'W', new Translation(0, -1), // Up
            'S', new Translation(0, 1),  // Down
            'A', new Translation(-1, 0), // Left
            'D', new Translation(1, 0)   // Right
    );

    /**
     * Input source used to retrieve user keyboard input.
     */
    private final Input input;

    /**
     * Maps keyboard characters to their corresponding Actions.
     */
    private final Map<Character, Action> keymap;

    /**
     * Indicates whether an action has already been taken during the current input cycle.
     */
    private boolean inputTaken;

    /**
     * Creates a UserController using the default WASD key bindings.
     *
     * @param physical the Physical object to control
     * @param input the input source used to retrieve keyboard input
     */
    public UserController(Physical physical, Input input) {
        this(physical, input, DEFAULT_KEYMAP);
    }

    /**
     * Creates a UserController with custom key bindings.
     *
     * @param physical the Physical object to control
     * @param input the input source used to retrieve keyboard input
     * @param keymap map associating uppercase key characters with their corresponding Actions
     */
    public UserController(Physical physical, Input input, Map<Character, Action> keymap) {
        super(physical);
        this.input = input;
        this.keymap = keymap;
    }

    /**
     * Translates a keyboard command into its corresponding Action.
     * Only one action can be taken during an input cycle.
     *
     * @param command the keyboard command to process
     * @return the corresponding Action, or null if the command is empty,
     *         has no matching binding, or an action has already been taken
     * @deprecated Kept for compatibility with older games.
     * Prefer {@link #action()}.
     */
    @Override
    @Deprecated
    public Action action(String command) {
        if (command == null || command.isEmpty()) {
            inputTaken = false;
            return null;
        }
        if (inputTaken) return null;

        Action action = keymap.get(Character.toUpperCase(command.charAt(0)));
        if (action != null) inputTaken = true;
        return action;
    }

    /**
     * Retrieves the current user input and returns its corresponding Action.
     *
     * @return the Action associated with the current input, or null if no action is available
     */
    @Override
    public Action action() {
        return action(input.getInput());
    }
}
