public class Bead extends Material {
    public Bead(int id, String name, String color, int grams, double pricePerGram) {
        super(id, name, color, grams, pricePerGram);
    }

    @Override
    public String getType() { return "Bead"; }

    @Override
    public String getCraftType() { return "beading"; }
}
