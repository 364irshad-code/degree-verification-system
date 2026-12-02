package service;

import model.User;

/** Checks the login. Polymorphism: users[i].login() runs the right child version. */
public class AuthService {
    private User[] users;

    public AuthService(User[] users) {
        this.users = users;
    }

    public User login(String username, String password) {
        for (int i = 0; i < users.length; i++) {
            if (users[i].login(username.trim(), password)) {
                return users[i];
            }
        }
        return null;
    }
}
