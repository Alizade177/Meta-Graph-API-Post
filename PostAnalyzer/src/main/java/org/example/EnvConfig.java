package org.example;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.cdimascio.dotenv.DotenvException;

/**
 * .env faylindan ve ya environment-den konfiqurasiya deyerlerini oxuyur.
 */
public class EnvConfig {

    private final Dotenv dotenv;

    public EnvConfig() {
        this.dotenv = loadDotenv();
    }

    public String get(String key) {
        String value = dotenv.get(key);
        if (value == null || value.isBlank()) {
            value = System.getenv(key);
        }
        return value;
    }

    private static Dotenv loadDotenv() {
        String[] candidateDirs = {
                System.getProperty("user.dir"),
                System.getProperty("user.dir") + "/..",
        };

        for (String dir : candidateDirs) {
            try {
                Dotenv dotenv = Dotenv.configure()
                        .directory(dir)
                        .ignoreIfMissing()
                        .load();

                if (dotenv.get("META_ACCESS_TOKEN") != null) {
                    System.out.println(".env tapildi: " + dir);
                    return dotenv;
                }
            } catch (DotenvException ignored) {
                // bu qovluqda .env yoxdur, novbeti namizede kec
            }
        }

        return Dotenv.configure().ignoreIfMissing().load();
    }
}