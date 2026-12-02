package ui;

import javax.swing.table.DefaultTableModel;

import model.Degree;

/** Table model that shows an array of Degree objects (cells cannot be edited). */
@SuppressWarnings("serial")
public class DegreeTableModel extends DefaultTableModel {
    private static final String[] COLUMNS = { "Degree ID", "Student Name", "Roll No.",
            "Program", "CGPA", "Year", "Status" };

    public DegreeTableModel(Degree[] list) {
        super(toRows(list), COLUMNS);
    }

    private static Object[][] toRows(Degree[] list) {
        Object[][] rows = new Object[list.length][7];
        for (int i = 0; i < list.length; i++) {
            rows[i][0] = list[i].getDegreeId();
            rows[i][1] = list[i].getStudentName();
            rows[i][2] = list[i].getRollNumber();
            rows[i][3] = list[i].getProgram();
            rows[i][4] = list[i].getCgpa();
            rows[i][5] = list[i].getGraduationYear();
            rows[i][6] = list[i].getStatus();
        }
        return rows;
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}
