package src.Controller;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Maps player commands to keyboard keys.
 * Each player can have independent bindings.
 * A key can be assigned to only one command per Bindings instance.
 *
 * @author fabriziocasillas
 * @version 0.1
 */
public class Bindings {

    private final Map<String, String> keyByCommand = new LinkedHashMap<>();

    /**
     * Assigns a key to a command, removing any previous assignment of that key.
     *
     * @param command the command to bind
     * @param key the key assigned to the command
     * @return this Bindings instance
     */
    public Bindings set(String command, String key) {
        String k = key.toUpperCase();
        keyByCommand.values().removeIf(k::equals);
        keyByCommand.put(command, k);
        return this;
    }

    /**
     * Returns the key assigned to a command.
     *
     * @param command the command to look up
     * @return the assigned key, or null if unbound
     */
    public String getKey(String command) {
        return keyByCommand.get(command);
    }

    /**
     * Creates an independent copy of these bindings.
     *
     * @return a copy of this Bindings instance
     */
    public Bindings copy() {
        Bindings b = new Bindings();
        b.keyByCommand.putAll(keyByCommand);
        return b;
    }

    /**
     * Creates the default WASD keyboard layout.
     *
     * @return WASD bindings
     */
    public static Bindings wasd() {
        return new Bindings().set("UP", "W").set("DOWN", "S")
                             .set("LEFT", "A").set("RIGHT", "D").set("JUMP", "SPACE");
    }

    /**
     * Creates the default arrow-key layout.
     *
     * @return arrow-key bindings
     */
    public static Bindings arrows() {
        return new Bindings().set("UP", "UP").set("DOWN", "DOWN")
                             .set("LEFT", "LEFT").set("RIGHT", "RIGHT").set("JUMP", "ENTER");
    }
}