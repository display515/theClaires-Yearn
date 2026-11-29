import java.util.ArrayList;
import java.util.List;

public class Pricing {
    private static final double LABOR_RATE_PER_HOUR = 50.0;
    private static final double CROCHET_GRAMS_PER_HOUR = 20.0;
    private static final double BEADING_GRAMS_PER_HOUR = 10.0;

    public double calculateMaterialCost(Project project, List<Material> materials) {
        double total = 0;
        double average = averagePrice(project.getCraftType(), materials);
        for (MaterialRequirement req : project.getRequirements()) {
            Material match = findMatch(req.getColor(), project.getCraftType(), materials);
            if (match != null) {
                total += match.calculateCost(req.getGrams());
            } else {
                total += req.getGrams() * average;
            }
        }
        return total;
    }

    // Colors the project needs that you don't own, so their price was estimated.
    public List<String> unpricedColors(Project project, List<Material> materials) {
        List<String> result = new ArrayList<>();
        for (MaterialRequirement req : project.getRequirements()) {
            if (findMatch(req.getColor(), project.getCraftType(), materials) == null) {
                result.add(req.getColor());
            }
        }
        return result;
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

    private Material findMatch(String color, String craftType, List<Material> materials) {
        for (Material m : materials) {
            if (m.getCraftType().equals(craftType) && Craft.colorMatches(m.getColor(), color)) {
                return m;
            }
        }
        return null;
    }

    private double averagePrice(String craftType, List<Material> materials) {
        double sum = 0;
        int count = 0;
        for (Material m : materials) {
            if (m.getCraftType().equals(craftType)) {
                sum += m.getPricePerGram();
                count++;
            }
        }
        return count == 0 ? 0 : sum / count;
    }
}