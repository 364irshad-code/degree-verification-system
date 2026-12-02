package service;

import model.BlockchainTransaction;
import model.Degree;

public class ValidRule implements VerificationRule {
    @Override
    public boolean applies(Degree degree, BlockchainTransaction stored, String calculatedHash) {
        // relational + logical operators: hashes must match
        return stored != null && calculatedHash != null
                && calculatedHash.equals(stored.getDegreeHash());
    }
    @Override
    public String getOutcome() { return "Valid"; }
    @Override
    public String getMessage() { return "Degree is authentic. The hashes match."; }
}
