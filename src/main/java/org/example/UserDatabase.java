package org.example;

import java.io.*;
import java.nio.file.*;
import java.util.List;

public class UserDatabase {
    private static final Path database = Paths.get("users.txt");

    public static boolean register(String email, String password) {
        try {
            if (Files.exists(database)) {
                List<String> users = Files.readAllLines(database);

                for (String user : users) {
                    String[] check = user.split(",", 2);

                    if (check.length == 2 && check[0].equals(email)) { //Checks if email is already used
                        return false;
                    }
                }
            }

            Files.writeString(database, email + "," + password + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);

            return true;

        } catch (IOException e) {
            return false;
        }
    }

    public static boolean login(String email, String password) {
        try {
            if (!Files.exists(database)) {
                return false;
            }

            List<String> users = Files.readAllLines(database);

            for (String user : users) {
                String[] details = user.split(",", 2);

                if (details.length == 2
                        && details[0].equalsIgnoreCase(email)
                        && details[1].equals(password)) {
                    return true;
                }
            }

        } catch (IOException e) {
            return false;
        }

        return false;
    }
}
