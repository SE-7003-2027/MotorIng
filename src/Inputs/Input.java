package src.Inputs;

import java.util.Set;

public interface Input {
    public abstract String getInput();

    /** Next queued command; by default, the same as getInput(). */
    default String getNextCommand() {
        return getInput();
    }

}
