package be.uantwerpen.sd.project;

public class Player {
    private int id;
    private String name;
    private int skillLevel;
    private String description;
    private int age;

    public Player(String name,int skillLevel,String description,int age){
        // TODO implement id
        this.name = name;
        this.skillLevel = skillLevel;
        this.description = description;
        this.age = age;
    }
    public int getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public int GetSkillLevel(){
        return skillLevel;
    }
    public String GetDescription(){
        return description;
    }
    public int GetAge(){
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
