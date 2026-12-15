package be.uantwerpen.sd.project.view;

import be.uantwerpen.sd.project.GameType;
import be.uantwerpen.sd.project.ScoringRule;
import be.uantwerpen.sd.project.controller.GameTypeController;
import be.uantwerpen.sd.project.repository.Repository;
import be.uantwerpen.sd.project.repository.RepositoryEvent;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

// View (MVC): shows the game types and forwards user actions to the controller.
public class GameTypesView extends BorderPane implements PropertyChangeListener {
    private final GameTypeController controller;
    private final Repository repository;

    private final TableView<GameType> table = new TableView<>();
    private final TextField nameField = new TextField();
    private final TextField minPlayersField = new TextField();
    private final TextField maxPlayersField = new TextField();
    private final TextField winPointsField = new TextField();
    private final TextField drawPointsField = new TextField();
    private final TextField lossPointsField = new TextField();
    private final TextField descriptionField = new TextField();

    public GameTypesView(GameTypeController controller, Repository repository) {
        this.controller = controller;
        this.repository = repository;

        setPadding(new Insets(10));
        setCenter(createTable());
        setBottom(createForm());

        repository.addPropertyChangeListener(this);
        refresh();
    }

    // Observer callback: only react to game type events, ignore player events
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (evt.getNewValue() instanceof RepositoryEvent event) {
            switch (event) {
                case GAMETYPE_ADDED, GAMETYPE_UPDATED, GAMETYPE_REMOVED -> refresh();
                default -> { }
            }
        }
    }

    // Call this when the view is closed, so the Repository does not keep a reference to it
    public void dispose() {
        repository.removePropertyChangeListener(this);
    }

    private TableView<GameType> createTable() {
        TableColumn<GameType, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

        // these columns combine several values, so they are built with a lambda instead of PropertyValueFactory
        TableColumn<GameType, String> playersColumn = new TableColumn<>("Players per match");
        playersColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue().getMinPlayers() + " - " + cell.getValue().getMaxPlayers()));

        TableColumn<GameType, String> pointsColumn = new TableColumn<>("Points (win / draw / loss)");
        pointsColumn.setCellValueFactory(cell -> {
            ScoringRule rule = cell.getValue().getScoringRule();
            return new ReadOnlyStringWrapper(
                    rule.GetWinPoints() + " / " + rule.GetDrawPoints() + " / " + rule.GetLossPoints());
        });

        TableColumn<GameType, String> descriptionColumn = new TableColumn<>("Description");
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

        table.getColumns().add(nameColumn);
        table.getColumns().add(playersColumn);
        table.getColumns().add(pointsColumn);
        table.getColumns().add(descriptionColumn);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // selecting a row fills the form, so it can be edited
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldGameType, selected) -> {
            if (selected != null) {
                fillForm(selected);
            }
        });
        return table;
    }

    private GridPane createForm() {
        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.setPadding(new Insets(10, 0, 0, 0));

        form.addRow(0, new Label("Name"), nameField, new Label("Description"), descriptionField);
        form.addRow(1, new Label("Min players"), minPlayersField, new Label("Max players"), maxPlayersField);
        form.addRow(2, new Label("Win points"), winPointsField, new Label("Draw points"), drawPointsField);
        form.addRow(3, new Label("Loss points"), lossPointsField);

        Button addButton = new Button("Add");
        addButton.setOnAction(e -> handle(() -> controller.addGameType(
                nameField.getText(), minPlayersField.getText(), maxPlayersField.getText(),
                winPointsField.getText(), drawPointsField.getText(), lossPointsField.getText(),
                descriptionField.getText())));

        Button updateButton = new Button("Save changes");
        updateButton.setOnAction(e -> handle(() -> controller.updateGameType(selectedGameType(),
                nameField.getText(), minPlayersField.getText(), maxPlayersField.getText(),
                winPointsField.getText(), drawPointsField.getText(), lossPointsField.getText(),
                descriptionField.getText())));

        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(e -> handle(() -> controller.removeGameType(selectedGameType())));

        Button clearButton = new Button("Clear");
        clearButton.setOnAction(e -> clearForm());

        form.add(new HBox(8, addButton, updateButton, deleteButton, clearButton), 0, 4, 4, 1);
        return form;
    }

    // Runs a controller action; validation errors from the controller are shown as an Alert
    private void handle(Runnable action) {
        try {
            action.run();
            clearForm();
        } catch (IllegalArgumentException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, e.getMessage());
            alert.setHeaderText("Invalid input");
            alert.showAndWait();
        }
    }

    private void refresh() {
        table.getItems().setAll(controller.getGameTypes());
        table.refresh(); // an updated game type is the same object, so force the cells to redraw
    }

    private GameType selectedGameType() {
        return table.getSelectionModel().getSelectedItem();
    }

    private void fillForm(GameType gameType) {
        nameField.setText(gameType.getName());
        minPlayersField.setText(String.valueOf(gameType.getMinPlayers()));
        maxPlayersField.setText(String.valueOf(gameType.getMaxPlayers()));
        winPointsField.setText(String.valueOf(gameType.getScoringRule().GetWinPoints()));
        drawPointsField.setText(String.valueOf(gameType.getScoringRule().GetDrawPoints()));
        lossPointsField.setText(String.valueOf(gameType.getScoringRule().GetLossPoints()));
        descriptionField.setText(gameType.getDescription());
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        nameField.clear();
        minPlayersField.clear();
        maxPlayersField.clear();
        winPointsField.clear();
        drawPointsField.clear();
        lossPointsField.clear();
        descriptionField.clear();
    }
}
