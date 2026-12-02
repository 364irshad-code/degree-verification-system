package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import model.Degree;
import model.Student;
import service.DegreeQueryService;

/** Screen 6: UC-07 Student views own degree and verification link. */
@SuppressWarnings("serial")
public class MyDegreePanel extends ScreenPanel implements ActionListener {
    private JTextArea area;
    private JButton reloadButton;
    private DegreeQueryService query;

    public MyDegreePanel(DegreeQueryService query) {
        this.query = query;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        add(makeTitle("My Degree"), BorderLayout.NORTH);

        area = new JTextArea(15, 50);
        area.setEditable(false);
        add(new JScrollPane(area), BorderLayout.CENTER);

        reloadButton = new JButton("Reload My Degree");
        reloadButton.addActionListener(this);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.add(reloadButton);
        add(buttons, BorderLayout.SOUTH);
    }

    @Override
    public String getTabTitle() {
        return "My Degree";
    }

    @Override
    public String getRequiredPermission() {
        return "view own degree";
    }

    @Override
    public void refresh() {
        if (!(getCurrentUser() instanceof Student)) {
            area.setText("");
            return;
        }
        Student s = (Student) getCurrentUser();
        Degree[] mine = query.findByRollNumber(s.getRollNumber());
        if (mine.length == 0) {
            area.setText("No degree found for roll number " + s.getRollNumber());
            return;
        }
        String text = "Roll number: " + s.getRollNumber() + "\n\n";
        for (int i = 0; i < mine.length; i++) {
            text = text + mine[i].getDisplayText() + "\n";
            if (mine[i].getQrCode() == null) {
                text = text + "Verification URL: not available (degree is not issued yet)\n";
            }
            text = text + "\n";
        }
        area.setText(text);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        refresh();
    }
}
