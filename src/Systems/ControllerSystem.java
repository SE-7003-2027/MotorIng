
package src.Systems;

import src.Controller.Action;
import src.Controller.Controller;

import src.World.World;


import java.util.ArrayList;
import java.util.List;


/**
 * Game system responsible for updating controllers and executing their actions
 * on the corresponding Physical objects within the World.
 * 
 * Controllers are updated once per tick. Their returned Actions are executed
 * if they are not null.
 *
 * Changes to the controller collection are deferred until the end of each update
 * to avoid modifying the collection while iterating over it.
 *
 * @author fabriziocasillas
 * @version 0.11
 */
public class ControllerSystem implements GameSystem {

    /**
     * Controllers currently managed by this system.
     */
    private final List<Controller> controllers = new ArrayList<>();

    /**
     * Controllers waiting to be added at the end of the current update.
     */
    private final List<Controller> pendingAdd = new ArrayList<>();

    /**
     * Controllers waiting to be removed at the end of the current update.
     */
    private final List<Controller> pendingRemove = new ArrayList<>();

    /**
     * Creates an empty ControllerSystem.
     */
    public ControllerSystem() {

    }

    /**
     * Creates a ControllerSystem initialized with the specified controllers.
     *
     * @param controllers the initial controllers to manage
     */
    public ControllerSystem(List<Controller> controllers) {
        this.controllers.addAll(controllers);
    }

    /**
     * Schedules a controller to be added to this system.
     * The controller will be added at the end of the next update.
     *
     * @param controller the controller to add
     */
    public void add(Controller controller) {
        pendingAdd.add(controller);
    }

    /**
     * Schedules a controller to be removed from this system.
     * The controller will be removed at the end of the next update.
     *
     * @param controller the controller to remove
     */
    public void remove(Controller controller) {
        pendingRemove.add(controller);
    }

    /**
     * Updates all registered controllers and executes their resulting Actions.
     * Pending additions and removals are processed after all controllers
     * have been updated.
     *
     * @param world the World on which controller Actions are executed
     */
    @Override
    public void update(World world) {
        for (Controller controller : controllers) {
            Action action = controller.action();
            if (action != null) {
                action.execute(controller.getPhysical(), world);
            }
        }

        controllers.removeAll(pendingRemove);
        controllers.addAll(pendingAdd);

        pendingRemove.clear();
        pendingAdd.clear();
    }
}
