public class MaterialRequirement {
    private final String color;
    private final int grams;

    public MaterialRequirement(String color, int grams) {
        if (color == null || color.isBlank()) {
            throw new IllegalArgumentException("Color cannot be empty.");
        }
        if (grams <= 0) {
            throw new IllegalArgumentException("Grams must be greater than 0.");
        }
        this.color = color;
        this.grams = grams;
    }

    public String getColor() { return color; }
    public int getGrams()    { return grams; }
}
