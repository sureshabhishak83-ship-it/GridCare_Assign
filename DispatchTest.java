import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Supplier;

// Standalone test runner.
// Every actual cell comes from executing a test.
public final class DispatchTest {

    private static final List<String> rows = new ArrayList<>();
    private static int passed;

    public static void main(String[] args) throws IOException {

        rows.clear();
        passed = 0;

        rows.add("Test case ID,Description,Input,Expected result,Actual result,Pass/Fail");

        testNetwork();
        testPriority();
        testDispatch();
        testErrors();
        testStructures();

        Path file = Path.of(
                args.length == 0 ? "Test_Report.csv" : args[0]);

        Files.write(file, rows);

        System.out.println(
                passed + "/" + (rows.size() - 1)
                        + " passed. Results in " + file);

        if (passed != rows.size() - 1) {
            throw new AssertionError(
                    "A test failed. Review the CSV.");
        }
    }

    private static void testStructures() {
    }

    private static void testErrors() {

    }

    private static void testDispatch() {

    }

    private static void testPriority() {

    }

    private static void testNetwork() {

    }

    private static String cell(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private static void test(
            String description,
            String input,
            String expected,
            Supplier<String> run) {

        // The header is the first row, so the first test is TC01.
        String id = String.format(
                Locale.ROOT, "TC%02d", rows.size());

        String actual;

        try {
            actual = run.get();
        } catch (RuntimeException ex) {
            actual = ex.toString();
        }

        boolean ok = expected.equals(actual);

        if (ok) {
            passed++;
        }

        String status = ok ? "PASS" : "FAIL";

        System.out.println(
                id + " " + status + "  "
                        + description + "  /  " + actual);

        rows.add(String.join(",",
                id,
                cell(description),
                cell(input),
                cell(expected),
                cell(actual),
                status));
    }

    private static String message(Runnable action) {
        try {
            action.run();
            return "No error";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ex.getMessage();
        }
    }

    private static Dispatcher demo() {
        Dispatcher system =
                Scenario.createSystem(Scenario.network());

        Scenario.loadDemo(system);

        return system;
    }

    private static String ids(List<Fault> faults) {
        return String.join(" ",
                faults.stream().map(Fault::id).toList());
    }
}