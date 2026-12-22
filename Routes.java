import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// One Dijkstra search gives travel times from every reachable base.
public final class Routes {

    private final Map<String, Long> minutes;
    private final Map<String, String> nextStop;

    Routes(
            Map<String, Long> minutes,
            Map<String, String> nextStop) {
        this.minutes = Map.copyOf(minutes);
        this.nextStop = Map.copyOf(nextStop);
    }

    public long minutesFrom(String base) {
        return minutes.getOrDefault(base, Long.MAX_VALUE);
    }

    public Route from(String base) {
        if (!minutes.containsKey(base)) {
            throw new IllegalStateException(
                    "No open route from " + base + ".");
        }

        List<String> stops = new ArrayList<>();

        for (String stop = base; stop != null; stop = nextStop.get(stop)) {
            stops.add(stop);
        }

        return new Route(stops, minutes.get(base));
    }
}

