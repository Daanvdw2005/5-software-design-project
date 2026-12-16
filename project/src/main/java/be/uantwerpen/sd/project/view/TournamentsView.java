package be.uantwerpen.sd.project.view;

import be.uantwerpen.sd.project.GameType;
import be.uantwerpen.sd.project.PairingStrat.PairingStrategy;
import be.uantwerpen.sd.project.Player;
import be.uantwerpen.sd.project.Tournament;
import be.uantwerpen.sd.project.controller.TournamentController;
import be.uantwerpen.sd.project.repository.Repository;
import be.uantwerpen.sd.project.repository.RepositoryEvent;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.function.Function;

// View (MVC): shows the tournaments and their registered players, and forwards user actions to the controller.
public class TournamentsView extends BorderPane implements PropertyChangeListener {
    private final TournamentController controller;
    private final Repository repository;

    private final TableView<Tournament> table = new TableView<>();
    private final TextField nameField = new TextField();
    private final ComboBox<GameType> gameTypeBox = new ComboBox<>();
    private final TextField roundsField = new TextField();
    private final DatePicker datePicker = new DatePicker();
    private final ComboBox<PairingStrategy> pairingBox = new ComboBox<>();
    private final TextField descriptionField = new TextField();

    // registered players of the selected tournament
    private final ListView<Player> registeredList = new ListView<>();
    private final ComboBox<Player> playerBox = new ComboBox<>();

    public TournamentsView(TournamentController controller, Repository repository) {
        this.controller = controller;
        this.repository = repository;

        setPadding(new Insets(10));
        setCenter(createTable());
        setRight(createPlayersPanel());
        setBottom(createForm());

        repository.addPropertyChangeListener(this);
        refresh();
        refreshChoices();
    }

