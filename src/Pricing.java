import java.util.List;

public class Pricing {

    public double calculateMaterialCost(Project project, List<Material> materials) {
        double total = 0;
        for (MaterialRequirement req : project.getRequirements()) {
            total += req.getGrams()
                   * findPricePerGram(req.getColor(), project.getCraftType(), materials);
        }
        return total;
    }

    // Exact color match first; otherwise the average price of that craft's stock.
    private double findPricePerGram(String color, String craftType, List<Material> materials) {
        double sum = 0;
        int count = 0;
        for (Material m : materials) {
            if (!m.getCraftType().equals(craftType)) {
                continue;
            }
            if (m.getColor().equalsIgnoreCase(color)) {
                return m.getPricePerGram();
            }
            sum += m.getPricePerGram();
            count++;
        }
        return count == 0 ? 0 : sum / count;
    }
}
