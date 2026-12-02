package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import interfaces.Displayable;
import model.Employer;
import model.QRCode;
import model.VerificationResult;
import service.InputValidator;
import service.VerificationController;

/** Screen 5: UC-09 Verify Degree (by Degree ID or by QR / verification link). */
@SuppressWarnings("serial")
public class VerifyPanel extends ScreenPanel implements ActionListener {
    private JComboBox<String> modeBox;
    private JTextField inputField;
    private JButton verifyButton;
    private JButton clearButton;
    private JLabel outcomeLabel;
    private JLabel statsLabel;
    private JTextArea resultArea;
    private VerificationController verification;
    private InputValidator validator;

    public VerifyPanel(VerificationController verification, InputValidator validator) {
        this.verification = verification;
        this.validator = validator;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        modeBox = new JComboBox<String>(new String[] { "Degree ID", "QR / Verification Link" });
        inputField = new JTextField(32);
        verifyButton = new JButton("Verify Degree");
        clearButton = new JButton("Clear");
        verifyButton.addActionListener(this);
        clearButton.addActionListener(this);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        form.add(new JLabel("Verify by:"));
        form.add(modeBox);
        form.add(inputField);
        form.add(verifyButton);
        form.add(clearButton);

        JPanel north = new JPanel(new BorderLayout());
        north.add(makeTitle("Verify Degree"), BorderLayout.NORTH);
        north.add(form, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        outcomeLabel = new JLabel("Result will appear here", JLabel.CENTER);
        outcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        resultArea = new JTextArea(8, 40);
        resultArea.setEditable(false);
        statsLabel = new JLabel(" ");

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.add(outcomeLabel, BorderLayout.NORTH);
        center.add(new JScrollPane(resultArea), BorderLayout.CENTER);
        center.add(statsLabel, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    @Override
    public String getTabTitle() {
        return "Verify Degree";
    }

    @Override
    public String getRequiredPermission() {
        return "verify degree";
    }

    @Override
    public void refresh() {
        inputField.setText("");
        resultArea.setText("");
        outcomeLabel.setText("Result will appear here");
        outcomeLabel.setForeground(Color.DARK_GRAY);
        statsLabel.setText(" ");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == clearButton) {
            refresh();
        } else if (e.getSource() == verifyButton) {
            String text = inputField.getText();
            boolean byId = modeBox.getSelectedIndex() == 0;
            String error;
            if (byId) {
                error = validator.validateDegreeId(text);
            } else {
                error = validator.validateQrText(text);
            }
            if (!error.equals("")) {
                showError(error);
                return;
            }
            VerificationResult result;
            if (byId) {
                result = verification.verifyDegree(text.trim());
            } else {
                result = verification.verifyByQR(text.trim());
            }
            if (getCurrentUser() instanceof Employer) {
                Employer emp = (Employer) getCurrentUser();
                emp.recordVerification();
            }
            showResult(result, text);
        }
    }

    private void showResult(VerificationResult result, String text) {
        outcomeLabel.setText(result.getOutcome());
        if (result.isValid()) {
            outcomeLabel.setForeground(new Color(0, 128, 0));
        } else {
            outcomeLabel.setForeground(Color.RED);
        }
        Displayable item = result;                          // interface reference
        String extra = "";
        if (modeBox.getSelectedIndex() == 1) {
            extra = "\nDegree ID read from QR: " + QRCode.decode(text.trim());
        }
        resultArea.setText(item.getDisplayText() + extra);
        double percent = verification.getInvalidPercentage();
        percent = ((int) (percent * 10)) / 10.0;            // type casting
        statsLabel.setText("Requests so far: " + verification.getTotalRequests()
                + "   |   Not valid: " + percent + " %");
    }
}
