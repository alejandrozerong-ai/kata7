package software.ulpgc.kata7;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BooleanSupplier;

public class Main {
    private Main() {}

    public static void main(String[] args) throws InterruptedException, IOException {
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build()) {
            runLoop(client, () -> true, 100);
        }
    }

    static void runLoop(HttpClient client, BooleanSupplier running, long sleepMillis)
            throws IOException, InterruptedException {
        while (running.getAsBoolean()) {
            int terms = ThreadLocalRandom.current().nextInt(1, 48);
            runOnce(client, terms);
            Thread.sleep(sleepMillis);
        }
    }

    static void runOnce(HttpClient client, int terms) throws IOException, InterruptedException {
        var response = client.send(
                FibonacciClient.request(terms),
                HttpResponse.BodyHandlers.ofString()
        );
        FibonacciClient.showResponse(response);
    }
}