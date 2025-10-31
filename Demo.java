import static java.lang.String.format;

import dou.demo.ClusterGatherer;
import dou.demo.signals.AsteroidWarning;
import dou.demo.signals.CatSignal;
import dou.demo.signals.SpaceNoise;
import dou.demo.signals.SpaceSignal;
import dou.demo.spaceships.WarShip;
import dou.demo.threads.SpaceJumpSimulator;
import dou.demo.threads.SpaceThreadsSimulator;
import java.util.concurrent.StructuredTaskScope.FailedException;
import java.util.concurrent.StructuredTaskScope.Joiner;
import java.util.concurrent.StructuredTaskScope.Subtask;
import org.apache.commons.lang3.StringUtils;

public static final ScopedValue<String> CURRENT_SECTOR = ScopedValue.newInstance();

void main() {
// 1. That's Hello world
//    sayHello();

// 2. That's pattern matching
    var superCat = new CatSignal("Barsik", "Mars", 9001);
    var normalAsteroid = new AsteroidWarning("B-456", 50.0, 3);

    IO.println(interpretSignal(superCat));
    IO.println(interpretSignal(normalAsteroid));

    IO.println(StringUtils.center("Next", 11, "-"));

// 3. That's flexible constructor super calls
//    var oldShip = new WarShip(50);
    var ship = new WarShip(1000000, "FANCY");

    IO.println(StringUtils.center("Next", 11, "-"));
// 4. Example for virtual threads
    var simulator = new SpaceThreadsSimulator();
    try {
        simulator.simulate();
    } catch (InterruptedException _) {
        // that's not this good example, but I just wanned to show you how it can be
    }

    IO.println(StringUtils.center("Next", 11, "-"));
// 5. Structured Concurrency for virtual threads
    var structuredSimulator = new SpaceJumpSimulator();
    try {
        structuredSimulator.simulate();
    } catch (InterruptedException _) {
        // that's not this good example, but I just wanned to show you how it can be
    }

    IO.println(StringUtils.center("Next", 11, "-"));
// 6. Scoped value
    processSectorConcurrently("A-SECTOR", List.of(
        superCat,
        normalAsteroid
    ));

    IO.println(StringUtils.center("Next", 11, "-"));
// 7. Gatherers
    var signalsAlpha = List.of(
        new CatSignal("Whiskers", "Mars", 500),
        new CatSignal("Fluffy", "Venus", 9001),
        new AsteroidWarning("A-123", 200.0, 3), // <-- Break in the cluster
        new CatSignal("Snowball", "Jupiter", 300) // <-- New cluster
    );

    IO.println(StringUtils.center("Next", 11, "-"));

// We are looking for "clusters" of signals from cats
    signalsAlpha.stream().gather(new ClusterGatherer()).forEach(IO::println);

}

private void sayHello() {
    String name = IO.readln("Enter your name, please: ");
    IO.println(format("Hello and welcome, %s!", name));
    IO.println(StringUtils.center("Bye bye", 11, "-"));
}

String interpretSignal(SpaceSignal signal) {

    return switch (signal) {
        case CatSignal(var name, _, var purr) when purr > 9000 -> String.format("!!! %s PURRING OVER 9000! That's what we call super cat!", name);

        case CatSignal(var name, var planet, _) -> String.format("Regular signal %s from planet %s", name, planet);

        case AsteroidWarning(_, var prox, var danger) when danger >= 8 && prox < 15.0 -> String.format("CRITICAL DANGER! Level %s, proximity %s!", danger, prox);

        case AsteroidWarning(var id, _, _) -> String.format("Regular asteroid %s", id);
        case SpaceNoise _ -> "That's just space noise. Chill out";
    };

}

void processSectorConcurrently(String sectorName, List<SpaceSignal> signals) {
    IO.println(String.format("--- Starting parallel processing for sector: %s ---", sectorName));

    try {
        Collection<String> results = ScopedValue.where(CURRENT_SECTOR, sectorName)
            .call(() -> {

                try (var scope = StructuredTaskScope.open(Joiner.awaitAllSuccessfulOrThrow())) {

                    List<Subtask<String>> tasks = signals.stream()
                        .map(signal -> scope.fork(() -> interpretSignal(signal)))
                        .toList();

                    // Wait for all tasks to complete or one to fail.
                    scope.join();

                    // All tasks succeeded, collect the results.
                    return tasks.stream()
                        .map(StructuredTaskScope.Subtask::get)
                        .collect(Collectors.toList());
                } catch (FailedException ex) {
                    IO.println("Sth failed");
                    throw ex;
                }
            });

        IO.println(String.format("[%s] Sector processed successfully. %d signals.", sectorName, results.size()));
        results.stream().forEachOrdered(res -> IO.println(String.format("Signal: %s", signals)));
    } catch (Exception e) {
        IO.println(String.format("[%s] PROCESSING CANCELED! Reason: %s", sectorName, e.getMessage()));
    }
}