package src.Controller;

import src.Inputs.Input;
import src.Physical.Physical;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Controller for one player. Reads held keys from the shared Input, looks up
 * the command bound to each key and returns the matching Action.
 *
 * one instance per player ()or controll however you prefer to callit, each with its own {@link Bindings}.
 * Commands registered with {@link #on} fire once per key press;
 * commands registered with {@link #onHeld} fire every tick while the key is held.
 * Only one action is returned per tick (the first registered command that fires).</p>
 *
 * 
 * @author fabriziocasillas
 * @version 0.1
 */
public class PlayerController extends Controller {

    /** Keyboard bindings associated with this player. */
    private final Bindings bindings;

    /** Maps command names to the actions they execute. */
    private final Map<String, Action> commands = new LinkedHashMap<>();

    /** Commands that repeat their actions while their keys are held. */
    private final Set<String> repeating = new HashSet<>();

    /** Keys that were held during the previous game tick. */
    private Set<String> wasHeld = new HashSet<>();

    /** Command currently waiting for a new key binding, if any. */
    private String rebinding;

    /**
     * Creates a PlayerController for a physical object.
     *
     * @param physical the physical object controlled by this player
     * @param input the input source used to retrieve currently held keys
     * @param bindings the keyboard bindings associated with this player
     */
    public PlayerController(Physical physical, Input input, Bindings bindings) {
        super(physical, input);
        this.bindings = bindings;
    }

    /**
     * Registers a command that executes once when its associated key
     * is newly pressed.
     *
     * @param command the name of the command to register
     * @param action the action associated with the command
     * @return this controller, allowing method chaining
     */
    public PlayerController on(String command, Action action) {
        commands.put(command, action);
        return this;
    }

    /**
     * Registers a command that executes every game tick while its
     * associated key remains held.
     *
     * @param command the name of the command to register
     * @param action the action associated with the command
     * @return this controller, allowing method chaining
     */
    public PlayerController onHeld(String command, Action action) {
        commands.put(command, action);
        repeating.add(command);
        return this;
    }

    /**
     * Returns the keyboard bindings associated with this player.
     *
     * @return this controller's bindings
     */
    public Bindings getBindings() {
        return bindings;
    }

    /**
     * Starts the key rebinding process for a command.
     * The next newly pressed key will be assigned to that command.
     *
     * @param command the name of the command whose key will be changed
     */
    public void startRebind(String command) {
        rebinding = command;
    }

    /**
     * Checks whether this controller is currently waiting for a new key
     * binding.
     *
     * @return true if a command is waiting to be rebound; false otherwise
     */
    public boolean isRebinding() {
        return rebinding != null;
    }

    /**
     * Retrieves the currently held keys and determines which registered
     * command should execute during the current game tick.
     *
     * <p>Newly pressed keys are identified by comparing the current
     * held-key set with the keys held during the previous tick.</p>
     *
     * <p>If rebinding is active, the next newly pressed key is assigned
     * to the requested command, and no gameplay action is returned.</p>
     *
     * <p>Otherwise, registered commands are checked in registration order.
     * A command executes if its key was newly pressed or if it is a
     * repeating command whose key is still held.</p>
     *
     * @return the action associated with the first triggered command,
     *         or null if no command should execute during this tick
     */
    @Override
    public Action action() {
        Set<String> held = input.getHeldKeys();
        Set<String> pressed = new HashSet<>(held);
        pressed.removeAll(wasHeld);
        wasHeld = new HashSet<>(held);

        if (rebinding != null) {
            if (!pressed.isEmpty()) {
                bindings.set(rebinding, pressed.iterator().next());
                rebinding = null;
            }
            return null;
        }

        for (Map.Entry<String, Action> e : commands.entrySet()) {
            String key = bindings.getKey(e.getKey());
            if (key == null) continue;

            boolean fires = pressed.contains(key)
                    || (repeating.contains(e.getKey()) && held.contains(key));

            if (fires) return e.getValue();
        }

        return null;
    }
}
