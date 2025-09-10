package rs.raf.demo.repositories.user;

import rs.raf.demo.entities.User;
import rs.raf.demo.entities.user.Status;
import rs.raf.demo.entities.user.Type;
import rs.raf.demo.repositories.MySqlAbstractRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MySqlUserRepository extends MySqlAbstractRepository implements UserRepository {

    @Override
    public User findUser(String email) {
        try (Connection connection = this.newConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT * FROM users WHERE email = ?")) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getString("email"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        Type.valueOf(rs.getString("type")),
                        Status.valueOf(rs.getString("status")),
                        rs.getString("hashed_password")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<User> allUsers() {
        List<User> users = new ArrayList<>();
        try (Connection connection = this.newConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT * FROM users");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(new User(
                        rs.getString("email"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        Type.valueOf(rs.getString("type")),
                        Status.valueOf(rs.getString("status")),
                        rs.getString("hashed_password")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    @Override
    public void addUser(User user) {
        try (Connection connection = this.newConnection();
             PreparedStatement ps = connection.prepareStatement(
                     "INSERT INTO users (email, first_name, last_name, type, status, hashed_password) VALUES (?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, user.getEmail());
            ps.setString(2, user.getFirstName());
            ps.setString(3, user.getLastName());
            ps.setString(4, user.getType().name());
            ps.setString(5, user.getStatus().name());
            ps.setString(6, user.getHashedPassword());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void updateUser(User user) {
        try (Connection connection = this.newConnection();
             PreparedStatement ps = connection.prepareStatement(
                     "UPDATE users SET first_name = ?, last_name = ?, type = ?, status = ? WHERE email = ?")) {
            ps.setString(1, user.getFirstName());
            ps.setString(2, user.getLastName());
            ps.setString(3, user.getType().name());
            ps.setString(4, user.getStatus().name());
            ps.setString(5, user.getEmail());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void changeStatus(String email, Status status) {
        try (Connection connection = this.newConnection();
             PreparedStatement ps = connection.prepareStatement("UPDATE users SET status = ? WHERE email = ?")) {
            ps.setString(1, status.name());
            ps.setString(2, email);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
