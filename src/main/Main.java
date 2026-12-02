package main;

import javax.swing.SwingUtilities;

import model.BlockchainGateway;
import model.Employer;
import model.Registrar;
import model.SimulatedGateway;
import model.Student;
import model.User;
import service.AuthService;
import service.DegreeQueryService;
import service.DegreeRepository;
import service.DegreeStore;
import service.HashCalculator;
import service.InputValidator;
import service.InvalidRule;
import service.IssuanceController;
import service.NotFoundRule;
import service.RevokedRule;
import service.SampleData;
import service.SimpleHashCalculator;
import service.ValidRule;
import service.VerificationController;
import service.VerificationRule;
import ui.AppFrame;

/**
 * Starts the GUI. This is the only place where concrete classes are created
 * and given to the others through constructors (dependency injection).
 */
public class Main {
    public static void main(String[] args) {
        // concrete objects are created here only
        DegreeStore store = new DegreeRepository();
        SampleData.load(store);

        BlockchainGateway gateway = new SimulatedGateway();   // swap with new EthereumGateway() if needed
        gateway.connect();

        HashCalculator hashCalculator = new SimpleHashCalculator();
        IssuanceController issuance = new IssuanceController(store, gateway, hashCalculator);

        // the order matters: the first rule that applies decides the outcome
        VerificationRule[] rules = { new NotFoundRule(), new RevokedRule(),
                new ValidRule(), new InvalidRule() };
        VerificationController verification =
                new VerificationController(store, gateway, hashCalculator, rules);

        DegreeQueryService query = new DegreeQueryService(store);
        InputValidator validator = new InputValidator();

        // D-1005 is issued at start-up so that the Employer can verify it straight away
        issuance.issueDegree("D-1005", "STF-01");

        User[] users = {
            new Registrar("U-101", "registrar1", "pass123", "STF-01", "Examination Office", "Registrar"),
            new Employer("U-102", "employer1", "emp123", "Tech Solutions Pvt Ltd", "hr@techsolutions.example"),
            new Student("U-103", "irshad", "stu123", "24P-0542", "BS Computer Science", 2028, 3.45f)
        };
        final AuthService auth = new AuthService(users);

        final AppFrame frame = new AppFrame(auth, validator, issuance, verification, query);
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                frame.setVisible(true);
            }
        });
    }
}
