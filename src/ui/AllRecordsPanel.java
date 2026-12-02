package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import interfaces.Displayable;
import model.Degree;
import service.DegreeQueryService;

/** Screen 4: view / search screen. */
@SuppressWarnings("serial")
public class AllRecordsPanel extends ScreenPanel implements ActionListener {
    private JTextField searchField;
    private JButton searchButton;
    private JButton showAllButton;
    private JButton showPendingButton;
    private JTable table;
    private JLabel summaryLabel;
    private JButton detailsButton;
    private JTextArea detailsArea;
    private DegreeQueryService query;

    public AllRecordsPanel(DegreeQueryService query) {
        this.query = query;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        searchField = new JTextField(18);
        searchButton = new JButton("Search");
        showAllButton = new JButton("Show All");
        showPendingButton = new JButton("Show Pending");
        searchButton.addActionListener(this);
        showAllButton.addActionListener(this);
        showPendingButton.addActionListener(this);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        top.add(new JLabel("Search (ID, roll no. or name):"));
        top.add(searchField);
        top.add(searchButton);
        top.add(showAllButton);
        top.add(showPendingButton);

        JPanel north = new JPanel(new BorderLayout());
        north.add(makeTitle("Degree Records"), BorderLayout.NORTH);
        north.add(top, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        table = new JTable(new DegreeTableModel(new Degree[0]));
        add(new JScrollPane(table), BorderLayout.CENTER);

        summaryLabel = new JLabel(" ");
        detailsButton = new JButton("View Details of Selected Row");
        detailsButton.addActionListener(this);
        JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        info.add(detailsButton);
        info.add(summaryLabel);

        detailsArea = new JTextArea(8, 40);
        detailsArea.setEditable(false);

        JPanel south = new JPanel(new BorderLayout(5, 5));
        south.add(info, BorderLayout.NORTH);
        south.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    @Override
    public String getTabTitle() {
        return "All Records";
    }

    @Override
    public String getRequiredPermission() {
        return "view all degree records";
    }

    @Override
    public void refresh() {
        showTable(query.getAll());
        detailsArea.setText("");
        searchField.setText("");
    }

    private void showTable(Degree[] list) {
        table.setModel(new DegreeTableModel(list));
        summaryLabel.setText("Showing " + list.length + " record(s).   " + query.getSummaryText());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == showAllButton) {
            showTable(query.getAll());
        } else if (e.getSource() == showPendingButton) {
            showTable(query.getPending());
        } else if (e.getSource() == searchButton) {
            if (searchField.getText().trim().equals("")) {
                showError("Please type something to search.");
                return;
            }
            Degree[] found = query.search(searchField.getText());
            showTable(found);
            if (found.length == 0) {
                detailsArea.setText("No record matches \"" + searchField.getText().trim() + "\".");
            }
        } else if (e.getSource() == detailsButton) {
            int row = table.getSelectedRow();
            if (row < 0) {
                showError("Please select a row in the table first.");
                return;
            }
            Degree d = query.findById((String) table.getValueAt(row, 0));
            if (d != null) {
                Displayable item = d;                       // interface reference
                detailsArea.setText(item.getDisplayText());
            }
        }
    }
}
