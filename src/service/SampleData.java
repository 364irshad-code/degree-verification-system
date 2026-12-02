package service;

import model.Degree;

/** Preloads sample records so the demo is not empty. */
public class SampleData {
    public static void load(DegreeStore store) {
        store.save(new Degree("D-1001", "Muhammad Irshad", "24P-0542", "BS Computer Science", 3.45f, 2028));
        store.save(new Degree("D-1002", "Ali Khan", "24P-0101", "BS Software Engineering", 3.10f, 2028));
        store.save(new Degree("D-1003", "Sara Ahmed", "24P-0777", "BS Data Science", 3.80f, 2027));
        store.save(new Degree("D-1004", "Hamza Malik", "24P-0310", "BS Cyber Security", 2.95f, 2028));
        store.save(new Degree("D-1005", "Ayesha Noor", "24P-0455", "BS Computer Science", 3.60f, 2026));
    }
}
