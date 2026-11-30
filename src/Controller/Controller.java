package src.Controller;

import src.Physical.Physical;

/**
 * Represents a controller of a physical object in the game.
 * Stores the physical object and defines the actions that can be performed on it.
 *
 * <p>This abstract class serves as a base for specific controller implementations,
 * such as user input controllers or npc movement. It defines the structure for
 *  handling actions based on commands.</p>
 *
 * @author thrinkler
 * @version 0.1
 */
public abstract class Controller {

    protected final Physical physical;



    public Controller(Physical physical) {
        this.physical = physical;
    }

    /**
     * Returns the action to perform in this tick.
     *
     * @return the action to execute, or null if the controller does nothing this tick
     */
    public abstract Action action();

    public Physical getPhysical() {
        return physical;
    }
}

