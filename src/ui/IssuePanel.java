package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import model.Degree;
import model.Registrar;
import service.InputValidator;
import service.IssuanceController;

/** Screen 3: UC-03 Issue Degree and UC-06 Revoke Degree. */
@SuppressWarnings("serial")
public class IssuePanel extends ScreenPanel implements ActionListener {
    private JTable table;
    private JButton refreshButton;
    private JButton issueButton;
    private JTextField revokeField;
    private JButton revokeButton;
    private JTextArea resultArea;
    private IssuanceController issuance;
    private InputValidator validator;

    public IssuePanel(IssuanceController issuance, InputValidator validator) {
        this.issuance = issuance;
        this.validator = validator;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        add(makeTitle("Issue / Revoke Degree  (pending degrees are listed)"), BorderLayout.NORTH);

        table = new JTable(new DegreeTableModel(new Degree[0]));
        add(new JScrollPane(table), BorderLayout.CENTER);

        refreshButton = new JButton("Refresh List");
        issueButton = new JButton("Issue Selected Degree");
        revokeField = new JTextField(8);
        revokeButton = new JButton("Revoke Degree");
        refreshButton.addActionListener(this);
        issueButton.addActionListener(this);
        revokeButton.addActionListener(this);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttons.add(refreshButton);
        buttons.add(issueButton);
        buttons.add(new JLabel("   Degree ID to revoke:"));
        buttons.add(revokeField);
        buttons.add(revokeButton);

        resultArea = new JTextArea(7, 40);
        resultArea.setEditable(false);

        JPanel south = new JPanel(new BorderLayout(5, 5));
        south.add(buttons, BorderLayout.NORTH);
        south.add(new JScrollPane(resultArea), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    @Override
    public String getTabTitle() {
        return "Issue / Revoke";
    }

    @Override
    public String getRequiredPermission() {
        return "issue degree";
    }

    @Override
    public void refresh() {
        table.setModel(new DegreeTableModel(issuance.listPendingDegrees()));
    }

    private String getStaffId() {
        if (getCurrentUser() instanceof Registrar) {
            Registrar r = (Registrar) getCurrentUser();      // type casting
            return r.getStaffId();
        }
        return "unknown";
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == refreshButton) {
            refresh();
        } else if (e.getSource() == issueButton) {
            int row = table.getSelectedRow();
            if (row < 0) {
                showError("Please select a degree from the table first.");
                return;
            }
            String degreeId = (String) table.getValueAt(row, 0);
            Degree d = issuance.issueDegree(degreeId, getStaffId());
            if (d == null) {
                resultArea.setText("Issue failed: " + issuance.getLastError());
                showError("Issue failed: " + issuance.getLastError());
            } else {
                resultArea.setText("Degree issued successfully!\n"
                        + "Degree ID      : " + d.getDegreeId() + "\n"
                        + "Status         : " + d.getStatus() + "\n"
                        + "Transaction ID : " + d.getTransaction().getTransactionId() + "\n"
                        + "Hash           : " + d.getDegreeHash() + "\n"
                        + "QR / Link      : " + d.getQrCode().getLink());
            }
            refresh();
        } else if (e.getSource() == revokeButton) {
            String error = validator.validateDegreeId(revokeField.getText());
            if (!error.equals("")) {
                showError(error);
                return;
            }
            String degreeId = revokeField.getText().trim();
            if (issuance.revokeDegree(degreeId, getStaffId())) {
                resultArea.setText("Degree " + degreeId + " has been revoked.");
                revokeField.setText("");
            } else {
                resultArea.setText("Revoke failed: " + issuance.getLastError());
                showError("Revoke failed: " + issuance.getLastError());
            }
        }
    }
}
