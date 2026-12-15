package be.uantwerpen.sd.project.view;

import be.uantwerpen.sd.project.Round;
import be.uantwerpen.sd.project.Tournament;
import be.uantwerpen.sd.project.controller.RoundController;
import be.uantwerpen.sd.project.repository.Repository;
import be.uantwerpen.sd.project.repository.RepositoryEvent;
import be.uantwerpen.sd.project.Match;
import be.uantwerpen.sd.project.Player;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.function.Function;

// View (MVC): shows rounds and matches of a tournament, and forwards user actions to the controller.
public class RoundView extends BorderPane implements PropertyChangeListener {
    private final RoundController controller;
    private final Repository repository;

    private final ListView<Match> matchList = new ListView<>();
    private final ComboBox<Player> winnerBox = new ComboBox<>();

    private final ComboBox<Tournament> tournamentBox = new ComboBox<>();
    private final Label statusLabel = new Label("No tournament selected");
    private final ListView<Round> roundList = new ListView<>();

    public RoundView(RoundController controller, Repository repository) {
        this.controller = controller;
        this.repository = repository;

        setPadding(new Insets(10));
        setTop(createTopBar());
        setLeft(createRoundsPanel());
        setCenter(createMatchesPanel());
        setBottom(createResultBar());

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

    // Call this when the view is closed, so the Repository does not keep a reference to it
    public void dispose() {
        repository.removePropertyChangeListener(this);
    }

    // Step 2: tournament selector, generate button and status label
    private HBox createTopBar() {
        showNames(tournamentBox, Tournament::getName);
        tournamentBox.setPrefWidth(220);

        Button generateButton = new Button("Generate next round");
        generateButton.setOnAction(e -> run(() -> {
            Round generated = controller.generateRound(selectedTournament());
            roundList.getSelectionModel().select(generated);
        }));

        tournamentBox.getSelectionModel().selectedItemProperty().addListener((obs, oldTournament, selected) ->
                updateTournamentDetails(selected));

        HBox topBar = new HBox(10, new Label("Tournament"), tournamentBox, generateButton, statusLabel);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(0, 0, 10, 0));
        return topBar;
    }

    // Step 3: list of rounds on the left
    private VBox createRoundsPanel() {
        showNames(roundList, round -> "Round " + round.getNumber());
        roundList.setPrefWidth(180);

        VBox panel = new VBox(8, new Label("Rounds"), roundList);
        panel.setPadding(new Insets(0, 10, 0, 0));
        return panel;
    }

    private VBox createMatchesPanel() {
        showNames(matchList, this::describeMatch);

        VBox panel = new VBox(8, new Label("Matches"), matchList);

        roundList.getSelectionModel().selectedItemProperty().addListener((obs,oldRound, round) ->{
            if (round == null) {
                matchList.getItems().clear();
            }
            else {
                matchList.getItems().setAll(round.getMatches());
            }
        });

        panel.setPadding(new Insets(0, 10, 0, 0));
        return panel;
    }

    private HBox createResultBar() {
        showNames(winnerBox, Player::getName);

        Button winnerButton = new Button("Set winner");
        winnerButton.setOnAction(e -> run(() ->
                controller.setWinner(selectedTournament(), selectedMatch(), winnerBox.getValue())));

        Button drawButton = new Button("Draw");
        drawButton.setOnAction(e -> run(() ->
                controller.setDraw(selectedTournament(), selectedMatch())));

        matchList.getSelectionModel().selectedItemProperty().addListener((obs, oldMatch, match) -> {
            if (match == null) {
                winnerBox.getItems().clear();
            } else {
                winnerBox.getItems().setAll(match.getPlayers());
            }
        });

        HBox bar = new HBox(10, new Label("Winner"), winnerBox, winnerButton, drawButton);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 0, 0, 0));   // 10 pixels ruimte bovenaan
        return bar;
    }

    private void refresh() {
        Tournament selected = selectedTournament();
        Round selectedRound = roundList.getSelectionModel().getSelectedItem();
        int selectedMatchIndex = matchList.getSelectionModel().getSelectedIndex();

        tournamentBox.getItems().setAll(controller.getTournaments());
        if (selected != null && tournamentBox.getItems().contains(selected)) {
            tournamentBox.getSelectionModel().select(selected);
        }
        updateTournamentDetails(selectedTournament());
        if (selectedRound != null) {
            roundList.getItems().stream()
                    .filter(r -> r.getNumber() == selectedRound.getNumber())
                    .findFirst()
                    .ifPresent(r -> roundList.getSelectionModel().select(r));
        }

        if (selectedMatchIndex >= 0 && selectedMatchIndex < matchList.getItems().size()) {
            matchList.getSelectionModel().select(selectedMatchIndex);
        }
    }

    private void updateTournamentDetails(Tournament tournament) {
        List<Round> rounds = controller.getRounds(tournament);
        roundList.getItems().setAll(rounds);

        if (tournament == null) {
            statusLabel.setText("No tournament selected");
        } else if (rounds.isEmpty()) {
            statusLabel.setText("No rounds yet");
        } else if (controller.isFinished(tournament)) {
            statusLabel.setText("Finished");
        } else {
            statusLabel.setText("Round " + rounds.size() + " of " + tournament.getNumberOfRounds());
        }
    }

    private Tournament selectedTournament() {
        return tournamentBox.getSelectionModel().getSelectedItem();
    }

    private Match selectedMatch() {
        return matchList.getSelectionModel().getSelectedItem();
    }

    private String describeMatch(Match match) {
        // deel 1: namen
        String namen = "";
        for (Player p : match.getPlayers()) {
            if (!namen.isEmpty()) {
                namen += " vs ";
            }
            namen += p.getName();
        }

        String resultaat;
        if (match.getPlayers().size() == 1) {
            resultaat = "Bye";
        } else if (!match.isPlayed()) {
            resultaat = "Not played";
        } else if (match.isDraw()) {
            resultaat = "Draw";
        } else {
            resultaat = "Winner: " + match.getWinner().getName();
        }

        return namen + " — " + resultaat;
    }


    private boolean run(Runnable action) {
        try {
            action.run();
            return true;
        } catch (IllegalArgumentException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, e.getMessage());
            alert.setHeaderText("Invalid input");
            alert.showAndWait();
            return false;
        }
    }

    // ComboBox/ListView show toString() by default; show a readable name instead
    private static <T> void showNames(ComboBox<T> box, Function<T, String> name) {
        box.setCellFactory(list -> nameCell(name));
        box.setButtonCell(nameCell(name));
    }

    private static <T> void showNames(ListView<T> list, Function<T, String> name) {
        list.setCellFactory(l -> nameCell(name));
    }

    private static <T> ListCell<T> nameCell(Function<T, String> name) {
        return new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : name.apply(item));
            }
        };
    }
}