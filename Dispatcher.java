import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class Dispatcher {

    private final RoadNetwork network;

    // Queue for newly registered faults
    private final LinkedQueue<Fault> intake = new LinkedQueue<>();

    // MinHeap for prioritising waiting faults
    private final MinHeap<Fault> waiting =
            new MinHeap<>(Fault.PRIORITY);

    // Stack for active dispatches and undo operation
    private final Deque<Dispatch> active = new ArrayDeque<>();

    // Stores all registered crews
    private final Map<String, Crew> crews = new LinkedHashMap<>();

    // Stores all registered faults
    private final Map<String, Fault> faults = new HashMap<>();

    // Maintains fault registration order
    private final List<Fault> arrivalLog = new ArrayList<>();

    public Dispatcher(RoadNetwork network) {
        if (network == null) {
            throw new IllegalArgumentException(
                    "Road network cannot be null.");
        }

        this.network = network;
    }

    // Standardise IDs
    private static String key(String id) {
        return id == null
                ? ""
                : id.trim().toUpperCase(Locale.ROOT);
    }

    // Validate required text
    private static String required(String text, String field) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(
                    field + " cannot be blank.");
        }

        return text.trim();
    }

    // Register a new repair crew
    public Crew addCrew(String id, String name, String base) {
        id = key(id);

        if (!id.matches("C[0-9]{1,6}")) {
            throw new IllegalArgumentException(
                    "Use C followed by 1 to 6 digits, e.g. C04.");
        }

        if (crews.containsKey(id)) {
            throw new IllegalArgumentException(
                    "Crew ID already exists.");
        }

        Crew crew = new Crew(
                id,
                required(name, "Crew name"),
                network.base(base)
        );

        crews.put(id, crew);
        return crew;
    }

    // Find a crew using its ID
    public Crew findCrew(String id) {
        Crew crew = crews.get(key(id));

        if (crew == null) {
            throw new IllegalArgumentException(
                    "Unknown crew ID.");
        }

        return crew;
    }

    // Check whether a crew is idle
    private Crew idleCrew(String id) {
        Crew crew = findCrew(id);

        if (crew.isBusy()) {
            throw new IllegalStateException(
                    "Complete or undo the assignment first.");
        }

        return crew;
    }

    // Change crew duty status
    public void setOnDuty(String id, boolean value) {
        idleCrew(id).setOnDuty(value);
    }

    // Change crew base location
    public void changeBase(String id, String base) {
        idleCrew(id).moveTo(network.base(base));
    }

    // Register a new power outage fault
    public Fault registerFault(
            String location,
            Category category,
            int customers,
            String details) {

        String place = network.location(location);

        if (category == null) {
            throw new IllegalArgumentException(
                    "Select a fault category.");
        }

        if (customers <= 0) {
            throw new IllegalArgumentException(
                    "Affected customers must be positive.");
        }

        Fault fault = new Fault(
                arrivalLog.size() + 1,
                place,
                category,
                customers,
                required(details, "Fault description")
        );

        faults.put(fault.id(), fault);
        arrivalLog.add(fault);

        // Add fault to incoming queue
        intake.enqueue(fault);

        return fault;
    }

    // Find a fault using its ID
    public Fault findFault(String id) {
        Fault fault = faults.get(key(id));

        if (fault == null) {
            throw new IllegalArgumentException(
                    "Unknown fault ID.");
        }

        return fault;
    }

    // Process the next incoming fault
    public Fault processNext() {
        if (intake.isEmpty()) {
            throw new IllegalStateException(
                    "The intake queue is empty.");
        }

        Fault fault = intake.dequeue();

        fault.markWaiting();

        // Add fault to priority heap
        waiting.offer(fault);

        return fault;
    }

    // Process all incoming faults
    public void processAll() {
        while (!intake.isEmpty()) {
            processNext();
        }
    }

    // Return all registered crews
    public List<Crew> crews() {
        return List.copyOf(crews.values());
    }

    // Return all registered faults
    public List<Fault> arrivals() {
        return List.copyOf(arrivalLog);
    }

    // Return incoming faults
    public List<Fault> incoming() {
        return intake.snapshot();
    }

    // Return waiting faults in priority order
    public List<Fault> pending() {
        return waiting.sortedCopy();
    }

    // Active assignments are listed newest first
    public List<Dispatch> active() {
        return List.copyOf(active);
    }

    public int incomingCount() {
        return intake.size();
    }

    public int pendingCount() {
        return waiting.size();
    }

    public int activeCount() {
        return active.size();
    }

    public Dispatch DispatchNext() {
        return null;
    }

    public Dispatch undoLast() {
        Dispatch o = null;
        return o;
    }

    public Fault completeRepair(String faultIdToComplete) {
        Fault o = null;
        return null;
    }
}
