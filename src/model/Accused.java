package model;

import java.util.Date;
import java.util.HashSet;
import java.util.Objects;

import enums.Gender;
import enums.Status;
import exceptions.InvalidBirthDateException;

/**
 * Represents an accused person in legal proceedings.
 * Maintains job information and tracks associated cases.
 */
public class Accused extends Person {

    // Fields
    private String job;
    private HashSet<Case> cases = new HashSet<>();

    /**
     * Creates a new Accused person with job information.
     * @throws InvalidBirthDateException if birthdate is null or after reference date
     */
    public Accused(int id, String firstName, String lastName, Date birthdate,
                   String address, String phoneNumber, String email, Gender gender,
                   String job) throws InvalidBirthDateException {
        super(id, firstName, lastName, birthdate, address, phoneNumber, email, gender);
        this.job = job;
    }

    // Getters and Setters
    public String getJob() { return job; }
    public void setJob(String job) { this.job = job; }

    public HashSet<Case> getCases() { return cases; }
    public void setCases(HashSet<Case> cases) { this.cases = cases; }

    /**
     * Adds a case to the accused's case list with bidirectional linking.
     */
    public boolean addCase(Case c) {
        if (c == null) return false;
        boolean added = cases.add(c);
        if (added) {
            if (c.getAccused() != this) {
                c.setAccused(this);
            }
        }
        return added;
    }

    /**
     * Removes a case from the accused's case list.
     */
    public boolean removeCase(Case c) {
        if (c == null) return false;
        boolean removed = cases.remove(c);
        if (removed) {
            if (c.getAccused() == this) {
                c.setAccused(null);
            }
        }
        return removed;
    }

    /**
     * Closes a case involving this accused by setting status to finished.
     * Only succeeds if the case has a verdict.
     */
    public boolean closeCase(Case c) {
        if (c == null) return false;
        if (!cases.contains(c)) return false;
        try {
            c.setCaseStatus(Status.finished);
            return true;
        } catch (IllegalStateException e) {
            // Case cannot be closed without a verdict
            return false;
        }
    }

    /**
     * Returns the oldest case (earliest open date) from the accused's cases.
     */
    public Case getRequiredCase() {
        Case best = null;
        for (Case cs : cases) {
            if (cs == null || cs.getOpenDate() == null) continue;
            if (best == null || cs.getOpenDate().before(best.getOpenDate())) {
                best = cs;
            }
        }
        return best;
    }

    /**
     * Returns string representation with job information.
     */
    @Override
    public String toString() {
        return "Accused [" + baseDetailsString()
             + " ,job=" + String.valueOf(job)
             + "]";
    }

    @Override
    public boolean equals(Object o) { return super.equals(o); }

    @Override
    public int hashCode() { return Objects.hash(id); }
}
