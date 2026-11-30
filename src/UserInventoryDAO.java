import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserInventoryDAO {
    private final Database db;

    public UserInventoryDAO(Database db) { 
        this.db = db;  
    }

    public List<Material> getAllByUser(int userId) {
        List<Material> list = new ArrayList<>();
        String sql = "SELECT * FROM user_inventory WHERE user_id = ?";

        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("item_name");
                    String color = rs.getString("item_color");
                    int grams = rs.getInt("grams");
                    double price = rs.getDouble("price_per_gram");
                    String type = rs.getString("inventory_type");

                    if (type.equals("crocheting")) {
                        list.add(new Yarn(id, name, color, grams, price));
                    } else if (type.equals("beading")) {
                        list.add(new Bead(id, name, color, grams, price));
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return list;
    }

    public boolean insert(int userId, Material m) {
        String sql = "INSERT INTO user_inventory "
                + "(user_id, item_name, item_color, inventory_type, grams, price_per_gram) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.connect();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, m.getName());
            ps.setString(3, m.getColor());
            ps.setString(4, m.getCraftType());
            ps.setInt(5, m.getGrams());
            ps.setDouble(6, m.getPricePerGram());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public boolean update(Material m) {
        String sql = "UPDATE user_inventory SET grams = ?, price_per_gram = ? WHERE id = ?";
        try (Connection conn = db.connect();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getGrams());
            ps.setDouble(2, m.getPricePerGram());
            ps.setInt(3, m.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }
    
        public boolean delete(int id) {
        String sql = "DELETE FROM user_inventory WHERE id = ?";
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
