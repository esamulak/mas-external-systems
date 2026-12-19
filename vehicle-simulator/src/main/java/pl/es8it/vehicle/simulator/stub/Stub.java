package pl.es8it.vehicle.simulator.stub;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Duration;

public record Stub(
        @NotBlank String request,
        @NotBlank String response,
        @NotBlank String type,
        @NotNull String body,
        Duration delay) {

    public Stub {
        if (delay == null) {
            delay = Duration.ZERO;
        }
    }
}
