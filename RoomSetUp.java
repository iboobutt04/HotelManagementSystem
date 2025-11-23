
import java.util.ArrayList;
import java.util.List;

public class RoomSetUp {

    public static List<Room> createAllRooms() {
        List<Room> rooms = new ArrayList<>();

        // 101–150 → 1BR
        for (int i = 101; i <= 102; i++) {
            rooms.add(new Room(i, RoomType.Standard_1_Bed));
        }

        // 151–200 → 2BR
        for (int i = 151; i <= 200; i++) {
            rooms.add(new Room(i, RoomType.Standard_2_Bed));
        }

        // 201–250 → 3BR
        for (int i = 201; i <= 250; i++) {
            rooms.add(new Room(i, RoomType.Standard_3_Bed));
        }

        return rooms;
    }
}
