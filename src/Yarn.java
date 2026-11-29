public class Yarn extends Material {
    public Yarn(int id, String name, String color, int grams, double pricePerGram) {
        super(id, name, color, grams, pricePerGram);
    }

    @Override
    public String getType() { return "Yarn"; }

    @Override
    public String getCraftType() { return "crocheting"; }
}