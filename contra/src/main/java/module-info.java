module se223.contra {
    // These are for JavaFX
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;

    // This is for the logger
    requires java.logging;

    // Open resource packages
    opens se223.contra.stage;
    opens se223.contra.character;
    opens se223.contra.Boss;
    opens se223.contra.enemy;

    exports se223.contra;
    exports se223.contra.controller;
    exports se223.contra.model.characters;
    exports se223.contra.model.effects;
    exports se223.contra.model.utilities;
    exports se223.contra.view;
    exports se223.contra.model.stage;

    // This still exports the package, which is fine
    exports se223.contra.model.enemies;
}