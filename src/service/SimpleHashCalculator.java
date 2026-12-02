package service;

import model.Degree;

/** Simple hash (no library is allowed, so SHA-256 is replaced by arithmetic). */
public class SimpleHashCalculator implements HashCalculator {

    @Override
    public String calculateHash(Degree degree) {
        String data = degree.getDegreeId() + "|" + degree.getStudentName() + "|"
                + degree.getRollNumber() + "|" + degree.getProgram()
                + "|" + (int) (degree.getCgpa() * 100)          // type casting
                + "|" + degree.getGraduationYear();
        long h = 7;
        for (int i = 0; i < data.length(); i++) {
            h = h * 31 + data.charAt(i);
            h = h % 1000000007L;
        }
        return "HASH-" + h;
    }
}
