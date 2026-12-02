package service;

import model.Degree;

/**
 * SRP + DIP: calculating the hash is its own job (it was inside Degree in Assignment 4).
 * Controllers depend on this interface, so SHA-256 can be plugged in later.
 */
public interface HashCalculator {
    String calculateHash(Degree degree);
}
