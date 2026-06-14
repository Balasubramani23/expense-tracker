package service;

import dao.UserDAO;
import model.User;

public class UserService {
    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    public boolean registerUser(String username, String password) {
        if (isBlank(username) || isBlank(password)) {
            System.out.println("Username and password cannot be empty.");
            return false;
        }

        return userDAO.registerUser(new User(username.trim(), password.trim()));
    }

    public User loginUser(String username, String password) {
        if (isBlank(username) || isBlank(password)) {
            System.out.println("Username and password cannot be empty.");
            return null;
        }

        return userDAO.loginUser(username.trim(), password.trim());
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
