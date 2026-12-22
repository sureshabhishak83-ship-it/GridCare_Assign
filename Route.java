import java.util.List;

// The stops are always in travel order, from the crew's base to the outage.
public record Route(List<String> stops, long minutes) {
    public Route {
        stops = List.copyOf(stops);
    }

    @Override
    public String toString() {
        return String.join(" -> ", stops)
                + "  (" + minutes + " min)";
    }
}

