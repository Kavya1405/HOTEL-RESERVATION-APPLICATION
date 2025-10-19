package Service;

import Model.*;
import api.*;
import java.util.*;

public class ReservationService {
    private static final ReservationService instance = new ReservationService();

    private final Map<String, IRoom> rooms = new HashMap<>();

    private final Set<Reservation> reservations = new HashSet<>();

    private ReservationService() {}

    public static ReservationService getInstance() {
        return instance;
    }
    public void addRoom(IRoom room) {
        if (room == null) {
            System.out.println("Cannot add null room.");
            return;
        }
        String roomNumber = room.getRoomNumber();
        if (roomNumber == null || roomNumber.trim().isEmpty()) {
            System.out.println("Room number cannot be null or empty. Skipping.");
            return;
        }
        if (rooms.containsKey(roomNumber)) {
            System.out.println("Room already exists: " + roomNumber);
            return;
        }
        rooms.put(roomNumber, room);
        System.out.println("Room added: " + roomNumber);
    }

    public IRoom getARoom(String roomId) {
        return rooms.get(roomId);
    }

    public Collection<IRoom> getAllRooms() {
        return Collections.unmodifiableCollection(rooms.values());
    }

    public Reservation reserveARoom(Customer customer, IRoom room, Date checkinDate, Date checkoutDate) {

        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }
        if (room == null) {
            throw new IllegalArgumentException("Room cannot be null.");
        }
        if (checkinDate == null || checkoutDate == null) {
            throw new IllegalArgumentException("Check-in and check-out dates cannot be null.");
        }


        if (!checkinDate.before(checkoutDate)) {
            throw new IllegalArgumentException("Check-in date must be before check-out date.");
        }

        if (!rooms.containsKey(room.getRoomNumber())) {
            throw new IllegalArgumentException("Room does not exist: " + room.getRoomNumber());
        }

        if (!isRoomAvailable(room, checkinDate, checkoutDate)) {
            throw new IllegalArgumentException("Room " + room.getRoomNumber() + " is not available for the given date range.");
        }

