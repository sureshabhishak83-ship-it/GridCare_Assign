import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public final class Main {
    private static final Scanner INPUT = new Scanner(System.in);

    private Main() {
    }

    public static void main(String[] args) {
        RoadNetwork network = Scenario.network();
        Dispatcher system = Scenario.createSystem(network);

        System.out.println("GRIDCARE    /    Power outage repair crew dispatch");
        System.out.println("Unit 19     /    Student " + Scenario.STUDENT_ID);
        System.out.println("Training simulation. Times are examples. Data lasts for this session.");

        for (RoadNetwork.Road road : network.roads()) {
            if (road.closed()) {
                System.out.println(road);
            }
        }

        if (args.length > 0 && args[0].equals("--demo")) {
            Scenario.loadDemo(system);
            System.out.println("Four sample calls loaded. Try 2, then 3, then 4.");
        }

        while (true) {
            menu(system);

            try {
                String choice = read("Choose an option");
                System.out.println();

                switch (choice) {
                    case "1" -> register(system, network);

                    case "2" ->
                            show("Incoming reports, oldest first", system.incoming());

                    case "3" -> {
                        system.processAll();
                        show("Waiting faults, highest priority first", system.pending());
                    }

                    case "4" -> {
                        Dispatch job = system.DispatchNext();
                        show("Travel times to the highest-priority fault", job.comparison());
                        System.out.println("Dispatched  " + job);
                        System.out.println("Problem     "
                                + system.findFault(job.faultId()).description());
                    }

                    case "5" -> {
                        Dispatch job = system.undoLast();
                        System.out.println("Returned " + job.faultId()
                                + " to waiting. " + job.crewId() + " is available.");
                    }

                    case "6" -> {
                        show("Active dispatches", system.active());

                        if (system.activeCount() > 0) {
                            Fault done = system.completeRepair(
                                    read("Fault ID to complete"));

                            System.out.println("Resolved " + done.id() + ". "
                                    + done.crewId() + " is available at base.");
                        }
                    }

                    case "7" -> manageCrews(system, network);

                    case "8" -> search(system);

                    case "9" ->
                            show("Active dispatches, newest first", system.active());

                    case "10" -> {
                        show("Crew bases", network.bases());
                        show("Two-way roads and simulated times", network.roads());
                    }

                    case "11" -> {
                        String start = place(
                                network.locations(), "Starting location");

                        String end = place(
                                network.locations(), "Destination");

                        System.out.println("Fastest open route  "
                                + network.shortestRoute(start, end));
                    }

                    case "12" ->
                            show("All reports, in arrival order", system.arrivals());

                    case "13" -> {
                        Scenario.loadDemo(system);
                        show("Four demo calls, oldest first", system.incoming());
                    }

                    case "14" ->
                            System.out.println("Processed  " + system.processNext());

                    case "0" -> {
                        System.out.println("Session ended.");
                        return;
                    }

                    default ->
                            System.out.println("Choose a menu number from 0 to 14.");
                }

            } catch (NoSuchElementException ex) {
                System.out.println("Input ended. Session closed.");
                return;

            } catch (IllegalArgumentException | IllegalStateException ex) {
                System.out.println("Notice  " + ex.getMessage());
            }
        }
    }

    private static void menu(Dispatcher system) {
        System.out.printf("%n--- Incoming %d    Waiting %d    Active %d ---%n",
                system.incomingCount(),
                system.pendingCount(),
                system.activeCount());

        System.out.println(" 1  Register a fault           8  Search fault or crew ID");
        System.out.println(" 2  View FIFO intake           9  Active dispatches");
        System.out.println(" 3  Process all and rank      10  Roads and closures");
        System.out.println(" 4  Dispatch next             11  Find shortest route");
        System.out.println(" 5  Undo last dispatch        12  All fault records");
        System.out.println(" 6  Complete repair           13  Load example calls");
        System.out.println(" 7  Manage crews              14  Process oldest call");
        System.out.println(" 0  Exit");
    }

    private static String read(String prompt) {
        System.out.print(prompt + " > ");
        return INPUT.nextLine().trim();
    }

    private static int number(String prompt) {
        try {
            return Integer.parseInt(read(prompt));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Enter a whole number within the integer range.");
        }
    }

    private static String place(List<String> choices, String prompt) {
        for (int i = 0; i < choices.size(); i++) {
            System.out.printf("%2d  %-18s", i + 1, choices.get(i));

            if (i % 3 == 2 || i == choices.size() - 1) {
                System.out.println();
            }
        }

        String input = read(prompt + " (name or number)");

        for (int i = 0; i < choices.size(); i++) {
            if (input.equals(String.valueOf(i + 1))
                    || choices.get(i).equalsIgnoreCase(input)) {
                return choices.get(i);
            }
        }

        throw new IllegalArgumentException(
                "Unknown location. Choose a listed place.");
    }

    private static void register(Dispatcher system, RoadNetwork network) {
        String location = place(
                network.locations(), "Outage location");

        Category[] categories = Category.values();

        for (int i = 0; i < categories.length; i++) {
            System.out.println((i + 1) + "  " + categories[i]
                    + "  (priority " + categories[i].rank() + ")");
        }

        int selection = number("Category number");

        if (selection < 1 || selection > categories.length) {
            throw new IllegalArgumentException(
                    "Choose a listed category.");
        }

        int customers = number("Number of affected customers");

        if (customers < 1) {
            throw new IllegalArgumentException(
                    "Affected customers must be positive.");
        }

        String description = read("What happened?");

        Fault fault = system.registerFault(
                location,
                categories[selection - 1],
                customers,
                description);

        System.out.println("Registered  " + fault);
    }

    private static void manageCrews(
            Dispatcher system, RoadNetwork network) {
        show("Repair crews", system.crews());

        System.out.println(
                "1  Add crew    2  Switch duty status    3  Change base    0  Back");

        switch (read("Crew action")) {
            case "1" -> {
                String id = read("New crew ID, e.g. C04");
                String name = read("Crew name");

                System.out.println(system.addCrew(
                        id,
                        name,
                        place(network.bases(), "Base")));
            }

            case "2" -> {
                Crew crew = system.findCrew(read("Crew ID"));
                system.setOnDuty(crew.id(), !crew.onDuty());
                System.out.println(crew);
            }

            case "3" -> {
                Crew crew = system.findCrew(read("Crew ID"));

                system.changeBase(
                        crew.id(),
                        place(network.bases(), "New base"));

                System.out.println(crew);
            }

            case "0" -> {
            }

            default ->
                    throw new IllegalArgumentException(
                            "Choose a crew action from 0 to 3.");
        }
    }

    private static void search(Dispatcher system) {
        String id = read("Fault or crew ID, e.g. F003 or C02")
                .toUpperCase(Locale.ROOT);

        if (id.startsWith("C")) {
            System.out.println(system.findCrew(id));
        } else {
            Fault fault = system.findFault(id);
            System.out.println(fault);
            System.out.println("Problem  " + fault.description());
        }
    }

    private static void show(String heading, List<?> rows) {
        System.out.println(heading);

        if (rows.isEmpty()) {
            System.out.println("  No records.");
        }

        for (Object row : rows) {
            System.out.println("  " + row);
        }
    }
}


