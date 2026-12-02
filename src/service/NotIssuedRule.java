package service;

import model.BlockchainTransaction;
import model.Degree;

/**
 * OCP PROOF: this class was added later as a NEW extension.
 * No existing class was edited to create it.
 */
public class NotIssuedRule implements VerificationRule {
    @Override
    public boolean applies(Degree degree, BlockchainTransaction stored, String calculatedHash) {
        return degree != null && !degree.isIssued();
    }
    @Override
    public String getOutcome() { return "Not Issued"; }
    @Override
    public String getMessage() { return "The degree record exists but has not been issued yet."; }
}
