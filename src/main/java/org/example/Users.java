package org.example;

public class Users {
    private int id;
    private String username;
    private String password;
    private int age;
    private Role role;
    public Users(int id, String username, String password, int age, Role role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.age = age;
        this.role = role;
    }

    public Users(String username, String password, int age) {
        this.username = username;
        this.password = password;
        this.age = age;
        this.role = Role.USER;
    }

    public Users(String username) {
        this.username = username;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }
}
