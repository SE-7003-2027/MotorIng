
package src.Systems;

import src.Controller.Action;
import src.Controller.Controller;

import src.World.World;


import java.util.ArrayList;
import java.util.List;

/**
 * Executes controller actions and applies them to the world.
 * @author fabriziocasillas
 * @version 0.1
 */
public class ControllerSystem implements GameSystem {

    private final List<Controller> controllers = new ArrayList<>();
    private final List<Controller> pendingAdd = new ArrayList<>();
    private final List<Controller> pendingRemove = new ArrayList<>();

    public ControllerSystem(List<Controller> controllers) {
        this.controllers.addAll(controllers);
    }

    public void add(Controller controller) {
        pendingAdd.add(controller);
    }

    public void remove(Controller controller) {
        pendingRemove.add(controller);
    }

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
