

public enum RoomType {
    STANDARD_1BR(100.0),
    STANDARD_2BR(200.0),
    STANDARD_3BR(300.0);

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
