package src.Inputs;

import java.util.Set;

public interface Input {
    String getInput();

    default String getNextCommand() { return getInput(); }

    /** All keys/buttons currently held, uppercase (e.g. "A", "SPACE", "PAD1_A"). */
    default Set<String> getHeldKeys() {
        String k = getInput();
        return (k == null || k.isEmpty()) ? Set.of() : Set.of(k.toUpperCase());
    }
}
