package src.Controller;

import src.Inputs.Input;
import src.Physical.Physical;

/**
 * Represents a controller of a physical object in the game.
 * Stores the physical object and defines the actions that can be performed on it.
 *
 * <p>This abstract class serves as a base for specific controller implementations,
 * such as user input controllers or npc movement. It defines the structure for
 *  handling actions based on commands.</p>
 *
 * @author thrinkler, fabriziocasillas
 * @version 0.15
 */
public abstract class Controller {

    protected final Physical physical;


    protected final Input input;



    /**
     * Creates a Controller for the specified Physical object without an Input source.
     *
     * @param physical the Physical object to control
     */
    protected Controller(Physical physical) {
        this(physical, null);
    }

    /**
     * Returns the action to perform in this tick.
     *
     * @return the action to execute, or null if the controller does nothing this tick
     */
    public abstract Action action();

    /**
     * Returns the Physical object controlled by this Controller.
     *
     * @return the controlled Physical object
     */
    public Physical getPhysical() {
        return physical;
    }

    /**
     * Creates a Controller with the specified Physical object and Input source.
     *
     * @param physical the Physical object to control
     * @param input the input source associated with the controller
     * @deprecated Kept for compatibility with older games.
     * Prefer {@link #Controller(Physical)} and manage Input in the subclass.
     */
    @Deprecated(since = "0.15", forRemoval = false)
    public Controller(Physical physical, Input input) {
        this.physical = physical;
        this.input = input;
    }
    //i actually never used deprecated before!! omg this is kinda exciting ngl also idk about the links thing xddd

    /**
     * Returns an action associated with the specified command.
     *
     * @param command the command used to determine the action
     * @return the corresponding action
     * @deprecated Kept for compatibility with older games.
     * Prefer {@link #action()}.
     */
    @Deprecated(since = "0.15", forRemoval = false)
    public Action action(String command) {
        return null;
    }


}

