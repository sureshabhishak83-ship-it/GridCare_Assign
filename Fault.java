
import java.util.Comparator;
import java.util.Locale;

public class Fault {

    // Fault status
    public enum Status {
        RECEIVED,
        WAITING,
        ASSIGNED,
        RESOLVED
    }

    // Priority comparator
    public static final Comparator<Fault> PRIORITY =
            Comparator.comparingInt((Fault f) -> f.category.rank())
                    .thenComparing(
                            Comparator.comparingInt(Fault::customers).reversed()
                    )
                    .thenComparingInt(f -> f.sequence);

    // Immutable fields
    private final int sequence;
    private final String id;
    private final String location;
    private final Category category;
    private final int customers;
    private final String description;

    // Mutable fields
    private Status status = Status.RECEIVED;
    private String crewId;

    // Constructor
    public Fault(int sequence, String location, Category category,
                 int customers, String description) {

        this.sequence = sequence;
        this.id = String.format(Locale.ROOT, "F%03d", sequence);
        this.location = location;
        this.category = category;
        this.customers = customers;
        this.description = description;
    }

    // Getter methods
    public String id() {
        return id;
    }

    public String location() {
        return location;
    }

    public Category category() {
        return category;
    }

    public int customers() {
        return customers;
    }

    public String description() {
        return description;
    }

    public Status status() {
        return status;
    }

    public String crewId() {
        return crewId;
    }

    // Change status to waiting
    void markWaiting() {
        status = Status.WAITING;
        crewId = null;
    }

    // Assign a repair crew
    void assignTo(String crewId) {
        status = Status.ASSIGNED;
        this.crewId = crewId;
    }

    // Mark fault as resolved
    void resolve() {
        status = Status.RESOLVED;
    }

    // Display fault details
    @Override
    public String toString() {
        return id + "  " + category + " at " + location + "  ("
                + customers + " affected)  " + status
                + (crewId == null ? "" : "  " + crewId);
    }
}
