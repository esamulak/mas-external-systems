package pl.es8it.vehicle.simulator.stub;

import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient;
import com.hivemq.client.mqtt.mqtt5.Mqtt5Client;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.concurrent.TimeUnit.MILLISECONDS;

@Component
public class StubRegistry {

    private final List<Stub> defaultStubs;
    private final Map<String, Stub> stubs = new ConcurrentHashMap<>();
    private final Mqtt5AsyncClient client;

    public StubRegistry(SimulatorProperties properties) {
        this.defaultStubs = properties.stubs();
        var mqtt = properties.mqtt();
        this.client = Mqtt5Client.builder()
                .serverHost(mqtt.host())
                .simpleAuth().username(mqtt.username()).password(mqtt.password().getBytes(UTF_8)).applySimpleAuth()
                .automaticReconnectWithDefaultConfig()
                .addConnectedListener(context -> stubs.values().forEach(this::subscribe))
                .buildAsync();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void connect() {
        client.connectWith().cleanStart(true).send().join();
        reset();
    }

    public synchronized void reset() {
        stubs.keySet().forEach(this::remove);
        defaultStubs.forEach(this::put);
    }

    public synchronized void put(Stub stub) {
        remove(stub.request());
        stubs.put(stub.request(), stub);
        subscribe(stub).join();
    }

    public synchronized void remove(String request) {
        if (stubs.remove(request) != null) {
            client.unsubscribeWith().topicFilter(request).send().join();
        }
    }

    private CompletableFuture<?> subscribe(Stub stub) {
        return client.subscribeWith().topicFilter(stub.request()).callback(request -> reply(stub)).send();
    }

    private void reply(Stub stub) {
        CompletableFuture.runAsync(
                () -> client.publishWith().topic(stub.response()).payload(stub.body().getBytes(UTF_8)).send(),
                CompletableFuture.delayedExecutor(stub.delay().toMillis(), MILLISECONDS));
    }
}
