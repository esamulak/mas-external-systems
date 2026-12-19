package pl.es8it.vehicle.simulator.stub;

import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageListenerContainer;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerEndpoint;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import static java.nio.charset.StandardCharsets.UTF_8;

@Component
public class StubRegistry {

    private final AmqpAdmin amqpAdmin;
    private final RabbitTemplate rabbitTemplate;
    private final SimpleRabbitListenerContainerFactory containerFactory;
    private final SimulatorProperties properties;
    private final Map<String, MessageListenerContainer> listeners = new HashMap<>();

    public StubRegistry(AmqpAdmin amqpAdmin, RabbitTemplate rabbitTemplate,
                        SimpleRabbitListenerContainerFactory containerFactory, SimulatorProperties properties) {
        this.amqpAdmin = amqpAdmin;
        this.rabbitTemplate = rabbitTemplate;
        this.containerFactory = containerFactory;
        this.properties = properties;
    }

    @EventListener(ApplicationReadyEvent.class)
    public synchronized void reset() {
        listeners.keySet().stream().toList().forEach(this::remove);
        properties.stubs().forEach(this::put);
    }

    public synchronized void put(Stub stub) {
        remove(stub.request());
        var queue = amqpAdmin.declareQueue();
        amqpAdmin.declareBinding(BindingBuilder.bind(queue).to(new TopicExchange(properties.exchange())).with(stub.request()));
        var endpoint = new SimpleRabbitListenerEndpoint();
        endpoint.setQueueNames(queue.getName());
        endpoint.setMessageListener(request -> reply(stub));
        var listener = containerFactory.createListenerContainer(endpoint);
        listener.start();
        listeners.put(stub.request(), listener);
    }

    public synchronized void remove(String request) {
        var listener = listeners.remove(request);
        if (listener != null) {
            listener.stop();
        }
    }

    private void reply(Stub stub) {
        sleep(stub.delay());
        var response = MessageBuilder.withBody(stub.body().getBytes(UTF_8)).setType(stub.type()).build();
        rabbitTemplate.send(properties.exchange(), stub.response(), response);
    }

    private static void sleep(Duration delay) {
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
