package be.uantwerpen.sd.project.view;

import be.uantwerpen.sd.project.Round;
import be.uantwerpen.sd.project.Standing.Standing;
import be.uantwerpen.sd.project.Tournament;
import be.uantwerpen.sd.project.controller.StandingsController;
import be.uantwerpen.sd.project.repository.Repository;
import be.uantwerpen.sd.project.repository.RepositoryEvent;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.function.Function;


// View (MVC): shows the standings of a tournament
public class StandingsView extends BorderPane implements PropertyChangeListener {
    private final StandingsController controller;
    private final Repository repository;

    private final ComboBox<Tournament> tournamentBox = new ComboBox<>();
    private final ComboBox<Round> roundBox = new ComboBox<>();
    private final Label statusLabel = new Label("No tournament selected");
    private final TableView<Standing> table = new TableView<>();

    public StandingsView(StandingsController controller, Repository repository) {
        this.controller = controller;
        this.repository = repository;

        setPadding(new Insets(10));
        setTop(createTopBar());
        setCenter(createTable());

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

    // Step 3: tournament selector, round selector and status label
    private HBox createTopBar() {
        tournamentBox.setPrefWidth(220);
        showNames(tournamentBox, Tournament::getName);

        roundBox.setPrefWidth(150);
        showNames(roundBox, round -> round == null ? "Current standings" : "Round " + round.getNumber());

        tournamentBox.getSelectionModel().selectedItemProperty().addListener((obs, oldTournament, selected) -> {
            updateRoundBox(selected);
            showStandings(selected, roundBox.getValue());
        });

        roundBox.getSelectionModel().selectedItemProperty().addListener((obs, oldRound, selectedRound) ->
                showStandings(tournamentBox.getValue(), selectedRound));

        HBox topBar = new HBox(10,
                new Label("Tournament"), tournamentBox,
                new Label("Round"), roundBox,
                statusLabel);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(0, 0, 10, 0));
        return topBar;
    }

    // Step 4: standings table
    private TableView<Standing> createTable() {
        TableColumn<Standing, String> rankColumn = new TableColumn<>("#");
        rankColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                String.valueOf(table.getItems().indexOf(cell.getValue()) + 1)));

        TableColumn<Standing, String> playerColumn = new TableColumn<>("Player");
        playerColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue().getPlayer().getName()));

        TableColumn<Standing, Integer> pointsColumn = new TableColumn<>("Points");
        pointsColumn.setCellValueFactory(new PropertyValueFactory<>("points"));

        TableColumn<Standing, Integer> playedColumn = new TableColumn<>("Played");
        playedColumn.setCellValueFactory(new PropertyValueFactory<>("matchesPlayed"));

        TableColumn<Standing, Integer> winsColumn = new TableColumn<>("W");
        winsColumn.setCellValueFactory(new PropertyValueFactory<>("wins"));

        TableColumn<Standing, Integer> drawsColumn = new TableColumn<>("D");
        drawsColumn.setCellValueFactory(new PropertyValueFactory<>("draws"));

        TableColumn<Standing, Integer> lossesColumn = new TableColumn<>("L");
        lossesColumn.setCellValueFactory(new PropertyValueFactory<>("losses"));

        table.getColumns().addAll(List.of(
                rankColumn, playerColumn, pointsColumn, playedColumn, winsColumn, drawsColumn, lossesColumn
        ));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("No standings available"));
        return table;
    }

    private void refresh() {
        Tournament selectedTournament = tournamentBox.getValue();
        Round selectedRound = roundBox.getValue();

        tournamentBox.getItems().setAll(controller.getTournaments());
        if (selectedTournament != null && tournamentBox.getItems().contains(selectedTournament)) {
            tournamentBox.getSelectionModel().select(selectedTournament);
        }

        updateRoundBox(tournamentBox.getValue());
        if (selectedRound != null) {
            roundBox.getItems().stream()
                    .filter(r -> r != null && r.getNumber() == selectedRound.getNumber())
                    .findFirst()
                    .ifPresent(r -> roundBox.getSelectionModel().select(r));
        }

        showStandings(tournamentBox.getValue(), roundBox.getValue());
    }

    private void updateRoundBox(Tournament tournament) {
        roundBox.getItems().clear();
        roundBox.getItems().add(null);
        if (tournament != null) {
            roundBox.getItems().addAll(tournament.getRounds());
        }
        roundBox.getSelectionModel().selectFirst();
    }

    private void showStandings(Tournament tournament, Round round) {
        if (tournament == null) {
            table.getItems().clear();
            statusLabel.setText("No tournament selected");
            return;
        }

        if (round == null) {
            table.getItems().setAll(controller.getStandings(tournament));
            statusLabel.setText("Standings of " + tournament.getName());
        } else {
            table.getItems().setAll(controller.getStandingsAfterRound(tournament, round.getNumber()));
            statusLabel.setText("Standings of " + tournament.getName() + " after Round " + round.getNumber());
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
                if (empty) {
                    setText("");
                } else {
                    setText(toName.apply(item));
                }
            }
        };
    }
}