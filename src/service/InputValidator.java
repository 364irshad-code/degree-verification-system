package service;

/**
 * Validation rules live here, not in the GUI classes (SRP).
 * Every method returns "" when the input is fine, otherwise an error message.
 * No try/catch is needed because numbers are checked character by character.
 */
public class InputValidator {

    public String validateLogin(String username, String password) {
        if (username.trim().equals("") || password.trim().equals("")) {
            return "Username and password cannot be empty.";
        }
        return "";
    }

    public String validateDegreeId(String degreeId) {
        String id = degreeId.trim();
        if (id.equals("")) {
            return "Degree ID cannot be empty.";
        }
        if (id.length() < 3 || !id.startsWith("D-")) {
            return "Degree ID must look like D-1001.";
        }
        return "";
    }

    public String validateDegreeInput(String degreeId, String name, String roll,
                                      String cgpaText, String yearText) {
        String idError = validateDegreeId(degreeId);
        if (!idError.equals("")) {
            return idError;
        }
        if (name.trim().equals("")) {
            return "Student name cannot be empty.";
        }
        if (roll.trim().equals("")) {
            return "Roll number cannot be empty.";
        }
        if (cgpaText.trim().equals("")) {
            return "CGPA cannot be empty.";
        }
        if (!isDecimalNumber(cgpaText.trim())) {
            return "CGPA must be a number (for example 3.45).";
        }
        float cgpa = Float.parseFloat(cgpaText.trim());
        if (cgpa < 0.0f || cgpa > 4.0f) {
            return "CGPA must be between 0.0 and 4.0.";
        }
        if (yearText.trim().equals("")) {
            return "Graduation year cannot be empty.";
        }
        if (!isWholeNumber(yearText.trim())) {
            return "Graduation year must be a whole number.";
        }
        int year = Integer.parseInt(yearText.trim());
        if (year < 2000 || year > 2100) {
            return "Graduation year must be between 2000 and 2100.";
        }
        return "";
    }

    public String validateQrText(String qrText) {
        if (qrText.trim().equals("")) {
            return "Please paste the verification link.";
        }
        if (qrText.indexOf("id=") < 0) {
            return "The link must contain id=... (for example ...verify?id=D-1001).";
        }
        return "";
    }

    private boolean isWholeNumber(String text) {
        if (text.length() == 0 || text.length() > 9) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private boolean isDecimalNumber(String text) {
        int dots = 0;
        if (text.length() == 0 || text.length() > 8) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '.') {
                dots++;
            } else if (!Character.isDigit(c)) {
                return false;
            }
        }
        return dots <= 1 && !text.equals(".");
    }
}
