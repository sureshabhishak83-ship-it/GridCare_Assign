import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class RoadNetwork {

    public record Road(String a, String b, int minutes, boolean closed) {
        @Override
        public String toString() {
            return a + " <-> " + b + "  " + minutes + " min"
                    + (closed ? "  [CLOSED - FLOOD]" : "");
        }
    }

    private record Step(String place, long minutes) {
    }

    // Each road is listed once for display and twice for two-way traversal.
    private final List<Road> roads = new ArrayList<>();

    private final Map<String, List<Road>> adjacent = new LinkedHashMap<>();

    private final Map<String, String> names = new HashMap<>();

    private final List<String> bases = new ArrayList<>();

    private static String key(String text) {
        return text == null
                ? ""
                : text.trim().toLowerCase(java.util.Locale.ROOT);
    }

    public void addLocation(String name, boolean substation) {
        String key = key(name);

        if (key.isEmpty() || names.containsKey(key)) {
            throw new IllegalArgumentException(
                    "Location must be unique and non-empty.");
        }

        String place = name.trim();

        names.put(key, place);
        adjacent.put(place, new ArrayList<>());

        if (substation) {
            bases.add(place);
        }
    }

    public String location(String text) {
        String place = names.get(key(text));

        if (place == null) {
            throw new IllegalArgumentException(
                    "Unknown location. Choose a listed place.");
        }
        return place;
    }

    public String base(String name) {
        String place = location(name);

        if (!bases.contains(place)) {
            throw new IllegalArgumentException(
                    "Choose a substation for the crew base.");
        }
        return place;
    }

    public List<String> locations() {
        return List.copyOf(adjacent.keySet());
    }

    public List<String> bases() {
        return List.copyOf(bases);
    }

    public List<Road> roads() {
        return List.copyOf(roads);
    }

    public void addRoad(
            String from,
            String to,
            int minutes,
            boolean closed) {
        String a = location(from);
        String b = location(to);

        if (a.equals(b) || minutes <= 0) {
            throw new IllegalArgumentException(
                    "Use two different places and positive minutes.");
        }

        for (Road existing : adjacent.get(a)) {
            if (existing.a().equals(b) || existing.b().equals(b)) {
                throw new IllegalArgumentException(
                        "That road already exists.");
            }
        }

        Road road = new Road(a, b, minutes, closed);

        roads.add(road);
        adjacent.get(a).add(road);
        adjacent.get(b).add(road);
    }

    // Start at the fault. Roads are undirected, so times also work in reverse.
    public Routes dijkstra(String destination) {
        String target = location(destination);

        Map<String, Long> best = new HashMap<>();
        Map<String, String> next = new HashMap<>();

        MinHeap<Step> frontier = new MinHeap<>(
                Comparator.comparingLong(Step::minutes)
                        .thenComparing(Step::place));

        best.put(target, 0L);
        frontier.offer(new Step(target, 0));

        while (!frontier.isEmpty()) {
            Step current = frontier.poll();
            String here = current.place();

            // A shorter route may have entered the heap since this entry was added.
            if (current.minutes() != best.get(here)) {
                continue;
            }

            for (Road road : adjacent.get(here)) {
                if (road.closed()) {
                    continue;
                }

                String neighbour = road.a().equals(here)
                        ? road.b()
                        : road.a();

                long candidate = current.minutes() + road.minutes();

                if (candidate < best.getOrDefault(neighbour, Long.MAX_VALUE)) {
                    best.put(neighbour, candidate);
                    next.put(neighbour, here);

                    frontier.offer(new Step(neighbour, candidate));
                }
            }
        }

        return new Routes(best, next);
    }

    public Route shortestRoute(String from, String to) {
        return dijkstra(to).from(location(from));
    }
}

