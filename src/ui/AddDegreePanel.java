package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import model.Degree;
import service.InputValidator;
import service.IssuanceController;

/** Screen 2: data entry screen (UC-02 Add Degree Record). */
@SuppressWarnings("serial")
public class AddDegreePanel extends ScreenPanel implements ActionListener {
    private JTextField idField;
    private JTextField nameField;
    private JTextField rollField;
    private JComboBox<String> programBox;
    private JTextField cgpaField;
    private JTextField yearField;
    private JButton addButton;
    private JButton clearButton;
    private IssuanceController issuance;
    private InputValidator validator;

    public AddDegreePanel(IssuanceController issuance, InputValidator validator) {
        this.issuance = issuance;
        this.validator = validator;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        add(makeTitle("Add Degree Record"), BorderLayout.NORTH);

        idField = new JTextField();
        nameField = new JTextField();
        rollField = new JTextField();
        programBox = new JComboBox<String>(new String[] { "BS Computer Science",
                "BS Software Engineering", "BS Data Science", "BS Cyber Security" });
        cgpaField = new JTextField();
        yearField = new JTextField();

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 12));
        form.setPreferredSize(new Dimension(520, 260));
        form.add(new JLabel("Degree ID (e.g. D-2001):"));
        form.add(idField);
        form.add(new JLabel("Student Name:"));
        form.add(nameField);
        form.add(new JLabel("Roll Number (e.g. 24P-0542):"));
        form.add(rollField);
        form.add(new JLabel("Program:"));
        form.add(programBox);
        form.add(new JLabel("CGPA (0.0 - 4.0):"));
        form.add(cgpaField);
        form.add(new JLabel("Graduation Year:"));
        form.add(yearField);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER));
        center.add(form);
        add(center, BorderLayout.CENTER);

        addButton = new JButton("Add Degree Record");
        clearButton = new JButton("Clear Form");
        addButton.addActionListener(this);
        clearButton.addActionListener(this);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        buttons.add(addButton);
        buttons.add(clearButton);
        add(buttons, BorderLayout.SOUTH);
    }

    @Override
    public String getTabTitle() {
        return "Add Degree";
    }

    @Override
    public String getRequiredPermission() {
        return "add degree record";
    }

    @Override
    public void refresh() {
        clearForm();
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        rollField.setText("");
        cgpaField.setText("");
        yearField.setText("");
        programBox.setSelectedIndex(0);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == clearButton) {
            clearForm();
        } else if (e.getSource() == addButton) {
            String error = validator.validateDegreeInput(idField.getText(), nameField.getText(),
                    rollField.getText(), cgpaField.getText(), yearField.getText());
            if (!error.equals("")) {
                showError(error);
                return;
            }
            float cgpa = Float.parseFloat(cgpaField.getText().trim());
            int year = Integer.parseInt(yearField.getText().trim());
            Degree d = issuance.addDegreeRecord(idField.getText().trim(), nameField.getText().trim(),
                    rollField.getText().trim(), (String) programBox.getSelectedItem(), cgpa, year);
            if (d == null) {
                showError("Could not add record: " + issuance.getLastError());
            } else {
                showInfo("Degree record " + d.getDegreeId() + " added.\nStatus: " + d.getStatus());
                clearForm();
            }
        }
    }
}
