package dou.demo.threads;

import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.FailedException;
import java.util.concurrent.StructuredTaskScope.Joiner;
import java.util.concurrent.StructuredTaskScope.Subtask;
import java.util.stream.Collectors;

///  here is the short and sweet example for the structured concurrency simulation
/// you can and should (please find time in anycase) read more about them here - https://openjdk.org/jeps/505
public class SpaceJumpSimulator {

    private static String getFragmentA() throws InterruptedException {
        IO.println("  [NAV] Retrieving fragment A...");
        Thread.sleep(1000);
        IO.println("  [NAV] SUCCESS: Got fragment A [A-123]");
        return "A-123";
    }

    private static String getFragmentB() throws InterruptedException {
        IO.println("  [ENG] Retrieving fragment B...");
        Thread.sleep(3000);
        IO.println("  [ENG] SUCCESS: Got fragment B [B-456]");
        return "B-456";
    }

    private static String getFragmentC_Fails() throws InterruptedException {
        IO.println("  [SCI] Retrieving fragment C...");
        Thread.sleep(2000);
        IO.println("  [SCI] FAILURE: Subsystem offline!");
        throw new RuntimeException("SCI subsystem offline");
    }

    public void simulate() throws InterruptedException {
        runSuccessCase();
        runFailureCase();
    }

    private void runSuccessCase() throws InterruptedException {
        IO.println("\n[JumpSimulator] Attempting jump key assembly... (Success Case)");

        try (var scope = StructuredTaskScope.open(Joiner.allSuccessfulOrThrow())) {

            Subtask<String> fragA = scope.fork(SpaceJumpSimulator::getFragmentA);
            Subtask<String> fragB = scope.fork(SpaceJumpSimulator::getFragmentB);

            var stream = scope.join();

            String jumpKey = stream.map(Subtask::get)
                .map(Object::toString)
                .collect(Collectors.joining("-"));

            IO.println("\n--- ASSEMBLY SUCCESSFUL ---");
            IO.println("Combined Jump Key: " + jumpKey);

        } catch (FailedException e) {
            System.err.println("\n--- ASSEMBLY FAILED (Success Case) ---");
            System.err.println("REASON: " + e.getCause().getMessage());
        }
    }

    private void runFailureCase() throws InterruptedException {
        IO.println("\n[JumpSimulator] Attempting jump key assembly... (Failure Case)");

        try (var scope = StructuredTaskScope.open(Joiner.allSuccessfulOrThrow())) {

            Subtask<String> fragA = scope.fork(SpaceJumpSimulator::getFragmentA);
            Subtask<String> fragC = scope.fork(SpaceJumpSimulator::getFragmentC_Fails);
            Subtask<String> fragB = scope.fork(SpaceJumpSimulator::getFragmentB);

            IO.println("[JumpSimulator] Waiting for all fragments...");

            scope.join();

            // This code is unreachable
            IO.println("\n--- ASSEMBLY SUCCESSFUL ---");

        } catch (FailedException e) {
            System.err.println("\n--- ASSEMBLY FAILED (Failure Case) ---");
            System.err.println("REASON: " + e.getCause().getMessage());
            System.err.println("Note: All tasks were allowed to finish before this error was thrown");
        }
    }
}

