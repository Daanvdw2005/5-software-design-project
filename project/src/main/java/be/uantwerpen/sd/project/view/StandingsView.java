package be.uantwerpen.sd.project.view;

import be.uantwerpen.sd.project.Tournament;
import be.uantwerpen.sd.project.controller.StandingsController;
import be.uantwerpen.sd.project.repository.Repository;
import be.uantwerpen.sd.project.repository.RepositoryEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.function.Function;


// View (MVC): shows the standings of a tournament
public class StandingsView extends BorderPane implements PropertyChangeListener {
    private final StandingsController controller;
    private final Repository repository;

    private final ComboBox<Tournament> tournamentBox = new ComboBox<>();
    private final Label statusLabel = new Label("No tournament selected");

    public StandingsView(StandingsController controller, Repository repository) {
        this.controller = controller;
        this.repository = repository;

        setPadding(new Insets(10));
        setTop(createTopBar());

        repository.addPropertyChangeListener(this);
        refresh();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (evt.getNewValue() instanceof RepositoryEvent event) {
            switch (event) {
                case TOURNAMENT_ADDED, TOURNAMENT_UPDATED, TOURNAMENT_REMOVED -> refresh();
                default -> { }
            }
        }
    }

    public void dispose() {
        repository.removePropertyChangeListener(this);
    }

    // Step 3: tournament selector and status label
    private HBox createTopBar() {
        tournamentBox.setPrefWidth(220);
        showNames(tournamentBox, Tournament::getName);

        tournamentBox.getSelectionModel().selectedItemProperty().addListener((obs, oldTournament, selected) ->
                showStandings(selected));

        HBox topBar = new HBox(10, new Label("Tournament"), tournamentBox, statusLabel);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(0, 0, 10, 0));
        return topBar;
    }

    private void refresh() {
        Tournament selected = tournamentBox.getValue();
        tournamentBox.getItems().setAll(controller.getTournaments());
        if (selected != null && tournamentBox.getItems().contains(selected)) {
            tournamentBox.getSelectionModel().select(selected);
        }
        showStandings(tournamentBox.getValue());
    }

    private void showStandings(Tournament tournament) {
        if (tournament == null) {
            statusLabel.setText("No tournament selected");
        } else {
            statusLabel.setText("Standings of " + tournament.getName());
        }
    }

    private <T> void showNames(ComboBox<T> box, Function<T, String> toName) {
        box.setCellFactory(list -> nameCell(toName));
        box.setButtonCell(nameCell(toName));
    }

    private <T> ListCell<T> nameCell(Function<T, String> toName) {
        return new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : toName.apply(item));
            }
        };
    }
}