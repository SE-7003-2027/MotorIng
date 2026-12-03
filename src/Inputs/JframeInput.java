package src.Inputs;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashSet;
import java.util.Set;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.Locale;


public class JframeInput implements Input, KeyListener {

    // Written by the Swing thread, read by the game loop thread.
    private final Set<Integer> pressedKeys = ConcurrentHashMap.newKeySet();

    private final Queue<String> platformerInputs = new ConcurrentLinkedQueue<>();

    @Override
    public String getInput() {
        if (pressedKeys.contains(KeyEvent.VK_W) || pressedKeys.contains(KeyEvent.VK_UP)) {
            return "W";
        }
        if (pressedKeys.contains(KeyEvent.VK_S) || pressedKeys.contains(KeyEvent.VK_DOWN)) {
            return "S";
        }
        if (pressedKeys.contains(KeyEvent.VK_A) || pressedKeys.contains(KeyEvent.VK_LEFT)) {
            return "A";
        }
        if (pressedKeys.contains(KeyEvent.VK_D) || pressedKeys.contains(KeyEvent.VK_RIGHT)) {
            return "D";
        }
        if (pressedKeys.contains(KeyEvent.VK_SPACE)) {
            return "SPACE";
        }
        return "";
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        boolean newPress = pressedKeys.add(e.getKeyCode());

        if (!newPress) {
            return;
        }

        switch (e.getKeyCode()) {
            case KeyEvent.VK_A, KeyEvent.VK_LEFT ->
                    platformerInputs.offer("A");
            case KeyEvent.VK_D, KeyEvent.VK_RIGHT ->
                    platformerInputs.offer("D");
            case KeyEvent.VK_SPACE ->
                    platformerInputs.offer("SPACE");
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        pressedKeys.remove(e.getKeyCode());
    }

    public String getNextCommand() {
        String command = platformerInputs.poll();
        return command == null ? "" : command;
    }


     /** Locale-independent key name (getKeyText changes with the system language). */
    private static String keyName(int code) {
        return switch (code) {
            case KeyEvent.VK_UP -> "UP";
            case KeyEvent.VK_DOWN -> "DOWN";
            case KeyEvent.VK_LEFT -> "LEFT";
            case KeyEvent.VK_RIGHT -> "RIGHT";
            case KeyEvent.VK_SPACE -> "SPACE";
            case KeyEvent.VK_ENTER -> "ENTER";
            case KeyEvent.VK_SHIFT -> "SHIFT";
            case KeyEvent.VK_CONTROL -> "CTRL";
            case KeyEvent.VK_ESCAPE -> "ESCAPE";
            default -> KeyEvent.getKeyText(code).toUpperCase(Locale.ROOT);
        };
    }

    /**
     * so the keys are hardcoded wich is yopu know, bad!, and we are usingthe real names
     * WASD and SPACE in get {@link #getInput()}, arrow keys
     * are NOT mapped to WASD, so two players can use different keys.
     */
    @Override
    public Set<String> getHeldKeys() {
        Set<String> held = new HashSet<>();
        for (int code : pressedKeys) {
            held.add(keyName(code));
        }
        return held;
    }
    /** Forgets all held keys (call when the window loses focus). */
    public void clear() {
        pressedKeys.clear();
    }



}
