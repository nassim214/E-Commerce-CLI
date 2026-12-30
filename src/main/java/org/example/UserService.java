package org.example;
public class UserService {
    private final UsersDao usersDao;

    public UserService(UsersDao usersDao) {
        this.usersDao = usersDao;
    }

    public Users getProfile(Users currentuser) throws Exception {
        return usersDao.getProfile(currentuser.getId());
    }

    public Users updateProfile(Users currentuser) {
        boolean editing = true;
        while (editing) {
            System.out.println("what do you want to update?");
            System.out.println("1. Update name");
            System.out.println("2. Update password");
            System.out.println("3. Update age");
            System.out.println("4. Back");
            int choice = ConsoleInput.readInt("Choose an option: ");
            try {
                switch (choice) {
                    case 1:
                        String name = ConsoleInput.readLine("Enter new username: ");
                        if (name.isEmpty()) {
                            System.out.println("Username cannot be empty.");
                            break;
                        }
                        usersDao.updateUsername(currentuser.getId(), name);
                        currentuser.setUsername(name);
                        System.out.println("Username updated.");
                        break;
                    case 2:
                        String password = ConsoleInput.readLine("Enter new password: ");
                        if (password.length() < 8) {
                            System.out.println("Password must be at least 8 characters.");
                            break;
                        }
                        usersDao.updatePassword(currentuser.getId(), password);
                        System.out.println("Password updated.");
                        break;
                    case 3:
                        int age = ConsoleInput.readInt("Enter new age: ");
                        if (age < 0) {
                            System.out.println("Age cannot be negative.");
                            break;
                        }
                        usersDao.updateAge(currentuser.getId(), age);
                        currentuser.setAge(age);
                        System.out.println("Age updated.");
                        break;
                    case 4:
                        editing = false;
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Could not update profile: " + e.getMessage());
            }
        }
        return currentuser;
    }
}
