package org.example;
import java.util.*;

public class AuthenticationService {
    private final UsersDao usersDao;

    public AuthenticationService(UsersDao usersDao) {
        this.usersDao = usersDao;
    }

    public Users signUp() {
        String username = ConsoleInput.readLine("Enter your username: ");
        String password = ConsoleInput.readLine("Enter your password: ");
        int age = ConsoleInput.readInt("Enter your age: ");
        if (username.isEmpty() || password.length() < 8 || age < 0) {
            System.out.println("Username is required, password must be at least 8 characters, and age cannot be negative.");
            return null;
        }
        Users user = new Users(username, password, age);
        try {
            usersDao.createUser(user);
            System.out.println("Account created. You can now sign in.");
            return user;
        } catch (Exception e) {
            System.out.println("Could not create account: " + e.getMessage());
            return null;
        }
    }

    public Users signIn() {
        String username = ConsoleInput.readLine("Enter your username: ");
        String password = ConsoleInput.readLine("Enter your password: ");
        try {
            Users currentUser = usersDao.checkLogin(username, password);
            if (currentUser == null) {
                System.out.println("Invalid username or password");
                return null;
            }
            System.out.println("Login successful.");
            return currentUser;
        } catch (Exception e) {
            System.out.println("Could not sign in: " + e.getMessage());
            return null;
        }
    }

}
