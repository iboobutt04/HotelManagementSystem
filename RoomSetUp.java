
import java.util.ArrayList;
import java.util.List;

public class RoomSetUp {

    public static List<Room> createAllRooms() {
        List<Room> rooms = new ArrayList<>();

        // 101–150 → 1BR
        for (int i = 101; i <= 102; i++) {
            rooms.add(new Room(i, RoomType.STANDARD_1BR));
        }

        // 151–200 → 2BR
        for (int i = 151; i <= 200; i++) {
            rooms.add(new Room(i, RoomType.STANDARD_2BR));
        }

        // 201–250 → 3BR
        for (int i = 201; i <= 250; i++) {
            rooms.add(new Room(i, RoomType.STANDARD_3BR));
        }

        return rooms;
    }
}
