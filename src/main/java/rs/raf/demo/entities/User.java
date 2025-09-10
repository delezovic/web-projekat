package rs.raf.demo.entities;

import rs.raf.demo.entities.user.Status;
import rs.raf.demo.entities.user.Type;

public class User {

    private String email;
    private String firstName;
    private String lastName;
    private Type type;
    private Status status;
    private String hashedPassword;

    public User() {
    }

    public User(String email, String firstName, String lastName, Type type, Status status, String hashedPassword) {
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.type = type;
        this.status = status;
        this.hashedPassword = hashedPassword;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getHashedPassword() {
        return hashedPassword;
    }

    public void setHashedPassword(String hashedPassword) {
        this.hashedPassword = hashedPassword;
    }
}

//public class User {
//    private String username;
//    private String role;
//    private String hashedPassword;
//
//    public User() {
//    }
//
//    public User(String username, String role, String hashedPassword) {
//        this.username = username;
//        this.role = role;
//        this.hashedPassword = hashedPassword;
//    }
//
//    public String getUsername() {
//        return username;
//    }
//
//    public void setUsername(String username) {
//        this.username = username;
//    }
//
//    public String getRole() {
//        return role;
//    }
//
//    public void setRole(String role) {
//        this.role = role;
//    }
//
//    public String getHashedPassword() {
//        return hashedPassword;
//    }
//
//    public void setHashedPassword(String hashedPassword) {
//        this.hashedPassword = hashedPassword;
//    }
//}
