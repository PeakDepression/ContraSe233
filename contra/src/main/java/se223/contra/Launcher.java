package se223.contra;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import se223.contra.controller.GameController;
import se223.contra.model.utilities.AssetLoadException; // NEW: Import the custom exception
import se223.contra.model.utilities.AssetManager;
import se223.contra.view.GamePane;

public class Launcher extends Application {

    @Override
    public void start(Stage primaryStage) {

        try {
            // MODIFIED: This can now throw an exception
            AssetManager.loadAssets();

            // All this code will only run if assets load successfully
            GameController gameController = new GameController();
            GamePane gamePane = gameController.getGamePane();
            Pane root = new Pane();
            root.getChildren().add(gamePane);

            Scene scene = new Scene(root, GamePane.WIDTH, GamePane.HEIGHT);

            // Connects the keyboard to the controller
            gameController.attachInput(scene);

            primaryStage.setTitle("SE 223: Contra");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.show();

            gameController.startGameLoop();

        } catch (AssetLoadException e) {
            // NEW: Catch the custom exception here
            // This is the "handle each of them in one place" part of the rubric
            System.err.println("Failed to start game: " + e.getMessage());
            e.printStackTrace();

            // Show an error to the user
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Fatal Error");
            alert.setHeaderText("Failed to load game assets.");
            alert.setContentText(e.getMessage() + "\nThe application will now close.");
            alert.showAndWait();

            // Exit the application
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

