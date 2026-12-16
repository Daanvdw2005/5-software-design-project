package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.controller.GameTypeController;
import be.uantwerpen.sd.project.controller.PlayerController;
import be.uantwerpen.sd.project.controller.RoundController;
import be.uantwerpen.sd.project.controller.StandingsController;
import be.uantwerpen.sd.project.controller.TournamentController;
import be.uantwerpen.sd.project.repository.Repository;
import be.uantwerpen.sd.project.view.GameTypesView;
import be.uantwerpen.sd.project.view.PlayersView;
import be.uantwerpen.sd.project.view.RoundView;
import be.uantwerpen.sd.project.view.StandingsView;
import be.uantwerpen.sd.project.view.TournamentsView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class ViewApp extends Application {
    private PlayersView playersView;
    private GameTypesView gameTypesView;
    private TournamentsView tournamentsView;
    private RoundView roundView;
    private StandingsView standingsView;

    @Override
    public void start(Stage stage) {
        Repository repository = Repository.getInstance();
        playersView = new PlayersView(new PlayerController(repository), repository);
        gameTypesView = new GameTypesView(new GameTypeController(repository), repository);
        tournamentsView = new TournamentsView(new TournamentController(repository), repository);
        roundView = new RoundView(new RoundController(repository), repository);
        standingsView = new StandingsView(new StandingsController(repository), repository);

        // one tab per part of the app
        Tab playersTab = new Tab("Players", playersView);
        playersTab.setClosable(false);
        Tab gameTypesTab = new Tab("Game Types", gameTypesView);
        gameTypesTab.setClosable(false);
        Tab tournamentsTab = new Tab("Tournaments", tournamentsView);
        tournamentsTab.setClosable(false);
        Tab roundsTab = new Tab("Rounds", roundView);
        roundsTab.setClosable(false);
        Tab standingsTab = new Tab("Standings", standingsView);
        standingsTab.setClosable(false);
        TabPane tabs = new TabPane(playersTab, gameTypesTab, tournamentsTab, roundsTab, standingsTab);

        stage.setTitle("Board Game Tournament Manager");
        stage.setScene(new Scene(tabs, 1000, 600));
        stage.show();
    }

    @Override
    public void stop() {
        playersView.dispose();
        gameTypesView.dispose();
        tournamentsView.dispose();
        roundView.dispose();
        standingsView.dispose();
    }

    public static void main(String[] args) {
        launch(args);
    }
}