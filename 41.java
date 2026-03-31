// 41_UserRegistrationSystem.java

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class UserRegistrationSystem {
    private static final String CREDENTIALS_FILE = "credentials.txt";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");
            int option = scanner.nextInt();
            scanner.nextLine(); // Consume newline left-over

            switch (option) {
                case 1:
                    registerUser(scanner);
                    break;
                case 2:
                    loginUser(scanner);
                    break;
                case 3:
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid option");
            }
        }
    }

    private static void registerUser(Scanner scanner) {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        try (FileWriter writer = new FileWriter(CREDENTIALS_FILE, true)) {
            writer.write(username + ":" + password + "\n");
            System.out.println("User registered successfully");
        } catch (IOException e) {
            System.out.println("Error registering user");
        }
    }

    private static void loginUser(Scanner scanner) {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        try (Scanner fileScanner = new Scanner(new File(CREDENTIALS_FILE))) {
            while (fileScanner.hasNextLine()) {
                String[] credentials = fileScanner.nextLine().split(":");
                if (credentials[0].equals(username) && credentials[1].equals(password)) {
                    System.out.println("Login successful");
                    return;
                }
            }
            System.out.println("Invalid username or password");
        } catch (IOException e) {
            System.out.println("Error logging in");
        }
    }
}