        Reservation reservation = new Reservation(customer, room, checkinDate, checkoutDate);
        reservations.add(reservation);
        System.out.println("Reservation created: " + reservation);
        return reservation;
    }
    /*public RoomSearchResult findRooms(Date checkInDate, Date checkOutDate) {
        if (checkInDate == null || checkOutDate == null) {
            throw new IllegalArgumentException("Dates cannot be null.");
        }
        if (!checkInDate.before(checkOutDate)) {
            throw new IllegalArgumentException("Check-in date must be before check-out date.");
        }

        Collection<IRoom> available = findAvailableRoomsForRange(checkInDate, checkOutDate);
        if (!available.isEmpty()) {
            return new RoomSearchResult(available, checkInDate, checkOutDate);
        }

        // Try recommended (+7 days)
        Calendar cal = Calendar.getInstance();
        cal.setTime(checkInDate);
        cal.add(Calendar.DATE, 7);
        Date newCheckIn = cal.getTime();

        cal.setTime(checkOutDate);
        cal.add(Calendar.DATE, 7);
        Date newCheckOut = cal.getTime();

        Collection<IRoom> altAvailable = findAvailableRoomsForRange(newCheckIn, newCheckOut);

        if (!altAvailable.isEmpty()) {
            System.out.println("No rooms available for given dates. Recommended: " + newCheckIn + " to " + newCheckOut);
            return new RoomSearchResult(altAvailable, newCheckIn, newCheckOut);
        }

        return new RoomSearchResult(Collections.emptyList(), checkInDate, checkOutDate);
    }*/


    /*public Collection<IRoom> findRooms(Date checkInDate, Date checkOutDate) {
        if (checkInDate == null || checkOutDate == null) {
            throw new IllegalArgumentException("Dates cannot be null.");
        }
        if (!checkInDate.before(checkOutDate)) {
            throw new IllegalArgumentException("Check-in date must be before check-out date.");
        }

        Collection<IRoom> available = findAvailableRoomsForRange(checkInDate, checkOutDate);
        if (!available.isEmpty()) {
            return available;
        }

        final int lookaheadDays = 7;
        Calendar cal = Calendar.getInstance();
        cal.setTime(checkInDate);

        for (int offset = 1; offset <= lookaheadDays; offset++) {

            cal.setTime(checkInDate);
            cal.add(Calendar.DATE, offset);
            Date newCheckIn = cal.getTime();

            cal.setTime(checkOutDate);
            cal.add(Calendar.DATE, offset);
            Date newCheckOut = cal.getTime();

            Collection<IRoom> altAvailable = findAvailableRoomsForRange(newCheckIn, newCheckOut);
            if (!altAvailable.isEmpty()) {
                System.out.println("No rooms available for given dates. Recommended: " + newCheckIn + " to " + newCheckOut);
                return altAvailable;
            } else {

                System.out.println("No rooms available for given dates. Recommended: " + newCheckIn + " to " + newCheckOut);
            }
        }

        return Collections.emptyList();
    }*/
    public RoomSearchResult findRooms(Date checkIn, Date checkOut) {
        Collection<IRoom> available = findAvailableRoomsForRange(checkIn, checkOut);
        if (!available.isEmpty()) {
            return new RoomSearchResult(available, checkIn, checkOut);
        }

        // Recommended dates
        final int lookaheadDays = 7;
        Calendar cal = Calendar.getInstance();
        cal.setTime(checkIn);

        for (int offset = 1; offset <= lookaheadDays; offset++) {
            cal.setTime(checkIn);
            cal.add(Calendar.DATE, offset);
            Date newCheckIn = cal.getTime();

            cal.setTime(checkOut);
            cal.add(Calendar.DATE, offset);
            Date newCheckOut = cal.getTime();

            Collection<IRoom> altAvailable = findAvailableRoomsForRange(newCheckIn, newCheckOut);
            if (!altAvailable.isEmpty()) {
                System.out.println("No rooms available for given dates. Recommended: " + newCheckIn + " to " + newCheckOut);
                return new RoomSearchResult(altAvailable, newCheckIn, newCheckOut);
            }
        }

        return new RoomSearchResult(Collections.emptyList(), checkIn, checkOut);
    }


    public Collection<Reservation> getCustomersReservation(Customer customer) {
        List<Reservation> list = new ArrayList<>();
        if (customer == null) {
            return list;
        }
        for (Reservation r : reservations) {
            if (r.getCustomer() != null && r.getCustomer().getEmail().equals(customer.getEmail())) {
                list.add(r);
            }
        }
        return list;
    }

    public void printAllReservation() {
        if (reservations.isEmpty()) {
            System.out.println("No reservations to display.");
        } else {
            for (Reservation r : reservations) {
                System.out.println(r);
            }
        }
    }


    private boolean isRoomAvailable(IRoom room, Date checkInDate, Date checkOutDate) {
        if (room == null) return false;
        for (Reservation existing : reservations) {
            if (existing.getRoom() == null) continue;
            if (!existing.getRoom().getRoomNumber().equals(room.getRoomNumber())) {
                continue;
            }
            Date exCheckIn = existing.getCheckInDate();
            Date exCheckOut = existing.getCheckOutDate();
            if (checkOutDate.compareTo(exCheckIn) <= 0 || checkInDate.compareTo(exCheckOut) >= 0) {
                continue;
            } else {

                return false;
            }
        }
        return true;
    }


    private Collection<IRoom> findAvailableRoomsForRange(Date checkInDate, Date checkOutDate) {
        List<IRoom> available = new ArrayList<>();
        for (IRoom room : rooms.values()) {
            if (isRoomAvailable(room, checkInDate, checkOutDate)) {
                available.add(room);
            }
        }
        return available;
    }
}
