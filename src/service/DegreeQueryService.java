package service;

import model.Degree;

/** Read-only operations for the view/search screens (kept out of the GUI classes). */
public class DegreeQueryService {
    private DegreeStore store;

    public DegreeQueryService(DegreeStore store) {
        this.store = store;
    }

    public Degree[] getAll() {
        return store.findAll();
    }

    public Degree[] getPending() {
        return store.findPending();
    }

    public Degree findById(String degreeId) {
        return store.findById(degreeId);
    }

    public Degree[] findByRollNumber(String rollNumber) {
        return store.findByRollNumber(rollNumber);
    }

    // Search by Degree ID, roll number or student name (not case sensitive)
    public Degree[] search(String text) {
        String key = text.trim().toLowerCase();
        Degree[] all = store.findAll();
        int n = 0;
        for (int i = 0; i < all.length; i++) {
            if (matches(all[i], key)) {
                n++;
            }
        }
        Degree[] result = new Degree[n];
        int k = 0;
        for (int i = 0; i < all.length; i++) {
            if (matches(all[i], key)) {
                result[k] = all[i];
                k++;
            }
        }
        return result;
    }

    private boolean matches(Degree d, String key) {
        return d.getDegreeId().toLowerCase().contains(key)
                || d.getRollNumber().toLowerCase().contains(key)
                || d.getStudentName().toLowerCase().contains(key);
    }

    // An array is passed to this method
    public int countByStatus(Degree[] list, String status) {
        int total = 0;
        for (int i = 0; i < list.length; i++) {
            if (list[i].getStatus().equals(status)) {
                total++;
            }
        }
        return total;
    }

    public String getSummaryText() {
        Degree[] all = store.findAll();
        return "Total: " + all.length
                + "   Pending: " + countByStatus(all, Degree.PENDING)
                + "   Issued: " + countByStatus(all, Degree.ISSUED)
                + "   Revoked: " + countByStatus(all, Degree.REVOKED);
    }
}
