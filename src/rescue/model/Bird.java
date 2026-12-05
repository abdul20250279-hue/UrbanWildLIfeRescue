package rescue.model;

public class Bird extends Animal {
    public Bird() {
        super("BIRD");
    }
    @Override
    public int basePriorityPoints() {
        return 3;
    }
    @Override
    public String requiredSkill() {
        return "climbing";
    }
}