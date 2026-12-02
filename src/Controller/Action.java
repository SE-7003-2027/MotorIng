package src.Controller;

import src.Physical.Physical;
import src.World.World;

/**
 * Represents an action that can be performed on a physical object.
 *
 * <p>This abstract class serves as a base for specific action implementations,
 * such as translation or rotation. Each action knows how to apply itself
 * to the world.</p>
 *
 * @author thrinkler, fabriziocasillas
 * @version 0.2
 */
public abstract class Action {

    /**
     * Applies this action to the world on behalf of the given actor.
     *
     * @param actor the physical object performing the action
     * @param world the world in which the action takes place
     */
    public abstract void execute(Physical actor, World world);
}