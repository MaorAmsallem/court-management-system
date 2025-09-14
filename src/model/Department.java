package model;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;

import enums.Specialization;

/**
 * Represents a court department with specialization and staff management.
 * Manages lawyers and judges within the department structure.
 */
public class Department implements Comparable<Department>, Serializable {

    // Fields
    private int number;                 
    private String name;
    private Judge manager;
    private String building;
    private Specialization specialization;

    private HashSet<Lawyer> lawyersList = new HashSet<>();
    private HashSet<Judge> judgesList = new HashSet<>();

    /**
     * Creates a department without a manager.
     */
    public Department(int number, String name, String building, Specialization specialization) {
        this.number = number;
        this.name = name;
        this.building = building;
        this.specialization = specialization;
    }
    
    /**
     * Creates a department with a designated manager.
     */
    public Department(int number, String name, Judge manager, String building, Specialization specialization) {
        this.number = number;
        this.name = name;
        this.manager = manager;
        this.building = building;
        this.specialization = specialization;
        this.lawyersList = new HashSet<>();
        this.judgesList = new HashSet<>();
    }

    // Getters and Setters
    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Judge getManager() { return manager; }
    public void setManager(Judge manager) { this.manager = manager; }

    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }

    public Specialization getSpecialization() { return specialization; }
    public void setSpecialization(Specialization specialization) { this.specialization = specialization; }

    public HashSet<Lawyer> getLawyersList() { return lawyersList; }
    public void setLawyersList(HashSet<Lawyer> lawyersList) { this.lawyersList = lawyersList; }

    public HashSet<Judge> getJudgesList() { return judgesList; }
    public void setJudgesList(HashSet<Judge> judgesList) { this.judgesList = judgesList; }

    /**
     * Adds a lawyer to the department with bidirectional linking.
     */
    public boolean addLawyer(Lawyer lawyer) {
        if (lawyer == null) return false;
        boolean added = lawyersList.add(lawyer);
        if (added) {
            if (lawyer.getDepartment() != this) {
                lawyer.setDepartment(this);
            }
        }
        return added;
    }

    /**
     * Removes a lawyer from the department.
     */
    public boolean removeLawyer(Lawyer lawyer) {
        if (lawyer == null) return false;
        boolean removed = lawyersList.remove(lawyer);
        return removed;
    }

    /**
     * Adds a judge to the department with bidirectional linking.
     */
    public boolean addJudge(Judge judge) {
        if (judge == null) return false;
        boolean added = judgesList.add(judge);
        if (added && judge.getDepartment() != this) {
            judge.setDepartment(this);
        }
        return added;
    }

    /**
     * Removes a judge from the department.
     */
    public boolean removeJudge(Judge judge) {
        if (judge == null) return false;
        return judgesList.remove(judge);
    }

    /**
     * Returns formatted department information.
     */
    @Override
    public String toString() {
        return "Department [number=" + number
             + ", name=" + String.valueOf(name)
             + ", manager=" + String.valueOf(manager)
             + ", building=" + String.valueOf(building)
             + ", specialization=" + String.valueOf(specialization)
             + "]";
    }

    /**
     * Equality comparison based on department number.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Department)) return false;
        Department other = (Department) o;
        return number == other.number;
    }

    @Override
    public int hashCode() { return Objects.hash(number); }

    @Override
    public int compareTo(Department other) {
        return Integer.compare(this.number, other.number);
    }
}
