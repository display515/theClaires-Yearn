import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsersDAO {
    private final Database db;

    public UsersDAO(Database db) {
        this.db = db;
    }

    public boolean usernameExists(String username) {
        return exists("SELECT 1 FROM users WHERE username = ? COLLATE NOCASE", username);
    }

    public boolean emailExists(String email) {
        return exists("SELECT 1 FROM users WHERE email = ? COLLATE NOCASE", email);
    }

    private boolean exists(String sql, String value) {
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    // Returns the user if the credentials are right, otherwise null.
    public User login(String username, String password) {
        String sql = "SELECT id, username, email, password FROM users "
                   + "WHERE username = ? COLLATE NOCASE";
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.matches(password, rs.getString("password"))) {
                    return new User(rs.getInt("id"), rs.getString("username"), rs.getString("email"));
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return null;
    }

    // Returns the new user, or null if it could not be created.
    public User register(String username, String email, String password) {
        String sql = "INSERT INTO users (username, email, password) VALUES (?, ?, ?)";
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, PasswordUtil.hash(password));
            if (ps.executeUpdate() == 0) {
                return null;
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return null;
        }
        return login(username, password);
    }

    // Converts the plain-text sample passwords to hashes. Safe to run on every start.
    public void hashExistingPasswords() {
        List<Integer> ids = new ArrayList<>();
        List<String> plain = new ArrayList<>();

        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement("SELECT id, password FROM users");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                if (!PasswordUtil.isHashed(rs.getString("password"))) {
                    ids.add(rs.getInt("id"));
                    plain.add(rs.getString("password"));
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return;
        }

        String sql = "UPDATE users SET password = ? WHERE id = ?";
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < ids.size(); i++) {
                ps.setString(1, PasswordUtil.hash(plain.get(i)));
                ps.setInt(2, ids.get(i));
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
