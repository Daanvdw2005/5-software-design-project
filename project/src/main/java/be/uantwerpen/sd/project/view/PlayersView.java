package be.uantwerpen.sd.project.view;

import be.uantwerpen.sd.project.Player;
import be.uantwerpen.sd.project.controller.PlayerController;
import be.uantwerpen.sd.project.repository.Repository;
import be.uantwerpen.sd.project.repository.RepositoryEvent;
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

// View (MVC): shows the players and forwards user actions to the controller.
public class PlayersView extends BorderPane implements PropertyChangeListener {
    private final PlayerController controller;
    private final Repository repository;

    private final TableView<Player> table = new TableView<>();
    private final TextField nameField = new TextField();
    private final TextField skillLevelField = new TextField();
    private final TextField descriptionField = new TextField();
    private final TextField ageField = new TextField();

    public PlayersView(PlayerController controller, Repository repository) {
        this.controller = controller;
        this.repository = repository;

        setPadding(new Insets(10));
        setCenter(createTable());
        setBottom(createForm());

        repository.addPropertyChangeListener(this);
        refresh();
    }

    // Observer callback: only react to player events, ignore game type events
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (evt.getNewValue() instanceof RepositoryEvent event) {
            switch (event) {
                case PLAYER_ADDED, PLAYER_UPDATED, PLAYER_REMOVED -> refresh();
                default -> { }
            }
        }
    }

    // Call this when the view is closed, so the Repository does not keep a reference to it
    public void dispose() {
        repository.removePropertyChangeListener(this);
    }

    private TableView<Player> createTable() {
        // PropertyValueFactory("name") calls getName() on each Player
        TableColumn<Player, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Player, Integer> skillColumn = new TableColumn<>("Skill level");
        skillColumn.setCellValueFactory(new PropertyValueFactory<>("skillLevel"));
        TableColumn<Player, Integer> ageColumn = new TableColumn<>("Age");
        ageColumn.setCellValueFactory(new PropertyValueFactory<>("age"));
        TableColumn<Player, String> descriptionColumn = new TableColumn<>("Description");
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

        table.getColumns().add(nameColumn);
        table.getColumns().add(skillColumn);
        table.getColumns().add(ageColumn);
        table.getColumns().add(descriptionColumn);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // selecting a row fills the form, so it can be edited
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldPlayer, selected) -> {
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

        form.addRow(0, new Label("Name"), nameField, new Label("Skill level"), skillLevelField);
        form.addRow(1, new Label("Age"), ageField, new Label("Description"), descriptionField);

        Button addButton = new Button("Add");
        addButton.setOnAction(e -> handle(() -> controller.addPlayer(
                nameField.getText(), skillLevelField.getText(), descriptionField.getText(), ageField.getText())));

        Button updateButton = new Button("Save changes");
        updateButton.setOnAction(e -> handle(() -> controller.updatePlayer(selectedPlayer(),
                nameField.getText(), skillLevelField.getText(), descriptionField.getText(), ageField.getText())));

        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(e -> handle(() -> controller.removePlayer(selectedPlayer())));

        Button clearButton = new Button("Clear");
        clearButton.setOnAction(e -> clearForm());

        form.add(new HBox(8, addButton, updateButton, deleteButton, clearButton), 0, 2, 4, 1);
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
        table.getItems().setAll(controller.getPlayers());
        table.refresh(); // an updated player is the same object, so force the cells to redraw
    }

    private Player selectedPlayer() {
        return table.getSelectionModel().getSelectedItem();
    }

    private void fillForm(Player player) {
        nameField.setText(player.getName());
        skillLevelField.setText(String.valueOf(player.getSkillLevel()));
        ageField.setText(String.valueOf(player.getAge()));
        descriptionField.setText(player.getDescription());
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        nameField.clear();
        skillLevelField.clear();
        ageField.clear();
        descriptionField.clear();
    }
}
