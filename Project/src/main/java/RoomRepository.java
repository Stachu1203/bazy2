import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomRepository {

    public List<Room> getAllRooms() {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms";

        try (Connection conn = DatabaseConnector.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int number = rs.getInt("room_number");
                String typeStr = rs.getString("room_type");
                double price = rs.getDouble("price_per_night");
                boolean available = rs.getBoolean("is_available");
                RoomType type = RoomType.valueOf(typeStr.toUpperCase());

                Room room = new Room(id, number, type, available);

                rooms.add(room);
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            throw new RuntimeException(e);
        }
        return rooms;
    }

    public void saveRoom(Room room) {
        String sql = "INSERT INTO rooms (room_number, room_type, price_per_night, is_available) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, room.getNumber());
            pstmt.setString(2, room.getRoomType().toString());
            pstmt.setDouble(3, room.roomPrice());
            pstmt.setBoolean(4, room.isAvailable());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    public void updateRoomAvailability(int roomNumber, boolean isAvailable) {
        try (Connection conn = DatabaseConnector.getConnection()) {
            updateRoomAvailability(conn, roomNumber, isAvailable);
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    public void updateRoomAvailability(Connection conn, int roomNumber, boolean isAvailable) throws SQLException {
        String sql = "UPDATE rooms SET is_available = ? WHERE room_number = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBoolean(1, isAvailable);
            pstmt.setInt(2, roomNumber);

            pstmt.executeUpdate();
        }
    }

    public void deleteRoom(int roomNumber) {
        String deleteReservationsSql = "DELETE FROM reservations WHERE room_id = (SELECT id FROM rooms WHERE room_number = ?)";
        String deleteRoomSql = "DELETE FROM rooms WHERE room_number = ?";

        try (Connection conn = DatabaseConnector.getConnection()) {
            conn.setAutoCommit(false);
            
            try (PreparedStatement deleteResStmt = conn.prepareStatement(deleteReservationsSql);
                 PreparedStatement deleteRoomStmt = conn.prepareStatement(deleteRoomSql)) {

                deleteResStmt.setInt(1, roomNumber);
                deleteResStmt.executeUpdate();

                deleteRoomStmt.setInt(1, roomNumber);
                int rowsAffected = deleteRoomStmt.executeUpdate();
                
                conn.commit();

                if (rowsAffected > 0) {
                    System.out.println("Pokój " + roomNumber + " (oraz ewentualne jego rezerwacje) został usunięty z bazy danych.");
                } else {
                    System.out.println("Nie znaleziono pokoju o numerze " + roomNumber + ".");
                }

            } catch (SQLException e) {
                conn.rollback();
                System.err.println("Błąd podczas usuwania pokoju: " + e.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.err.println("Błąd bazy danych: " + e.getMessage());
        }
    }
}