import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class YarnProjectsDAO {
    private final Database db;

    public YarnProjectsDAO(Database db) {
        this.db = db;
    }

    public List<Project> getAllByUser(int userId) {
        List<Project> list = new ArrayList<>();
        String sql = "SELECT * FROM yarn_projects WHERE user_id = ?";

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
                        "crocheting"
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
        String sql = "SELECT color, grams FROM yarn_projects_colors WHERE project_id = ?";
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

    public boolean updateStatus(int projectId, ProjectStatus status) {
            String sql = "UPDATE yarn_projects SET status = ? WHERE id = ?";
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

        public boolean insert(String name, String description, ProjectStatus status,
                        int userId, List<MaterialRequirement> requirements) {
        int totalGrams = 0;
        for (MaterialRequirement r : requirements) {
            totalGrams += r.getGrams();
        }

        String projectSql = "INSERT INTO yarn_projects "
                        + "(name, amount_yarn, user_id, description, status) VALUES (?, ?, ?, ?, ?)";
        String colorSql = "INSERT INTO yarn_projects_colors (project_id, color, grams) VALUES (?, ?, ?)";

        try (Connection conn = db.connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(projectSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, name);
                ps.setInt(2, totalGrams);
                ps.setInt(3, userId);
                ps.setString(4, description);
                ps.setString(5, status.name());
                ps.executeUpdate();

                int projectId;
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        conn.rollback();
                        return false;
                    }
                    projectId = keys.getInt(1);
                }

                try (PreparedStatement cs = conn.prepareStatement(colorSql)) {
                    for (MaterialRequirement r : requirements) {
                        cs.setInt(1, projectId);
                        cs.setString(2, r.getColor());
                        cs.setInt(3, r.getGrams());
                        cs.addBatch();
                    }
                    cs.executeBatch();
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }
    
        public boolean delete(int id) {
        String sql = "DELETE FROM yarn_projects WHERE id = ?";
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }
}