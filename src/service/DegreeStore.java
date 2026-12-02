package service;

import model.Degree;

/**
 * DIP: high-level classes depend on this interface, not on a concrete repository.
 */
public interface DegreeStore {
    Degree findById(String degreeId);
    Degree[] findPending();
    Degree[] findByRollNumber(String rollNumber);
    Degree[] findAll();
    void save(Degree degree);
    int getCount();
}
