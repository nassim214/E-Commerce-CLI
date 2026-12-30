package org.example;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class UsersDao {
    private final Connection c;

    public UsersDao(Connection c) {
        this.c = c;
    }

    public ArrayList<Users> findAllUsers() throws Exception {
        String sql = "SELECT * FROM users";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            ArrayList<Users> list = new ArrayList<>();
            while (rs.next()) {
                Users users = new Users(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getInt("age"),
                        Role.valueOf(rs.getString("role"))
                );
                list.add(users);
            }
            return list;
        }
    }

    public Users findUserById(int id) throws Exception {
        String query = "SELECT * FROM users WHERE id=?";
        try (PreparedStatement ps = c.prepareStatement(query)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Users(rs.getInt("id"), rs.getString("username"),
                            rs.getString("password_hash"), rs.getInt("age"),
                            Role.valueOf(rs.getString("role")));
                }
            }
        }
        return null;
    }

    public Users createUser(Users user) throws Exception {
        String query = "INSERT INTO users(username,password_hash,age,role) VALUES(?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(query, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            String passwordHash = PasswordHasher.hash(user.getPassword());
            ps.setString(2, passwordHash);
            ps.setInt(3, user.getAge());
            ps.setString(4, user.getRole().toString());
            ps.executeUpdate();
            user.setPassword(passwordHash);
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId(keys.getInt(1));
                }
            }
        }
        return user;
    }

    public void updatePassword(int id, String newpassword) throws Exception {
        String sql = "UPDATE users SET password_hash=? WHERE id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, PasswordHasher.hash(newpassword));
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void updateUsername(int id, String newname) throws Exception {
        String sql = "UPDATE users SET username=? WHERE id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, newname);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public Users getProfile(int id) throws Exception {
        String query = "SELECT * FROM users WHERE id=?";
        try (PreparedStatement ps = c.prepareStatement(query)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Users(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getInt("age"),
                            Role.valueOf(rs.getString("role"))
                    );
                }
            }
        }
        return null;
    }

    public void updateAge(int id, int newage) throws Exception {
        String sql = "UPDATE users SET age=? WHERE id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, newage);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }


    public Users checkLogin(String username, String password) throws Exception {
        String sql = "SELECT * FROM users WHERE username=?";
        Users authenticatedUser = null;
        boolean needsUpgrade = false;
        try (PreparedStatement preparedStatement = c.prepareStatement(sql)){
            preparedStatement.setString(1, username);
            try (ResultSet rs = preparedStatement.executeQuery()){
                if (rs.next() && PasswordHasher.matches(password, rs.getString("password_hash"))) {
                    String storedPassword = rs.getString("password_hash");
                    needsUpgrade = !storedPassword.startsWith("pbkdf2$");
                    authenticatedUser = new Users(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getInt("age"),
                            Role.valueOf(rs.getString("role"))
                    );
                }
            }
        }
        if (authenticatedUser != null && needsUpgrade) {
            updatePassword(authenticatedUser.getId(), password);
        }
        return authenticatedUser;
    }
}
