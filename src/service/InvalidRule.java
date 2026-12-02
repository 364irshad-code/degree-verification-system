package service;

import model.BlockchainTransaction;
import model.Degree;

/** Fallback rule: always applies, so it must be the last rule in the list. */
public class InvalidRule implements VerificationRule {
    @Override
    public boolean applies(Degree degree, BlockchainTransaction stored, String calculatedHash) {
        return true;
    }
    @Override
    public String getOutcome() { return "Invalid"; }
    @Override
    public String getMessage() { return "Degree is INVALID. No matching hash on the blockchain."; }
}
