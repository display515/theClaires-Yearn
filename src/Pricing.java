import java.util.List;

public class Pricing {
    private static final double LABOR_RATE_PER_HOUR = 50.0;
    private static final double CROCHET_GRAMS_PER_HOUR = 20.0;
    private static final double BEADING_GRAMS_PER_HOUR = 10.0;

    public double calculateMaterialCost(Project project, List<Material> materials) {
        double total = 0;
        for (MaterialRequirement req : project.getRequirements()) {
            total += req.getGrams()
                   * findPricePerGram(req.getColor(), project.getCraftType(), materials);
        }
        return total;
    }

    public double estimateHours(Project project) {
        double gramsPerHour = project.getCraftType().equals("beading")
            ? BEADING_GRAMS_PER_HOUR : CROCHET_GRAMS_PER_HOUR;
        return project.getTotalGrams() / gramsPerHour;
    }

    public double calculateLaborCost(Project project) {
        return estimateHours(project) * LABOR_RATE_PER_HOUR;
    }

    public double calculatePrice(Project project, List<Material> materials) {
        return calculateMaterialCost(project, materials) + calculateLaborCost(project);
    }

    // First matching color's price; otherwise the average price of that craft's stock.
    private double findPricePerGram(String color, String craftType, List<Material> materials) {
        double sum = 0;
        int count = 0;
        for (Material m : materials) {
            if (!m.getCraftType().equals(craftType)) {
                continue;
            }
            if (Craft.colorMatches(m.getColor(), color)) {
                return m.getPricePerGram();
            }
            sum += m.getPricePerGram();
            count++;
        }
        return count == 0 ? 0 : sum / count;
    }
}