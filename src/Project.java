import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Project {
    private final int id;
    private final int userId;
    private final String craftType;
    private String name;
    private String description;
    private ProjectStatus status;
    private final List<MaterialRequirement> requirements = new ArrayList<>();

    public Project(int id, int userId, String name, String description,
                   ProjectStatus status, String craftType) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.description = description;
        this.status = status;
        this.craftType = craftType;
    }

    public void addRequirement(MaterialRequirement requirement) {
        requirements.add(requirement);
    }

    public List<MaterialRequirement> getRequirements() {
        return Collections.unmodifiableList(requirements);
    }

    public int getTotalGrams() {
    int total = 0;
    for (MaterialRequirement req : requirements) {
        total += req.getGrams();
    }
    return total;
}

    public int getId()                { return id; }
    public int getUserId()            { return userId; }
    public String getName()           { return name; }
    public String getDescription()    { return description; }
    public ProjectStatus getStatus()  { return status; }
    public String getCraftType()      { return craftType; }

    public void updateStatus(ProjectStatus status) { this.status = status; }
}
