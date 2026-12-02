package service;

import model.BlockchainGateway;
import model.BlockchainTransaction;
import model.Degree;

/** Control class: add, list, issue and revoke degrees (UC-02, UC-03, UC-06). */
public class IssuanceController {
    private int maxRetries;
    private int retryDelaySeconds;
    private String verificationBaseUrl;
    private int issuedCount;
    private String currentDate;
    private String lastError;
    private DegreeStore store;                 // DIP: interface, injected by constructor
    private BlockchainGateway gateway;         // DIP: abstract class, injected
    private HashCalculator hashCalculator;     // DIP: interface, injected

    public IssuanceController(DegreeStore store, BlockchainGateway gateway,
                              HashCalculator hashCalculator) {
        this(store, gateway, hashCalculator, 3, "https://degree-verify.example/verify");
    }

    public IssuanceController(DegreeStore store, BlockchainGateway gateway,
                              HashCalculator hashCalculator, int maxRetries,
                              String verificationBaseUrl) {
        this.store = store;
        this.gateway = gateway;
        this.hashCalculator = hashCalculator;
        this.maxRetries = maxRetries;
        this.retryDelaySeconds = 2;
        this.verificationBaseUrl = verificationBaseUrl;
        this.issuedCount = 0;
        this.currentDate = "2026-11-30";
        this.lastError = "";
    }

    public int getMaxRetries() { return maxRetries; }
    public void setMaxRetries(int maxRetries) { this.maxRetries = maxRetries; }
    public int getRetryDelaySeconds() { return retryDelaySeconds; }
    public void setRetryDelaySeconds(int retryDelaySeconds) { this.retryDelaySeconds = retryDelaySeconds; }
    public String getVerificationBaseUrl() { return verificationBaseUrl; }
    public void setVerificationBaseUrl(String verificationBaseUrl) { this.verificationBaseUrl = verificationBaseUrl; }
    public int getIssuedCount() { return issuedCount; }
    public void setIssuedCount(int issuedCount) { this.issuedCount = issuedCount; }
    public String getCurrentDate() { return currentDate; }
    public void setCurrentDate(String currentDate) { this.currentDate = currentDate; }
    public String getLastError() { return lastError; }
    public void setLastError(String lastError) { this.lastError = lastError; }

    public Degree addDegreeRecord(String degreeId, String studentName, String rollNumber,
                                  String program, float cgpa, int graduationYear) {
        lastError = "";
        if (store.findById(degreeId) != null) {
            lastError = "Degree ID already exists";
            return null;
        }
        Degree degree = new Degree(degreeId, studentName, rollNumber, program, cgpa, graduationYear);
        store.save(degree);
        return degree;
    }

    public Degree[] listPendingDegrees() {
        return store.findPending();
    }

    public Degree issueDegree(String degreeId, String registrarId) {
        lastError = "";

        // Step 1: check
        Degree degree = store.findById(degreeId);
        if (degree == null) {
            lastError = "Degree not found";
            return null;
        } else if (degree.isIssued()) {
            lastError = "Degree already issued";
            return null;
        }

        // Step 2: hash and Processing
        String hash = hashCalculator.calculateHash(degree);
        degree.setDegreeHash(hash);
        degree.markProcessing();
        store.save(degree);

        // Step 3: store on blockchain with retries
        int attempts = 0;
        BlockchainTransaction tx = null;
        while (attempts < maxRetries && (tx == null || !tx.isConfirmed())) {
            tx = gateway.storeHash(degreeId, hash, currentDate);   // runtime polymorphism
            if (tx == null || !tx.isConfirmed()) {
                attempts = attempts + 1;
            }
        }

        if (tx == null || !tx.isConfirmed()) {
            degree.revertToPending();
            store.save(degree);
            lastError = "Blockchain transaction failed after " + attempts + " attempts";
            return null;
        }

        // Step 4: complete
        degree.markIssued(tx, currentDate, registrarId);
        degree.generateQRCode(verificationBaseUrl);
        store.save(degree);
        issuedCount = issuedCount + 1;
        return degree;
    }

    public boolean revokeDegree(String degreeId, String registrarId) {
        lastError = "";
        Degree degree = store.findById(degreeId);
        if (degree == null) {
            lastError = "Degree not found";
            return false;
        } else if (!degree.getStatus().equals(Degree.ISSUED)) {
            lastError = "Only an issued degree can be revoked";
            return false;
        }
        BlockchainTransaction tx = gateway.revokeOnChain(degreeId, currentDate);
        if (tx == null) {
            lastError = "Blockchain revoke failed";
            return false;
        }
        degree.markRevoked(tx);
        degree.setIssuedBy(registrarId);
        store.save(degree);
        return true;
    }
}
