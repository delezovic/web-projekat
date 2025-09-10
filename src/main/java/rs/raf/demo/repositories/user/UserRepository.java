package rs.raf.demo.repositories.user;

import rs.raf.demo.entities.User;
import rs.raf.demo.entities.user.Status;

import java.util.List;

public interface UserRepository {
    User findUser(String email);
    List<User> allUsers();
    void addUser(User user);
    void updateUser(User user);
    void changeStatus(String email, Status status);
}
