package rescue.model;

public class Reptile extends Animal {
    public Reptile() {
        super("REPTILE");
    }
    @Override
    public int basePriorityPoints() {
        return 1;
    }
    @Override
    public String requiredSkill() {
        return "handling";
    }
}