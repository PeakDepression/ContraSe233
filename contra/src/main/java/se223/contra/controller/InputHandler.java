package se223.contra.controller;

import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import java.util.HashSet;
import java.util.Set;

public class InputHandler {

    private final GameController controller;
    private final Set<KeyCode> pressedKeys = new HashSet<>();

    public InputHandler(GameController controller) {
        this.controller = controller;
    }

    public void attach(Scene scene) {
        scene.setOnKeyPressed(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                if (!pressedKeys.contains(event.getCode())) {
                    pressedKeys.add(event.getCode());
                    controller.handleKeyPressed(event.getCode());
                }
            }
        });

        scene.setOnKeyReleased(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                pressedKeys.remove(event.getCode());
                controller.handleKeyReleased(event.getCode());
            }
        });
    }

    /** Allows polling of held keys every frame */
    public boolean isKeyPressed(KeyCode code) {
        return pressedKeys.contains(code);
    }
}