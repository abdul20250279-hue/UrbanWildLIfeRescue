package rescue.model;

public class Mammal extends Animal {
    public Mammal() {
        super("MAMMAL");
    }
    @Override
    public int basePriorityPoints() {
        return 2;
    }
    @Override
    public String requiredSkill() {
        return "handling";
    }
}
