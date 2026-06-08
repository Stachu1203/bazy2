import java.util.InputMismatchException;
import java.util.Scanner;
import java.time.LocalDate;

public class ConsoleUI {
    private Scanner scanner;
    private Hotel myHotel;
    private BookingService bookingService;
    private GuestRepository guestRepository;
    private ReservationRepository reservationRepository;
    private RoomRepository roomRepository;
    private boolean running;

    public ConsoleUI(Hotel hotel, BookingService bookingService, GuestRepository guestRepository, ReservationRepository reservationRepository, RoomRepository roomRepository) {
        this.scanner = new Scanner(System.in);
        this.myHotel = hotel;
        this.bookingService = bookingService;
        this.guestRepository = guestRepository;
        this.reservationRepository = reservationRepository;
        this.roomRepository = roomRepository;
        this.running = true;
    }

    public void start() {
        System.out.println("Welcome to Burro Hotel!");

        while (running) {
            System.out.println("\nWYBIERZ OPCJĘ:");
            System.out.println("1. Wyświetl dostępne pokoje");
            System.out.println("2. Dokonaj rezerwacji");
            System.out.println("3. Anuluj rezerwację");
            System.out.println("4. Wygeneruj raport finansowy gości ");
            System.out.println("5. Dodaj nowy pokój");
            System.out.println("6. Usuń pokój");
            System.out.println("7. Wyjdź");

            int choice = -1;
            try {
                choice = scanner.nextInt();
                scanner.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("Nieprawidłowy znak. Proszę wpisać cyfrę.");
                scanner.nextLine();
                continue;
            }

            switch (choice) {
                case 1:
                    LocalDate displayStart = LocalDate.now();
                    System.out.println("Podaj datę rozpoczęcia (RRRR-MM-DD) [domyślnie dzisiaj]:");
                    String startInput = scanner.nextLine();
                    if (!startInput.trim().isEmpty()) {
                        try {
                            displayStart = LocalDate.parse(startInput.trim());
                        } catch (Exception e) {
                            System.out.println("Niepoprawny format daty. Używam dzisiejszej daty.");
                        }
                    }

                    int displayNights = 1;
                    System.out.println("Na ile nocy? [domyślnie 1]:");
                    String nightsInput = scanner.nextLine();
                    if (!nightsInput.trim().isEmpty()) {
                        try {
                            displayNights = Integer.parseInt(nightsInput.trim());
                        } catch (Exception e) {
                            System.out.println("Niepoprawna liczba nocy. Używam domyślnie 1 nocy.");
                        }
                    }
                    LocalDate displayEnd = displayStart.plusDays(displayNights);

                    System.out.println("Dostępne pokoje w okresie " + displayStart + " do " + displayEnd + ":");
                    for (Room room : myHotel.displayAvailableRooms(displayStart, displayEnd)){
                        System.out.println(room.getNumber() + " " + room.getRoomType() + " " + room.roomPrice());
                    }
                    break;

                case 2:
                    System.out.println("Podaj imię gościa:");
                    String firstName = scanner.nextLine();

                    System.out.println("Podaj nazwisko gościa:");
                    String lastName = scanner.nextLine();

                    System.out.println("Podaj adres email gościa:");
                    String email = scanner.nextLine();

                    Guest guest = new Guest(firstName, lastName, email);

                    System.out.println("Podaj numer pokoju:");
                    int roomNumber = scanner.nextInt();
                    scanner.nextLine(); // consume newline

                    Room selectedRoom = myHotel.findRoom(roomNumber);

                    if (selectedRoom != null) {
                        LocalDate startDate = LocalDate.now();
                        System.out.println("Podaj datę rozpoczęcia (RRRR-MM-DD) [domyślnie dzisiaj]:");
                        String startDateInput = scanner.nextLine();
                        if (!startDateInput.trim().isEmpty()) {
                            try {
                                startDate = LocalDate.parse(startDateInput.trim());
                            } catch (Exception e) {
                                System.out.println("Niepoprawny format daty. Używam dzisiejszej daty.");
                            }
                        }

                        System.out.println("Na ile nocy?");
                        int numberOfNights = scanner.nextInt();
                        scanner.nextLine(); // consume newline

                        LocalDate endDate = startDate.plusDays(numberOfNights);

                        if (selectedRoom.isAvailable(startDate, endDate)) {
                            double totalCost = numberOfNights * selectedRoom.roomPrice();

                            System.out.println("Przetwarzanie rezerwacji dla " + firstName + " " + lastName + "...");
                            System.out.println("Całkowity koszt to: " + totalCost);

                            boolean success = bookingService.makeReservationWithTransaction(
                                guest, selectedRoom, startDate, endDate, totalCost,
                                guestRepository, reservationRepository, roomRepository
                            );

                            if (success) {
                                System.out.println("Rezerwacja zapisana pomyślnie w bazie danych!");
                            } else {
                                System.out.println("Błąd zapisu rezerwacji. Wycofano zmiany.");
                            }
                        } else {
                            System.out.println("Błąd: Pokój jest zajęty w tym przedziale czasowym!");
                        }
                    } else {
                        System.out.println("Błąd: Pokój nie istnieje!");
                    }
                    break;

                case 3:
                    System.out.println("Podaj numer ID rezerwacji do anulowania:");
                    int resId = scanner.nextInt();
                    scanner.nextLine();
                    reservationRepository.cancelReservationTransaction(resId);
                    break;

                case 4:
                    guestRepository.printGuestSpendingReport();
                    break;

                case 5:
                    System.out.println("Podaj numer pokoju:");
                    int newRoomNumber = scanner.nextInt();
                    scanner.nextLine();

                    System.out.println("Podaj typ pokoju (SINGLE, DOUBLE, TRIPLE, QUADRA, PENTA, SUITE):");
                    String typeInput = scanner.nextLine().toUpperCase();
                    RoomType newRoomType;
                    try {
                        newRoomType = RoomType.valueOf(typeInput);
                    } catch (IllegalArgumentException e) {
                        System.out.println("Nieprawidłowy typ pokoju.");
                        break;
                    }

                    Room newRoom = new Room(newRoomNumber, newRoomType, true);
                    myHotel.addRoom(newRoom);
                    System.out.println("Pokój dodany pomyślnie do bazy danych!");
                    break;

                case 6:
                    System.out.println("Podaj numer pokoju do usunięcia:");
                    int roomToDelete = scanner.nextInt();
                    scanner.nextLine();
                    myHotel.removeRoom(roomToDelete);
                    break;

                case 7:
                    System.out.println("Zamykanie systemu. Do widzenia!");
                    running = false;
                    break;

                default:
                    System.out.println("Nieprawidłowa opcja. Spróbuj ponownie.");
            }
        }

        scanner.close();
    }
}
