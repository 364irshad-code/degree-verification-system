package service;

import model.BlockchainTransaction;
import model.Degree;

public class NotFoundRule implements VerificationRule {
    @Override
    public boolean applies(Degree degree, BlockchainTransaction stored, String calculatedHash) {
        return degree == null;
    }
    @Override
    public String getOutcome() { return "Not Found"; }
    @Override
    public String getMessage() { return "No degree record was found for this ID."; }
}
