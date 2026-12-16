package example.credit;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/requests")
class RequestController {
    private final JdbcClient db;

    RequestController(JdbcClient db) {
        this.db = db;
    }

    record Submission(
            @NotBlank @Size(max = 64) String customerRef,
            @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal amount,
            @Min(1) @Max(120) int termMonths) {}

    record CreditRequest(UUID id, String customerRef, BigDecimal amount, int termMonths, String status) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    CreditRequest submit(@Valid @RequestBody Submission input) {
        UUID id = UUID.randomUUID();
        db.sql("INSERT INTO credit_request (id, customer_ref, amount, term_months) VALUES (?, ?, ?, ?)")
                .params(id, input.customerRef(), input.amount(), input.termMonths()).update();
        return find(id);
    }

    @GetMapping("/{id}")
    CreditRequest find(@PathVariable UUID id) {
        return db.sql("SELECT * FROM credit_request WHERE id = ?")
                .param(id).query(CreditRequest.class).optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