    // Observer callback: tournaments change the table, players and game types change the choice boxes
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (evt.getNewValue() instanceof RepositoryEvent event) {
            switch (event) {
                case TOURNAMENT_ADDED, TOURNAMENT_UPDATED, TOURNAMENT_REMOVED -> refresh();
                case PLAYER_ADDED, PLAYER_UPDATED, PLAYER_REMOVED,
                     GAMETYPE_ADDED, GAMETYPE_UPDATED, GAMETYPE_REMOVED -> {
                    refreshChoices();
                    table.refresh(); // a renamed game type is shown in the table too
                }
                default -> { }
            }
        }
    }

    // Call this when the view is closed, so the Repository does not keep a reference to it
    public void dispose() {
        repository.removePropertyChangeListener(this);
    }

    private TableView<Tournament> createTable() {
        TableColumn<Tournament, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Tournament, String> gameTypeColumn = new TableColumn<>("Game type");
        gameTypeColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue().getGameType() == null ? "" : cell.getValue().getGameType().getName()));

        TableColumn<Tournament, String> roundsColumn = new TableColumn<>("Rounds");
        roundsColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue().getRounds().size() + " / " + cell.getValue().getNumberOfRounds()));

        TableColumn<Tournament, String> dateColumn = new TableColumn<>("Date");
        dateColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(String.valueOf(cell.getValue().getDate())));

        TableColumn<Tournament, String> pairingColumn = new TableColumn<>("Pairing");
        pairingColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue().getPairingStrategy() == null ? "" : cell.getValue().getPairingStrategy().getName()));

        TableColumn<Tournament, String> playersColumn = new TableColumn<>("Players");
        playersColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                String.valueOf(cell.getValue().getPlayers().size())));

        TableColumn<Tournament, String> descriptionColumn = new TableColumn<>("Description");
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

        table.getColumns().add(nameColumn);
        table.getColumns().add(gameTypeColumn);
        table.getColumns().add(roundsColumn);
        table.getColumns().add(dateColumn);
        table.getColumns().add(pairingColumn);
        table.getColumns().add(playersColumn);
        table.getColumns().add(descriptionColumn);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // selecting a row fills the form and shows the registered players
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldTournament, selected) -> {
            if (selected != null) {
                fillForm(selected);
            }
            showRegisteredPlayers(selected);
        });
        return table;
    }

    private VBox createPlayersPanel() {
        showNames(registeredList, Player::getName);
        showNames(playerBox, Player::getName);
        playerBox.setMaxWidth(Double.MAX_VALUE);
        registeredList.setPrefWidth(200);

        Button addPlayerButton = new Button("Register");
        addPlayerButton.setOnAction(e -> handlePlayers(() ->
                controller.addPlayerToTournament(selectedTournament(), playerBox.getValue())));

        Button removePlayerButton = new Button("Unregister");
        removePlayerButton.setOnAction(e -> handlePlayers(() ->
                controller.removePlayerFromTournament(selectedTournament(),
                        registeredList.getSelectionModel().getSelectedItem())));

        VBox panel = new VBox(8, new Label("Registered players"), registeredList,
                playerBox, new HBox(8, addPlayerButton, removePlayerButton));
        panel.setPadding(new Insets(0, 0, 0, 10));
        return panel;
    }

    private GridPane createForm() {
        showNames(gameTypeBox, GameType::getName);
        showNames(pairingBox, PairingStrategy::getName);
        pairingBox.getItems().setAll(controller.getPairingStrategies());

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.setPadding(new Insets(10, 0, 0, 0));

        form.addRow(0, new Label("Name"), nameField, new Label("Description"), descriptionField);
        form.addRow(1, new Label("Game type"), gameTypeBox, new Label("Pairing"), pairingBox);
        form.addRow(2, new Label("Number of rounds"), roundsField, new Label("Date"), datePicker);

        Button addButton = new Button("Add");
        addButton.setOnAction(e -> handle(() -> controller.addTournament(
                nameField.getText(), gameTypeBox.getValue(), roundsField.getText(),
                datePicker.getValue(), pairingBox.getValue(), descriptionField.getText())));

        Button updateButton = new Button("Save changes");
        updateButton.setOnAction(e -> handle(() -> controller.updateTournament(selectedTournament(),
                nameField.getText(), gameTypeBox.getValue(), roundsField.getText(),
                datePicker.getValue(), pairingBox.getValue(), descriptionField.getText())));

        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(e -> handle(() -> controller.removeTournament(selectedTournament())));

        Button clearButton = new Button("Clear");
        clearButton.setOnAction(e -> clearForm());

        Button demoButton = new Button("Load demo data");
        demoButton.setOnAction(e -> run(() -> controller.loadDemoData()));

        form.add(new HBox(8, addButton, updateButton, deleteButton, clearButton, demoButton), 0, 3, 4, 1);
        return form;
    }

    // Runs a controller action on the form; validation errors are shown as an Alert
    private void handle(Runnable action) {
        if (run(action)) {
            clearForm();
        }
    }

    // Same, but keeps the tournament selected so more players can be (un)registered
    private void handlePlayers(Runnable action) {
        if (run(action)) {
            showRegisteredPlayers(selectedTournament());
        }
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

    private void refresh() {
        Tournament selected = selectedTournament();
        table.getItems().setAll(controller.getTournaments());
        table.refresh(); // an updated tournament is the same object, so force the cells to redraw
        if (selected != null && table.getItems().contains(selected)) {
            table.getSelectionModel().select(selected); // keep the selection after an update
        }
    }

    // game types and players can change in the other tabs
    private void refreshChoices() {
        GameType chosenGameType = gameTypeBox.getValue();
        gameTypeBox.getItems().setAll(controller.getGameTypes());
        gameTypeBox.setValue(gameTypeBox.getItems().contains(chosenGameType) ? chosenGameType : null);

        Player chosenPlayer = playerBox.getValue();
        playerBox.getItems().setAll(controller.getPlayers());
        playerBox.setValue(playerBox.getItems().contains(chosenPlayer) ? chosenPlayer : null);

        registeredList.refresh();
    }

    private Tournament selectedTournament() {
        return table.getSelectionModel().getSelectedItem();
    }

    private void showRegisteredPlayers(Tournament tournament) {
        if (tournament == null) {
            registeredList.getItems().clear();
        } else {
            registeredList.getItems().setAll(tournament.getPlayers());
        }
    }

    private void fillForm(Tournament tournament) {
        nameField.setText(tournament.getName());
        gameTypeBox.setValue(tournament.getGameType());
        roundsField.setText(String.valueOf(tournament.getNumberOfRounds()));
        datePicker.setValue(tournament.getDate());
        descriptionField.setText(tournament.getDescription());
        // the list holds new strategy objects, so select the one with the same name
        pairingBox.setValue(pairingBox.getItems().stream()
                .filter(s -> tournament.getPairingStrategy() != null
                        && s.getName().equals(tournament.getPairingStrategy().getName()))
                .findFirst().orElse(null));
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        nameField.clear();
        gameTypeBox.setValue(null);
        roundsField.clear();
        datePicker.setValue(null);
        pairingBox.setValue(null);
        descriptionField.clear();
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
