package model;

import java.util.ArrayList;
import java.util.Date;
import java.util.Objects;

import control.Court;
import enums.Gender;
import enums.Specialization;
import enums.Status;
import exceptions.InvalidBirthDateException;

/**
 * Represents a lawyer in the court system.
 * Manages cases and maintains professional specialization.
 */
public class Lawyer extends Person {

    // Fields
    private ArrayList<Case> casesHandled = new ArrayList<>();
    private Specialization specialization;
    private int licenseNumber;
    private double salary;
    private Department department;

    /**
     * Creates a new Lawyer with specified professional details.
     * @throws InvalidBirthDateException if birthdate is null or after reference date
     */
    public Lawyer(int id, String firstName, String lastName, Date birthdate,
                  String address, String phoneNumber, String email, Gender gender,
                  Specialization specialization, int licenseNumber, double salary) throws InvalidBirthDateException {
        super(id, firstName, lastName, birthdate, address, phoneNumber, email, gender);
        this.specialization = specialization;
        this.licenseNumber = licenseNumber;
        this.salary = salary;
    }

    // Getters and Setters
    public ArrayList<Case> getCasesHandled() { return casesHandled; }
    public void setCasesHandled(ArrayList<Case> casesHandled) { this.casesHandled = casesHandled; }

    public Specialization getSpecialization() { return specialization; }
    public void setSpecialization(Specialization specialization) { this.specialization = specialization; }

    public int getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(int licenseNumber) { this.licenseNumber = licenseNumber; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }

    /**
     * Adds a case to the lawyer's case list with bidirectional linking.
     */
    public boolean addCase(Case c) {
        if (c == null) return false;
        if (casesHandled.contains(c)) return false;
        boolean added = casesHandled.add(c);
        if (added) {
            // לסינכרון דו-כיווני: העיצוב הנוח הוא להחזיק את העו״ד על התיק
            if (c.getLawyer() != this) {
                c.setLawyer(this);
            }
        }
        return added;
    }

    /**
     * Removes a case from the lawyer's case list.
     */
    public boolean removeCase(Case c) {
        if (c == null) return false;
        boolean removed = casesHandled.remove(c);
        if (removed) {
            // אם רוצים לאפס את העו״ד בתיק כאשר מוחקים מהרשימה:
            if (c.getLawyer() == this) {
                c.setLawyer(null);
            }
        }
        return removed;
    }

    /**
     * Closes a case handled by this lawyer by setting status to finished.
     * Only succeeds if the case has a verdict.
     */
    public boolean closeCase(Case c) {
        if (c == null) return false;
        if (!casesHandled.contains(c)) return false;
        try {
            c.setCaseStatus(Status.finished);
            return true;
        } catch (IllegalStateException e) {
            // Case cannot be closed without a verdict
            return false;
        }
    }

    /**
     * Returns a case matching lawyer's specialization for accused with most cases.
     * Uses global case count and earliest date as tiebreaker.
     */
    public Case getRequiredCase() {
        // סינון לפי התמחות
        ArrayList<Case> candidates = new ArrayList<>();
        for (Case cs : casesHandled) {
            if (cs != null && cs.getCaseType() == this.specialization) {
                candidates.add(cs);
            }
        }
        if (candidates.isEmpty()) return null;

        // בחירה: לנאשם הכי הרבה תיקים בכלל המערכת; תיקו -> תאריך פתיחה מוקדם
        Case best = null;
        int bestCount = -1;
        Date bestEarliest = null;
        for (Case cs : candidates) {
            if (cs.getAccused() == null) continue;
            int count = countAccusedCasesGlobal(cs.getAccused());
            Date d = cs.getOpenDate();
            if (count > bestCount) {
                best = cs; bestCount = count; bestEarliest = d;
            } else if (count == bestCount) {
                if (best == null) { best = cs; bestEarliest = d; }
                else if (d != null && (bestEarliest == null || d.before(bestEarliest))) {
                    best = cs; bestEarliest = d;
                }
            }
        }
        return best;
    }

    /**
     * Counts total cases for an accused person across the entire court system.
     */
    private int countAccusedCasesGlobal(Accused a) {
        if (a == null) return 0;
        int cnt = 0;
        for (Case cs : Court.getInstance().getAllCases().values()) {
            if (cs != null && a.equals(cs.getAccused())) cnt++;
        }
        return cnt;
    }

    /**
     * Returns string representation of lawyer with professional details.
     */
    @Override
    public String toString() {
        return "Lawyer [" + baseDetailsString()
             + "licenseNumber= " + licenseNumber
             + ", salary=" + String.valueOf(salary)
             + "]";
    }

    @Override
    public boolean equals(Object o) {
        return super.equals(o);
    }
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
