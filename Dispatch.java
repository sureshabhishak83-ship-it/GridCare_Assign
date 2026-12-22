
import java.util.List;

// Stores details of a successful crew assignment
public record Dispatch(
        String faultId,
        String crewId,
        Route route,
        List<String> comparison) {

    // Compact constructor
    public Dispatch {
        comparison = List.copyOf(comparison);
    }

    // Display dispatch information
    @Override
    public String toString() {
        return crewId + " assigned to " + faultId
                + "  /  " + route;
    }
}










