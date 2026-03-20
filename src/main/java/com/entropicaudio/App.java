package com.entropicaudio;

import atlantafx.base.theme.PrimerDark;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {
        Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());

        // Pre-load the main scene so it's ready the moment boot finishes.
        var loader = new FXMLLoader(getClass().getResource("/views/MainView.fxml"));
        Parent mainRoot = loader.load();
        Scene mainScene = new Scene(mainRoot, 800, 480);

        // Boot scene calls onComplete when its fade-to-black finishes.
        BootScene boot = new BootScene(800, 480,
                () -> Platform.runLater(() -> primaryStage.setScene(mainScene)));

        primaryStage.setTitle("Via");
        primaryStage.setScene(boot.getScene());
        primaryStage.show();
    }

    static void main(String[] args) {
        launch(args);
    }
}