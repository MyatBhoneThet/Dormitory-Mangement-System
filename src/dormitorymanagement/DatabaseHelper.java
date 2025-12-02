package dormitorymanagement;

import java.sql.*;

public class DatabaseHelper {

    // --- Admin Authentication ---
    public static boolean authenticateAdmin(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            return stmt.executeQuery().next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- Room Management ---
    public static void getAllRooms() {
        String sql = "SELECT * FROM rooms ORDER BY room_id";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.printf("%-10s %-15s %-10s %-10s%n", "ID", "Type", "Rate", "Status");
            System.out.println("--------------------------------------------------");
            while (rs.next()) {
                String status = rs.getBoolean("occupied") ? "Occupied" : "Available";
                System.out.printf("%-10s %-15s %-10.2f %-10s%n",
                        rs.getString("room_id"),
                        rs.getString("type_name"),
                        rs.getDouble("monthly_rate"),
                        status);
            }
        } catch (SQLException e) {
            System.out.println("Error fetching rooms: " + e.getMessage());
        }
    }

    public static boolean isRoomOccupied(String roomId) {
        String sql = "SELECT occupied FROM rooms WHERE room_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, roomId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getBoolean("occupied");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return true; // Default to true (safe fail) if error
    }

    public static void addRoom(String roomId, String type, double rate) {
        String sql = "INSERT INTO rooms (room_id, type_name, monthly_rate) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, roomId);
            stmt.setString(2, type);
            stmt.setDouble(3, rate);
            stmt.executeUpdate();
            System.out.println("Room added successfully.");
        } catch (SQLException e) {
            System.out.println("Error adding room: " + e.getMessage());
        }
    }

    // --- CORE LOGIC: Rent Room with Student Insert ---
    public static boolean rentRoom(int studentId, String name, String contact, String roomId) {
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false); // Start Transaction

            // 1. Check Room Availability (Locking row for update is ideal, but simple check here)
            String checkRoom = "SELECT occupied FROM rooms WHERE room_id = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkRoom)) {
                checkStmt.setString(1, roomId);
                ResultSet rs = checkStmt.executeQuery();
                if (!rs.next()) {
                    System.out.println("Room does not exist.");
                    conn.rollback();
                    return false;
                }
                if (rs.getBoolean("occupied")) {
                    System.out.println("Room is already occupied.");
                    conn.rollback();
                    return false;
                }
            }

            // 2. Insert or Update Student
            // Uses PostgreSQL 'ON CONFLICT' to handle if student ID already exists (e.g. returning student)
            String upsertStudent = "INSERT INTO student (student_id, student_name, contact_info) " +
                    "VALUES (?, ?, ?) " +
                    "ON CONFLICT (student_id) DO UPDATE " +
                    "SET student_name = EXCLUDED.student_name, " +
                    "contact_info = EXCLUDED.contact_info";
            try (PreparedStatement stdStmt = conn.prepareStatement(upsertStudent)) {
                stdStmt.setInt(1, studentId);
                stdStmt.setString(2, name);
                stdStmt.setString(3, contact);
                stdStmt.executeUpdate();
            }

            // 3. Mark Room as Occupied
            String updateRoom = "UPDATE rooms SET occupied = TRUE WHERE room_id = ?";
            try (PreparedStatement roomStmt = conn.prepareStatement(updateRoom)) {
                roomStmt.setString(1, roomId);
                roomStmt.executeUpdate();
            }

            // 4. Create Rental Record
            String insertRental = "INSERT INTO rentals (student_id, room_id) VALUES (?, ?)";
            try (PreparedStatement rentStmt = conn.prepareStatement(insertRental)) {
                rentStmt.setInt(1, studentId);
                rentStmt.setString(2, roomId);
                rentStmt.executeUpdate();
            }

            conn.commit(); // Commit all changes
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    // --- Reporting ---
    public static void viewStudentRentals(int studentId) {
        String sql = "SELECT rm.room_id, rm.type_name, rm.monthly_rate, r.rent_date " +
                "FROM rentals r JOIN rooms rm ON r.room_id = rm.room_id " +
                "WHERE r.student_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            if (!rs.isBeforeFirst()) {
                System.out.println("No rentals found for Student ID: " + studentId);
                return;
            }

            System.out.printf("%-10s %-15s %-10s %-20s%n", "Room", "Type", "Rate", "Rent Date");
            System.out.println("---------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-10s %-15s %-10.2f %-20s%n",
                        rs.getString("room_id"),
                        rs.getString("type_name"),
                        rs.getDouble("monthly_rate"),
                        rs.getTimestamp("rent_date"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void getAllRentals() {
        String sql = "SELECT r.rental_id, s.student_name, rm.room_id, r.rent_date " +
                "FROM rentals r " +
                "JOIN student s ON r.student_id = s.student_id " +
                "JOIN rooms rm ON r.room_id = rm.room_id";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s %-20s %-10s %-20s%n", "ID", "Student", "Room", "Date");
            System.out.println("----------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-5d %-20s %-10s %-20s%n",
                        rs.getInt("rental_id"), rs.getString("student_name"),
                        rs.getString("room_id"), rs.getTimestamp("rent_date"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}