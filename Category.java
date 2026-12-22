
public enum Category {

    HOSPITAL(1, "Hospital"),
    WATER_STATION(1, "Water pumping station"),
    SCHOOL(2, "School"),
    BUSINESS(3, "Business"),
    HOME(4, "Home");

    private final int rank;
    private final String label;

    Category(int rank, String label) {
        this.rank = rank;
        this.label = label;
    }

    // Getter method for rank
    public int rank() {
        return rank;
    }

    // Converts category into readable text
    @Override
    public String toString() {
        return label;
    }
}
