package Model;

public class Room implements IRoom{
    public String getRoomNumber(){
        return roomNumber;

    }
    public Double getRoomPrice(){
        return price;

    }

    @Override
    public RoomType getRoomType() {
        return roomtype;

    }
    public boolean isFree(){
        return price==0.0;

    }
    private final String roomNumber;
    private final Double price;
    private final RoomType roomtype;
    public Room(String roomNumber, Double price, RoomType roomtype){
        if (roomNumber == null || roomNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Room number cannot be empty or null.");
        }

        this.roomNumber = roomNumber;
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }

        this.price = price;
        this.roomtype = roomtype;
    }
    @Override
    public String toString() {
        return "Room [Number=" + roomNumber + ", Price=$" + price + ", Type=" + roomtype + "]";
    }


}
