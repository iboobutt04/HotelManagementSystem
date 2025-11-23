

public enum RoomType {
    Standard_1_Bed(100.0),
    Standard_2_Bed(200.0),
    Standard_3_Bed(300.0);

    private final double pricePerNight;

    RoomType(double pricePerNight) {
        this.pricePerNight = pricePerNight;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    @Override
    public String toString() {
        return name() + " ($" + pricePerNight + ")";
    }
}
