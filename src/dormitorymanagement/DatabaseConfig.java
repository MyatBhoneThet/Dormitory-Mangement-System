package dormitorymanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    // Update these with your specific database details (NeonDB or Supabase)
    public static final String URL = "jdbc:postgresql://ep-rapid-sound-a4x1tcdg-pooler.us-east-1.aws.neon.tech:5432/neondb?sslmode=require&channelBinding=require";
    public static final String USERNAME = "neondb_owner"; // or "postgres"
    public static final String PASSWORD = "npg_3upUNO7rEbeT"; // or your password

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}