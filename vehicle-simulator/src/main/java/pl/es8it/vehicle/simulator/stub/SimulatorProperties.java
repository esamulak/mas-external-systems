package pl.es8it.vehicle.simulator.stub;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@ConfigurationProperties("simulator")
public record SimulatorProperties(
        @NotBlank String exchange,
        @DefaultValue List<@Valid Stub> stubs) {
}
