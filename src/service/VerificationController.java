package service;

import model.BlockchainGateway;
import model.BlockchainTransaction;
import model.Degree;
import model.QRCode;
import model.VerificationResult;

/**
 * Control class: verifies a degree (UC-09).
 * OCP: no if/else chain on the outcome type any more. The rules array decides,
 * and every rule is a separate class.
 */
public class VerificationController {
    private int timeoutSeconds;
    private int totalRequests;
    private int invalidCount;
    private String lastRequestAt;
    private DegreeStore store;                // DIP
    private BlockchainGateway gateway;        // DIP
    private HashCalculator hashCalculator;    // DIP
    private VerificationRule[] rules;         // OCP: injected list of rules

    public VerificationController(DegreeStore store, BlockchainGateway gateway,
                                  HashCalculator hashCalculator, VerificationRule[] rules) {
        this(store, gateway, hashCalculator, rules, 10);
    }

    public VerificationController(DegreeStore store, BlockchainGateway gateway,
                                  HashCalculator hashCalculator, VerificationRule[] rules,
                                  int timeoutSeconds) {
        this.store = store;
        this.gateway = gateway;
        this.hashCalculator = hashCalculator;
        this.rules = rules;
        this.timeoutSeconds = timeoutSeconds;
        this.totalRequests = 0;
        this.invalidCount = 0;
        this.lastRequestAt = "never";
    }

    public int getTimeoutSeconds() { return timeoutSeconds; }
    public void setTimeoutSeconds(int timeoutSeconds) { this.timeoutSeconds = timeoutSeconds; }
    public int getTotalRequests() { return totalRequests; }
    public void setTotalRequests(int totalRequests) { this.totalRequests = totalRequests; }
    public int getInvalidCount() { return invalidCount; }
    public void setInvalidCount(int invalidCount) { this.invalidCount = invalidCount; }
    public String getLastRequestAt() { return lastRequestAt; }
    public void setLastRequestAt(String lastRequestAt) { this.lastRequestAt = lastRequestAt; }

    public VerificationResult verifyDegree(String degreeId) {
        totalRequests = totalRequests + 1;
        lastRequestAt = "2026-11-30";

        Degree degree = store.findById(degreeId);
        String calculated = "";
        BlockchainTransaction stored = null;
        if (degree != null) {
            calculated = hashCalculator.calculateHash(degree);
            stored = gateway.getStoredRecord(degreeId);      // dynamic binding
        }

        // The first rule that applies decides the outcome (polymorphic call)
        VerificationRule chosen = null;
        for (int i = 0; i < rules.length && chosen == null; i++) {
            if (rules[i].applies(degree, stored, calculated)) {
                chosen = rules[i];
            }
        }
        if (chosen == null) {
            invalidCount = invalidCount + 1;
            return new VerificationResult("VR-" + totalRequests, degreeId, "Invalid",
                    "No verification rule matched.");
        }
        if (!chosen.getOutcome().equals("Valid")) {
            invalidCount = invalidCount + 1;
        }
        return new VerificationResult("VR-" + totalRequests, degreeId,
                chosen.getOutcome(), chosen.getMessage());
    }

    public VerificationResult verifyByQR(String qrData) {
        String degreeId = QRCode.decode(qrData);
        if (degreeId.equals("")) {
            totalRequests = totalRequests + 1;
            invalidCount = invalidCount + 1;
            return new VerificationResult("VR-" + totalRequests, "(unreadable QR)",
                    "Not Found", "The QR link does not contain a Degree ID.");
        }
        return verifyDegree(degreeId);
    }

    public double getInvalidPercentage() {
        if (totalRequests == 0) {
            return 0.0;
        }
        return (double) invalidCount * 100 / totalRequests;     // type casting
    }
}
