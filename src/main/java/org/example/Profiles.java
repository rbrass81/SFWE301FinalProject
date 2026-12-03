package org.example;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class Profiles {

    private static final Path userInfo = Paths.get("profiles.txt");

    public static StudentProfile loadProfile(String email) {
        try {
            if (Files.exists(userInfo)) {
                for (String line : Files.readAllLines(userInfo)) {
                    String[] details = line.split(",", 4);

                    if (details.length == 4
                            && details[0].equalsIgnoreCase(email)) {

                        return new StudentProfile(
                                details[1],
                                details[2],
                                Double.parseDouble(details[3])
                        );
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }

        return new StudentProfile("", "", 0.0);
    }

    public static boolean saveProfile(String email, StudentProfile profile) {
        try {
            List<String> profiles = new ArrayList<>();

            if (Files.exists(userInfo)) {
                profiles = Files.readAllLines(userInfo);
            }

            String updatedRecord = email + ","
                    + profile.getName() + ","
                    + profile.getMajor() + ","
                    + profile.getGpa();

            boolean found = false;

            for (int i = 0; i < profiles.size(); i++) {
                String[] details = profiles.get(i).split(",", 4);

                if (details.length == 4
                        && details[0].equalsIgnoreCase(email)) {

                    profiles.set(i, updatedRecord);
                    found = true;
                    break;
                }
            }

            if (!found) {
                profiles.add(updatedRecord);
            }

            Files.write(
                    userInfo,
                    profiles,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );

            return true;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
