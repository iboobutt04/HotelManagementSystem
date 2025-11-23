import java.util.Optional;

public interface ManagementSystem {
    Optional<Booking> add(Booking item, RoomType type);
   void remove(Booking b);
   Booking contains(String name, String phone);
      void reportAll();
}


