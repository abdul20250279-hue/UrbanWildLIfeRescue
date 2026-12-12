package rescue.model;

public abstract class Animal {

    private final String type;

    protected Animal(String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Animal type cannot be empty");
        }
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public abstract int basePriorityPoints();

    public abstract String requiredSkill();

    @Override
    public String toString() {
        return type;
    }
}