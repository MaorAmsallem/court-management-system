package model;

import java.util.ArrayList;
import java.util.Date;
import java.util.Objects;

import enums.Gender;
import enums.Specialization;
import enums.Status;
import exceptions.InvalidBirthDateException;

/**
 * Represents a judge in the court system.
 * Manages cases and maintains judicial experience records.
 */
public class Judge extends Person {

    // Fields
    private ArrayList<Case> casesHandled = new ArrayList<>();
    private ArrayList<Case> casesPresided = new ArrayList<>(); 
    private Specialization specialization;
    private int licenseNumber;
    private double salary;
    private Department department;
    private int experienceYear;

    /**
     * Creates a new Judge with specified details and experience.
     * @throws InvalidBirthDateException if birthdate is null or after reference date
     */
    public Judge(int id, String firstName, String lastName, Date birthdate,
                 String address, String phoneNumber, String email, Gender gender,
                 Specialization specialization, int licenseNumber, double salary, int experienceYear) throws InvalidBirthDateException {
        super(id, firstName, lastName, birthdate, address, phoneNumber, email, gender);
        this.specialization = specialization;
        this.licenseNumber = licenseNumber;
        this.salary = salary;
        this.experienceYear = experienceYear;
    }

    // Getters and Setters
    public ArrayList<Case> getCasesHandled() { return casesHandled; }
    public void setCasesHandled(ArrayList<Case> casesHandled) { this.casesHandled = casesHandled; }

    public ArrayList<Case> getCasesPresided() { return casesPresided; }
    public void setCasesPresided(ArrayList<Case> casesPresided) { this.casesPresided = casesPresided; }

    public Specialization getSpecialization() { return specialization; }
    public void setSpecialization(Specialization specialization) { this.specialization = specialization; }

    public int getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(int licenseNumber) { this.licenseNumber = licenseNumber; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }

    public int getExperienceYear() { return experienceYear; }
    public void setExperienceYear(int experienceYear) { this.experienceYear = experienceYear; }

    /**
     * Adds a case to the judge's active case list.
     */
    public boolean addCase(Case c) {
        if (c == null) return false;
        if (casesHandled.contains(c)) return false;
        boolean added = casesHandled.add(c);
        return added;
    }

    /**
     * Removes a case from the judge's active case list.
     */
    public boolean removeCase(Case c) {
        if (c == null) return false;
        return casesHandled.remove(c);
    }

    /**
     * Returns all cases assigned to this judge (both active and presided).
     * @return List containing all cases assigned to this judge
     */
    public ArrayList<Case> getAllAssignedCases() {
        ArrayList<Case> allCases = new ArrayList<>();
        if (casesHandled != null) {
            allCases.addAll(casesHandled);
        }
        if (casesPresided != null) {
            allCases.addAll(casesPresided);
        }
        return allCases;
    }

    /**
     * Closes a case by moving it from active to presided list and updating status.
     */
    public boolean closeCase(Case c) {
        if (c == null) return false;
        if (!casesHandled.contains(c)) return false;
        casesHandled.remove(c);
        if (!casesPresided.contains(c)) {
            casesPresided.add(c);
        }
        try {
            c.setCaseStatus(Status.finished);
            return true;
        } catch (IllegalStateException e) {
            // Case cannot be closed without a verdict
            return false;
        }
    }

    /**
     * Returns string representation of judge with all details.
     */
    @Override
    public String toString() {
        return "Judge [" + baseDetailsString()
             + "licenseNumber= " + licenseNumber
             + ", salary=" + String.valueOf(salary)
             + "ExperienceYear=" + experienceYear
             + "]";
    }

    @Override
    public boolean equals(Object o) { return super.equals(o); }

    @Override
    public int hashCode() { return Objects.hash(id); }
}
