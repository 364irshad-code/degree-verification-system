package ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import model.User;
import service.AuthService;
import service.InputValidator;

/** Screen 1: Login (home) screen. */
@SuppressWarnings("serial")
public class LoginPanel extends JPanel implements ActionListener {
    private JTextField usernameField;
    private JTextField passwordField;
    private JButton loginButton;
    private JButton clearButton;
    private AuthService auth;
    private InputValidator validator;
    private AppFrame frame;

    public LoginPanel(AuthService auth, InputValidator validator, AppFrame frame) {
        this.auth = auth;
        this.validator = validator;
        this.frame = frame;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel title = new JLabel("Welcome - Please Log In", JLabel.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        add(title, BorderLayout.NORTH);

        usernameField = new JTextField(15);
        passwordField = new JTextField(15);
        JPanel form = new JPanel(new GridLayout(2, 2, 10, 15));
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);

        loginButton = new JButton("Login");
        clearButton = new JButton("Clear");
        loginButton.addActionListener(this);
        clearButton.addActionListener(this);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        buttons.add(loginButton);
        buttons.add(clearButton);

        JLabel hint = new JLabel("<html><center>Demo accounts:<br>"
                + "Registrar: registrar1 / pass123<br>"
                + "Employer: employer1 / emp123<br>"
                + "Student: irshad / stu123</center></html>", JLabel.CENTER);

        JPanel box = new JPanel(new BorderLayout(10, 20));
        box.add(form, BorderLayout.NORTH);
        box.add(buttons, BorderLayout.CENTER);
        box.add(hint, BorderLayout.SOUTH);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER));
        center.add(box);
        add(center, BorderLayout.CENTER);
    }

    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == clearButton) {
            clearFields();
        } else if (e.getSource() == loginButton) {
            String error = validator.validateLogin(usernameField.getText(), passwordField.getText());
            if (!error.equals("")) {
                JOptionPane.showMessageDialog(this, error, "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            User user = auth.login(usernameField.getText(), passwordField.getText());
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Wrong username or password.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
            } else {
                frame.onLoginSuccess(user);
            }
        }
    }
}
