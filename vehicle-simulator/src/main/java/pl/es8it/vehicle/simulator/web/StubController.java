package pl.es8it.vehicle.simulator.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pl.es8it.vehicle.simulator.stub.Stub;
import pl.es8it.vehicle.simulator.stub.StubRegistry;

@RestController
@RequestMapping("/stubs")
@ResponseStatus(HttpStatus.NO_CONTENT)
public class StubController {

    private final StubRegistry stubRegistry;

    public StubController(StubRegistry stubRegistry) {
        this.stubRegistry = stubRegistry;
    }

    @PutMapping
    public void put(@Valid @RequestBody Stub stub) {
        stubRegistry.put(stub);
    }

    @DeleteMapping("/{request}")
    public void remove(@PathVariable String request) {
        stubRegistry.remove(request);
    }

    @PostMapping("/reset")
    public void reset() {
        stubRegistry.reset();
    }
}
