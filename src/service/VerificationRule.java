package service;

import model.BlockchainTransaction;
import model.Degree;

/**
 * OCP: each possible verification outcome is one rule.
 * A new outcome = a new class that implements this interface (no existing class changes).
 */
public interface VerificationRule {
    boolean applies(Degree degree, BlockchainTransaction stored, String calculatedHash);
    String getOutcome();
    String getMessage();
}
