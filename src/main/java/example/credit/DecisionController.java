package example.credit;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/requests/{id}/decision")
class DecisionController {
    private final DecisionService decisions;

    DecisionController(DecisionService decisions) {
        this.decisions = decisions;
    }

    enum Outcome { APPROVED, REJECTED }

    record Decision(@NotNull Outcome outcome, @NotBlank String reviewer, String reason) {}

    @PostMapping
    Decision decide(@PathVariable UUID id, @Valid @RequestBody Decision decision) {
        decisions.record(id, decision);
        return decision;
    }

    @GetMapping
    Decision decision(@PathVariable UUID id) {
        return decisions.find(id);
    }
}
