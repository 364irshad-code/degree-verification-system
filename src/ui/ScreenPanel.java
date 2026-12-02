package ui;

import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import model.User;

/**
 * Abstract parent of every screen that is shown after login.
 * Each child decides its own tab title, the permission it needs and how it refreshes
 * (overriding + runtime polymorphism: AppFrame keeps a ScreenPanel[] array).
 */
@SuppressWarnings("serial")
public abstract class ScreenPanel extends JPanel {
    private User currentUser;

    public User getCurrentUser() {
        return currentUser;
    }

    public void onLogin(User user) {
        currentUser = user;
        refresh();
    }

    public void onLogout() {
        currentUser = null;
    }

    public abstract String getTabTitle();

    public abstract String getRequiredPermission();

    public abstract void refresh();

    protected JLabel makeTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 18));
        return label;
    }

    protected void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.WARNING_MESSAGE);
    }

    protected void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
}
