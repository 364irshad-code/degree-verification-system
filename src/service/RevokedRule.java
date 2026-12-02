package service;

import model.BlockchainTransaction;
import model.Degree;

public class RevokedRule implements VerificationRule {
    @Override
    public boolean applies(Degree degree, BlockchainTransaction stored, String calculatedHash) {
        return stored != null && stored.getStatus().equals("Revoked");
    }
    @Override
    public String getOutcome() { return "Revoked"; }
    @Override
    public String getMessage() { return "This degree has been revoked by the university."; }
}
