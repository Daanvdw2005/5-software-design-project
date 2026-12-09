package be.uantwerpen.sd.project.controller;

import be.uantwerpen.sd.project.Player;
import be.uantwerpen.sd.project.repository.Repository;

import java.util.List;

import static be.uantwerpen.sd.project.controller.InputValidator.normalize;
import static be.uantwerpen.sd.project.controller.InputValidator.parseNonNegative;
import static be.uantwerpen.sd.project.controller.InputValidator.requireName;

// Controller (MVC): takes the raw input from the view, validates it and changes the model (Repository).
public class PlayerController {
    private final Repository repository;

    public PlayerController() {
        this(Repository.getInstance());
    }

    public PlayerController(Repository repository) {
        this.repository = repository;
    }

    // Input comes in as text from the text fields, so parsing and validation happen here.
    public Player addPlayer(String name, String skillLevelText, String description, String ageText) {
        String validName = requireName(name);
        int skillLevel = parseNonNegative(skillLevelText, "Skill level");
        int age = parseNonNegative(ageText, "Age");

        Player player = new Player(validName, skillLevel, normalize(description), age);
        repository.addPlayer(player);
        return player;
    }

    public void updatePlayer(Player player, String name, String skillLevelText, String description, String ageText) {
        if (player == null) {
            throw new IllegalArgumentException("Select a player to edit");
        }
        // validate everything first, so a wrong field does not leave the player half-updated
        String validName = requireName(name);
        int skillLevel = parseNonNegative(skillLevelText, "Skill level");
        int age = parseNonNegative(ageText, "Age");

        player.setName(validName);
        player.setSkillLevel(skillLevel);
        player.setDescription(normalize(description));
        player.setAge(age);
        repository.updatePlayer(player);
    }

    public void removePlayer(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Select a player to delete");
        }
        repository.removePlayer(player);
    }

    public List<Player> getPlayers() {
        return repository.findAllPlayers();
    }
}
