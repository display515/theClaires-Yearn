import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BeadsProjectsDAO {
    private final Database db;

    public BeadsProjectsDAO(Database db) {
        this.db = db;
    }

    public List<Project> getAllByUser(int userId) {
        List<Project> list = new ArrayList<>();
        String sql = "SELECT * FROM beads_projects WHERE user_id = ?";

        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Project project = new Project(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        ProjectStatus.fromDb(rs.getString("status")),
                        "beading"
                    );
                    loadRequirements(conn, project);
                    list.add(project);
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return list;
    }

    private void loadRequirements(Connection conn, Project project) throws SQLException {
        String sql = "SELECT color, grams FROM beads_projects_colors WHERE project_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, project.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    project.addRequirement(
                        new MaterialRequirement(rs.getString("color"), rs.getInt("grams")));
                }
            }
        }
    }

    public boolean insert(String name, String description, int amountBead,
                          ProjectStatus status, int userId) {
        String sql = "INSERT INTO beads_projects (name, description, amount_bead, status, user_id) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, description);
            ps.setInt(3, amountBead);
            ps.setString(4, status.name());
            ps.setInt(5, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public boolean updateStatus(int projectId, ProjectStatus status) {
    String sql = "UPDATE beads_projects SET status = ? WHERE id = ?";
    try (Connection conn = db.connect();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, status.name());
        ps.setInt(2, projectId);
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        System.out.println(e.getMessage());
        return false;
    }
}
}