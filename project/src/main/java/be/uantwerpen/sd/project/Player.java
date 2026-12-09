package be.uantwerpen.sd.project;

import java.util.Objects;
import java.util.UUID;

public class Player {
    private String id;
    private String name;
    private int skillLevel;
    private String description;
    private int age;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Player player = (Player) o;
        return Objects.equals(id, player.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    public Player(String name, int skillLevel, String description, int age){
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.skillLevel = skillLevel;
        this.description = description;
        this.age = age;
    }
    public String getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public int getSkillLevel(){
        return skillLevel;
    }
    public String getDescription(){
        return description;
    }
    public int getAge(){
        return age;
    }

    public void setName(String name) {
        this.name = name;
    }
    public void setSkillLevel(int skillLevel) {
        this.skillLevel = skillLevel;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public void setAge(int age) {
        this.age = age;
    }
}
