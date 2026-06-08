import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class Hotel {
    private String hotelName;
    private RoomRepository roomRepository;

    public Hotel(String hotelName, RoomRepository roomRepository) {
        this.hotelName = hotelName;
        this.roomRepository = roomRepository;
    }

    public void addRoom(Room room) {
        roomRepository.saveRoom(room);
    }

    public List<Room> displayAvailableRooms() {
        return roomRepository.getAllRooms().stream()
                .filter(Room::isAvailable)
                .collect(Collectors.toList());
    }

    public List<Room> displayAvailableRooms(LocalDate startDate, LocalDate endDate) {
        return roomRepository.getAvailableRooms(startDate, endDate);
    }

    public Room findRoom(int roomNumber) {
        return roomRepository.getAllRooms().stream()
                .filter(room -> room.getNumber() == roomNumber)
                .findFirst()
                .orElse(null);
    }

    public void updateRoomAvailability(int roomNumber, boolean isAvailable) {
        roomRepository.updateRoomAvailability(roomNumber, isAvailable);
    }

    public void removeRoom(int roomNumber) {
        roomRepository.deleteRoom(roomNumber);
    }
}