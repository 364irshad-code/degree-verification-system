package ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import model.User;
import service.AuthService;
import service.DegreeQueryService;
import service.InputValidator;
import service.IssuanceController;
import service.VerificationController;

/**
 * The one main window. It only builds the screens and switches between them.
 * All real work is done by the service classes passed in through the constructor.
 */
@SuppressWarnings("serial")
public class AppFrame extends JFrame implements ActionListener {
    private JTabbedPane tabs;
    private LoginPanel loginPanel;
    private ScreenPanel[] screens;
    private JLabel userLabel;
    private User currentUser;
    private JMenuItem logoutItem;
    private JMenuItem exitItem;
    private JMenuItem aboutItem;

    public AppFrame(AuthService auth, InputValidator validator, IssuanceController issuance,
                    VerificationController verification, DegreeQueryService query) {
        super("Blockchain Based Degree Verification System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 640);
        setLocationRelativeTo(null);

        // menu bar
        JMenuBar menuBar = new JMenuBar();
        JMenu sessionMenu = new JMenu("Session");
        logoutItem = new JMenuItem("Logout");
        exitItem = new JMenuItem("Exit");
        logoutItem.addActionListener(this);
        exitItem.addActionListener(this);
        sessionMenu.add(logoutItem);
        sessionMenu.add(exitItem);
        JMenu helpMenu = new JMenu("Help");
        aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(this);
        helpMenu.add(aboutItem);
        menuBar.add(sessionMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);

        // header
        JLabel title = new JLabel("Blockchain Based Degree Verification System");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        userLabel = new JLabel("Not logged in");
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        header.add(title, BorderLayout.WEST);
        header.add(userLabel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // screens: parent-type array holding different child screens (polymorphism)
        loginPanel = new LoginPanel(auth, validator, this);
        screens = new ScreenPanel[] {
            new AddDegreePanel(issuance, validator),
            new IssuePanel(issuance, validator),
            new AllRecordsPanel(query),
            new VerifyPanel(verification, validator),
            new MyDegreePanel(query)
        };

        tabs = new JTabbedPane();
        tabs.addTab("Login", loginPanel);
        for (int i = 0; i < screens.length; i++) {
            tabs.addTab(screens[i].getTabTitle(), screens[i]);
        }
        add(tabs, BorderLayout.CENTER);
        showLoggedOutState();
    }

    private void showLoggedOutState() {
        for (int i = 0; i < screens.length; i++) {
            tabs.setEnabledAt(i + 1, false);
        }
        tabs.setEnabledAt(0, true);
        tabs.setSelectedIndex(0);
        userLabel.setText("Not logged in");
        logoutItem.setEnabled(false);
    }

    // Called by LoginPanel after a correct username and password
    public void onLoginSuccess(User user) {
        currentUser = user;
        userLabel.setText("Logged in as: " + user.getUsername() + " (" + user.getRole() + ")");
        int firstAllowed = -1;
        for (int i = 0; i < screens.length; i++) {
            boolean allowed = user.hasPermission(screens[i].getRequiredPermission());
            tabs.setEnabledAt(i + 1, allowed);
            if (allowed) {
                screens[i].onLogin(user);
                if (firstAllowed < 0) {
                    firstAllowed = i + 1;
                }
            }
        }
        tabs.setEnabledAt(0, false);
        logoutItem.setEnabled(true);
        if (firstAllowed > 0) {
            tabs.setSelectedIndex(firstAllowed);
        }
    }

    private void logout() {
        if (currentUser != null) {
            currentUser.logout();
        }
        for (int i = 0; i < screens.length; i++) {
            screens[i].onLogout();
        }
        currentUser = null;
        loginPanel.clearFields();
        showLoggedOutState();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == logoutItem) {
            logout();
        } else if (e.getSource() == exitItem) {
            System.exit(0);
        } else if (e.getSource() == aboutItem) {
            JOptionPane.showMessageDialog(this,
                    "Blockchain Based Degree Verification System\n"
                    + "Software Design & Analysis - Assignment 5\n"
                    + "Muhammad Irshad (24P-0542)",
                    "About", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
