import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/**
 * A single n-sided die with value and hold state (useful for Yahtzee).
 */
public class Die {
    private final int faces;
    private int value;
    private boolean held;
    
    /**
     * Creates a 6-sided die and rolls it once.
     */
    public Die() {
        this(6);
    }

    /**
     * Creates an n-sided die and rolls it once.
     * @param faces number of faces (>= 2)
     */
    public Die(int faces) {
        if (faces < 2) throw new IllegalArgumentException("faces must be >= 2");
        this.faces = faces;
        roll();
    }

    /**
     * Rolls the die if it is not held.
     * @return the new value
     */
    public int roll() {
        if (!held) {
            this.value = ThreadLocalRandom.current().nextInt(1, faces + 1);
        }
        return value;
    }

    /**
     * Forces a specific value (useful for testing). Value must be between 1 and faces.
     * @param value forced face value
     */
    public void setValue(int value) {
        if (value < 1 || value > faces) throw new IllegalArgumentException("value out of range");
        this.value = value;
    }

    public int getValue() {
        return value;
    }
    
    public String getDieFace() {
        switch (this.value) {
            case 1: return "⚀"; // U+2680
            case 2: return "⚁"; // U+2681
            case 3: return "⚂"; // U+2682
            case 4: return "⚃"; // U+2683
            case 5: return "⚄"; // U+2684
            case 6: return "⚅"; // U+2685
            default: throw new IllegalArgumentException("Die value must be 1–6");
        }
    }

    public int getFaces() {
        return faces;
    }

    public boolean isHeld() {
        return held;
    }

    public void hold() {
        this.held = true;
    }

    public void release() {
        this.held = false;
    }

    public void toggleHold() {
        this.held = !this.held;
    }

    @Override
    public String toString() {
        return "Die{" +
                "faces=" + faces +
                ", value=" + value +
                ", held=" + held +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Die)) return false;
        Die die = (Die) o;
        return faces == die.faces && value == die.value && held == die.held;
    }

    @Override
    public int hashCode() {
        return Objects.hash(faces, value, held);
    }
}