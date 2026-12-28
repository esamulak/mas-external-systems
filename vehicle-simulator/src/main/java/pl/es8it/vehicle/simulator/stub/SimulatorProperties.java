package pl.es8it.vehicle.simulator.stub;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@ConfigurationProperties("simulator")
public record SimulatorProperties(
        @NotNull @Valid Mqtt mqtt,
        @DefaultValue List<@Valid Stub> stubs) {

    public record Mqtt(
            @NotBlank String host,
            @NotBlank String username,
            @NotBlank String password) {
    }
}
