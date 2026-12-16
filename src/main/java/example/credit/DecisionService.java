package example.credit;

import java.util.UUID;

import example.credit.DecisionController.Decision;
import example.credit.DecisionController.Outcome;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class DecisionService {
    private final JdbcClient db;

    DecisionService(JdbcClient db) {
        this.db = db;
    }

    void record(UUID id, Decision decision) {
        String status = db.sql("SELECT status FROM credit_request WHERE id = ?")
                .param(id).query(String.class).optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (!status.equals("PENDING")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Request already decided");
        }
        if (decision.outcome() == Outcome.REJECTED && decision.reason() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rejection reason required");
        }
        saveDecision(id, decision);
    }

    @Transactional
    public void saveDecision(UUID id, Decision decision) {
        db.sql("UPDATE credit_request SET status = ? WHERE id = ?")
                .params(decision.outcome().name(), id).update();

        db.sql("INSERT INTO decision_log (request_id, outcome, reviewer, reason) VALUES (?, ?, ?, ?)")
                .params(id, decision.outcome().name(), decision.reviewer(), decision.reason()).update();
    }

    Decision find(UUID id) {
        return db.sql("SELECT outcome, reviewer, reason FROM decision_log WHERE request_id = ?")
                .param(id).query(Decision.class).optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
