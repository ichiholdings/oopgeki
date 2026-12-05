
package com.oopgeki.backend.config;

import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.io.Console;
import java.io.IOException;

@Configuration
public class DatabaseConfig {

    // Fixed Supabase connection information
    private static final String DB_HOST = "aws-0-ap-northeast-1.pooler.supabase.com";

    private static final String DB_PORT = "5432";

    private static final String DB_NAME = "postgres";

    private static final String DB_USERNAME = "postgres.gcuxuypummcsivrotxxf";

    @Bean
    @Primary
    public DataSource dataSource() {

        System.out.println();
        System.out.println("======================================");
        System.out.println("     OOPGEKI DATABASE CONFIGURATION   ");
        System.out.println("======================================");

        String password = readPassword();

        String url = "jdbc:postgresql://" +
                DB_HOST + ":" + DB_PORT + "/" + DB_NAME +
                "?sslmode=require";

        System.out.println("Database host: " + DB_HOST);
        System.out.println("Database name: " + DB_NAME);
        System.out.println("Database username: " + DB_USERNAME);
        System.out.println("Connecting to Supabase...");

        return DataSourceBuilder.create()
                .url(url)
                .username(DB_USERNAME)
                .password(password)
                .driverClassName("org.postgresql.Driver")
                .build();
    }

    private String readPassword() {

        Console console = System.console();

        if (console != null) {
            char[] password = console.readPassword(
                    "Database password: ");

            if (password == null || password.length == 0) {
                throw new IllegalArgumentException(
                        "Database password cannot be empty.");
            }

            return new String(password);
        }

        // Fallback for IntelliJ Run console
        try {
            System.out.print("Database password: ");

            String password = new java.io.BufferedReader(
                    new java.io.InputStreamReader(System.in)
            ).readLine();

            if (password == null || password.isEmpty()) {
                throw new IllegalArgumentException(
                        "Database password cannot be empty.");
            }

            return password;

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Could not read database password.", e);
        }
    }
}
