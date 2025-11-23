

public class Room {
    private final int roomNumber;
    private final RoomType type;
    private boolean occupied = false;

    public Room(int roomNumber, RoomType type) {
        this.roomNumber = roomNumber;
        this.type = type;
    }

    public int getRoomNumber() { return roomNumber; }
    public RoomType getType() { return type; }

    public boolean isOccupied() { return occupied; }
    public void setOccupied(boolean occupied) { this.occupied = occupied; }

    @Override
    public String toString() {
        return "Room " + roomNumber + " (" + type + ") - "
                + (occupied ? "Occupied" : "Available");
    }

}
