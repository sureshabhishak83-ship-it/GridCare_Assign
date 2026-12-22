public final class Scenario {

    public static final String STUDENT_ID = "02002442";

    private Scenario() {
    }

    public static int closureCount(String id) {
        if (id == null || !id.matches("[0-9]+")) {
            throw new IllegalArgumentException(
                    "Student ID must contain digits only.");
        }

        int lastDigit = id.charAt(id.length() - 1) - '0';

        return lastDigit <= 4 ? 1 : 2;
    }

    public static RoadNetwork network() {
        int closures = closureCount(STUDENT_ID);

        RoadNetwork map = new RoadNetwork();

        map.addLocation("Dehiwala", true);
        map.addLocation("Moratuwa", true);
        map.addLocation("Maharagama", true);
        map.addLocation("Mount Lavinia", false);
        map.addLocation("Ratmalana", false);
        map.addLocation("Kalubowila", false);
        map.addLocation("Boralesgamuwa", false);
        map.addLocation("Nugegoda", false);
        map.addLocation("Kotte", false);
        map.addLocation("Piliyandala", false);

        // A closed edge stays visible on the map but Dijkstra skips it.
        map.addRoad("Dehiwala", "Mount Lavinia", 5, closures >= 1);
        map.addRoad("Dehiwala", "Kalubowila", 6, false);
        map.addRoad("Kalubowila", "Mount Lavinia", 9, false);
        map.addRoad("Moratuwa", "Ratmalana", 6, false);
        map.addRoad("Ratmalana", "Mount Lavinia", 7, false);
        map.addRoad("Mount Lavinia", "Boralesgamuwa", 12, false);
        map.addRoad("Maharagama", "Boralesgamuwa", 8, false);
        map.addRoad("Ratmalana", "Boralesgamuwa", 10, false);
        map.addRoad("Kalubowila", "Nugegoda", 7, false);
        map.addRoad("Nugegoda", "Boralesgamuwa", 8, false);
        map.addRoad("Nugegoda", "Maharagama", 10, false);
        map.addRoad("Nugegoda", "Kotte", 9, false);
        map.addRoad("Kotte", "Maharagama", 12, false);
        map.addRoad("Boralesgamuwa", "Piliyandala", 9, false);
        map.addRoad("Piliyandala", "Moratuwa", 12, closures == 2);
        return map;
    }

    public static Dispatcher createSystem(RoadNetwork network) {
        Dispatcher system = new Dispatcher(network);

        system.addCrew("C01", "Coastal", "Dehiwala");
        system.addCrew("C02", "Southern", "Moratuwa");
        system.addCrew("C03", "Central", "Maharagama");
        return system;
    }

    public static void loadDemo(Dispatcher system) {
        if (!system.arrivals().isEmpty()) {
            throw new IllegalStateException(
                    "Start a fresh session to load the demo.");
        }

        system.registerFault(
                "Maharagama", Category.HOME, 200, "Street without power");

        system.registerFault(
                "Kotte", Category.SCHOOL, 60, "Classrooms without power");

        system.registerFault(
                "Mount Lavinia", Category.HOSPITAL, 40, "Hospital feeder outage");

        system.registerFault(
                "Piliyandala", Category.WATER_STATION, 20, "Pump supply failure");
    }
}

