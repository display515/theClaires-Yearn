import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Craft {

    public static boolean colorMatches(String a, String b) {
        String x = a.trim().toLowerCase();
        String y = b.trim().toLowerCase();
        return x.equals(y) || x.contains(y) || y.contains(x);
    }

    public int availableGrams(String color, String craftType, List<Material> materials) {
        int total = 0;
        for (Material m : materials) {
            if (m.getCraftType().equals(craftType) && colorMatches(m.getColor(), color)) {
                total += m.getGrams();
            }
        }
        return total;
    }

    // Returns color -> grams missing. Empty map means the project can be made.
    public Map<String, Integer> checkAvailability(Project project, List<Material> materials) {
        Map<String, Integer> shortages = new LinkedHashMap<>();
        for (MaterialRequirement req : project.getRequirements()) {
            int have = availableGrams(req.getColor(), project.getCraftType(), materials);
            if (have < req.getGrams()) {
                shortages.put(req.getColor(), req.getGrams() - have);
            }
        }
        return shortages;
    }

    public boolean canMake(Project project, List<Material> materials) {
        return !project.getRequirements().isEmpty()
            && checkAvailability(project, materials).isEmpty();
    }

    // Projects that aren't done yet and can be made from current stock.
    public List<Project> recommendCraft(List<Project> projects, List<Material> materials) {
        List<Project> result = new ArrayList<>();
        for (Project p : projects) {
            if (p.getStatus() != ProjectStatus.DONE && canMake(p, materials)) {
                result.add(p);
            }
        }
        return result;
    }
}
