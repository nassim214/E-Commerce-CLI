package org.example;

public class AuthenticationMenu {

    private final AuthenticationService auth;
    private boolean exitRequested;

    public AuthenticationMenu(AuthenticationService auth) {
        this.auth = auth;
    }

    public Users showMenu() {
        System.out.println("===== WELCOME =====");
        System.out.println("1. Sign Up");
        System.out.println("2. Sign In");
        System.out.println("3. Exit");

        int choice = ConsoleInput.readInt("Choose an option: ");
        switch (choice) {
            case 1:
                auth.signUp();
                break;
            case 2:
                return auth.signIn();
            case 3:
                System.out.println("Goodbye!");
                exitRequested = true;
                break;
            default:
                System.out.println("Invalid choice");
        }
        return null;
    }

    public boolean isExitRequested() {
        return exitRequested;
    }

}