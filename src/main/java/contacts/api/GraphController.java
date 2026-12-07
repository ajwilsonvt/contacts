package contacts.api;

import contacts.domain.HiddenLink;
import contacts.domain.LinkRule;
import contacts.service.GraphService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** The relationship graph, its rules, and individually hidden links. */
@RestController
@RequestMapping("/api/graph")
public class GraphController {

    public record RuleSetting(@NotNull(message = "is required") Boolean enabled) {
    }

    public record LinkChoice(@NotNull(message = "is required") Long firstId,
                             @NotNull(message = "is required") Long secondId,
                             @NotNull(message = "is required") LinkRule rule) {
    }

    private final GraphService service;

    public GraphController(GraphService service) {
        this.service = service;
    }

    @GetMapping
    public GraphService.Graph graph() {
        return service.graph();
    }

    @PutMapping("/rules/{rule}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setRule(@PathVariable LinkRule rule, @Valid @RequestBody RuleSetting setting) {
        service.setRule(rule, setting.enabled());
    }

    @PostMapping("/hidden")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hide(@Valid @RequestBody LinkChoice choice) {
        service.hide(HiddenLink.of(choice.firstId(), choice.secondId(), choice.rule()));
    }

    @DeleteMapping("/hidden")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void show(@RequestParam long firstId, @RequestParam long secondId, @RequestParam LinkRule rule) {
        service.show(HiddenLink.of(firstId, secondId, rule));
    }
}
