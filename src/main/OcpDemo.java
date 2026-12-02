package main;

import model.BlockchainGateway;
import model.SimulatedGateway;
import model.VerificationResult;
import service.DegreeRepository;
import service.DegreeStore;
import service.HashCalculator;
import service.InvalidRule;
import service.IssuanceController;
import service.NotFoundRule;
import service.NotIssuedRule;
import service.RevokedRule;
import service.SampleData;
import service.SimpleHashCalculator;
import service.ValidRule;
import service.VerificationController;
import service.VerificationRule;

/**
 * OCP proof (console demo). The new class NotIssuedRule is added to the rules array
 * and the SAME VerificationController gives a new outcome, with no existing class edited.
 * Run this class to see the difference.
 */
public class OcpDemo {
    public static void main(String[] args) {
        DegreeStore store = new DegreeRepository();
        SampleData.load(store);
        BlockchainGateway gateway = new SimulatedGateway();
        gateway.connect();
        HashCalculator calc = new SimpleHashCalculator();
        new IssuanceController(store, gateway, calc).issueDegree("D-1005", "STF-01");

        VerificationRule[] before = { new NotFoundRule(), new RevokedRule(),
                new ValidRule(), new InvalidRule() };
        VerificationRule[] after = { new NotFoundRule(), new NotIssuedRule(), new RevokedRule(),
                new ValidRule(), new InvalidRule() };

        VerificationController oldWay = new VerificationController(store, gateway, calc, before);
        VerificationController newWay = new VerificationController(store, gateway, calc, after);

        VerificationResult r1 = oldWay.verifyDegree("D-1002");
        VerificationResult r2 = newWay.verifyDegree("D-1002");
        System.out.println("Without NotIssuedRule: " + r1.getOutcome() + " - " + r1.getMessage());
        System.out.println("With NotIssuedRule   : " + r2.getOutcome() + " - " + r2.getMessage());
        System.out.println("D-1005 still        : " + newWay.verifyDegree("D-1005").getOutcome());
    }
}
