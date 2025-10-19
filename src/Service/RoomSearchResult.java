package Service;

import Model.IRoom;
import java.util.Collection;
import java.util.Date;

public class RoomSearchResult {
    private final Collection<IRoom> rooms;
    private final Date checkInDate;
    private final Date checkOutDate;

    public RoomSearchResult(Collection<IRoom> rooms, Date checkInDate, Date checkOutDate) {
        this.rooms = rooms;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
    }

    public Collection<IRoom> getRooms() {
        return rooms;
    }

    public Date getCheckInDate() {
        return checkInDate;
    }

    public Date getCheckOutDate() {
        return checkOutDate;
    }

    public boolean isEmpty() {
        return rooms.isEmpty();
    }
}
