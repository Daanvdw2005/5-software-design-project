package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.controller.PlayerController;
import be.uantwerpen.sd.project.repository.Repository;
import be.uantwerpen.sd.project.view.PlayersView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class ViewApp extends Application {
    private PlayersView playersView;

    @Override
    public void start(Stage stage) {
        Repository repository = Repository.getInstance();
        playersView = new PlayersView(new PlayerController(repository), repository);

        // one tab per part of the app; Game Types, Tournaments, ... get added here later
        Tab playersTab = new Tab("Players", playersView);
        playersTab.setClosable(false);
        TabPane tabs = new TabPane(playersTab);

        stage.setTitle("Board Game Tournament Manager");
        stage.setScene(new Scene(tabs, 800, 500));
        stage.show();
    }

    @Override
    public void stop() {
        playersView.dispose();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
