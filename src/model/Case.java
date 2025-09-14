package model;

import java.io.Serializable;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

import enums.Specialization;
import enums.Status;

/**
 * Represents a legal case in the court system.
 * Manages relationships between accused, lawyers, and verdicts.
 */
public class Case implements Comparable<Case>, Serializable {

    private static final AtomicInteger COUNTER = new AtomicInteger(0);

    // Fields
    private String code;     
    private Accused accused;
    private Date openDate;
    private Status caseStatus;
    private Specialization caseType;
    private Lawyer lawyer;
    private Verdict verdict;

    /**
     * Creates a case with basic details (without verdict).
     */
    public Case(Accused accused, Date openDate, Status caseStatus, Specialization caseType, Lawyer lawyer) {
        this(accused, openDate, caseStatus, caseType, lawyer, null);
    }

    /**
     * Creates a case with all details including optional verdict.
     */
    public Case(Accused accused, Date openDate, Status caseStatus, Specialization caseType,
                Lawyer lawyer, Verdict verdict) {
        this.code = String.valueOf(COUNTER.getAndIncrement());
        
        // Validate code generation
        if (this.code == null || this.code.isEmpty()) {
            throw new IllegalStateException("Case code generation failed - code cannot be null or empty");
        }
        
        this.accused = accused;
        this.openDate = openDate;
        this.caseStatus = caseStatus;
        this.caseType = caseType;

        // Establish bidirectional relationships
        if (lawyer != null) {
            this.lawyer = lawyer;
            if (!lawyer.getCasesHandled().contains(this)) {
                lawyer.addCase(this);
            }
        }

        // Establish accused relationship
        if (accused != null) {
            if (!accused.getCases().contains(this)) {
                accused.addCase(this);
            }
        }

        // If verdict provided during creation, close the case
        if (verdict != null) {
            this.verdict = verdict;
            this.caseStatus = Status.finished;
        }
    }

    // Getters and Setters
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getCaseID() { return code; }

    public Accused getAccused() { return accused; }
    public void setAccused(Accused accused) { this.accused = accused; }

    public Date getOpenDate() { return openDate; }
    public void setOpenDate(Date openDate) { this.openDate = openDate; }

    public Status getStatus() { return caseStatus; }
    public Status getCaseStatus() { return caseStatus; }
    public void setCaseStatus(Status caseStatus) { 
        // Validation: Cannot set status to finished without a verdict
        if (caseStatus == Status.finished && this.verdict == null) {
            throw new IllegalStateException("Cannot set case status to 'finished' without a verdict. Case ID: " + this.code);
        }
        this.caseStatus = caseStatus; 
    }

    public Specialization getCaseType() { return caseType; }
    public void setCaseType(Specialization caseType) { this.caseType = caseType; }

    public Lawyer getLawyer() { return lawyer; }
    public void setLawyer(Lawyer lawyer) { this.lawyer = lawyer; }

    public Verdict getVerdict() { return verdict; }
    /**
     * Sets the verdict and automatically closes the case.
     */
    public void setVerdict(Verdict verdict) {
        this.verdict = verdict;
        if (verdict != null) {
            this.caseStatus = Status.finished;
        }
    }

    /**
     * Assigns a lawyer to this case with bidirectional linking.
     */
    public boolean addLawyer(Lawyer lawyer) {
        if (lawyer == null) return false;
        if (this.lawyer == lawyer) return false;
        this.lawyer = lawyer;
        if (!lawyer.getCasesHandled().contains(this)) {
            lawyer.addCase(this);
        }
        return true;
    }

    /**
     * Removes the lawyer assignment from this case.
     */
    public boolean removeLawyer(Lawyer lawyer) {
        if (lawyer == null) return false;
        if (this.lawyer != lawyer) return false;
        this.lawyer = null;
        if (lawyer.getCasesHandled().contains(this)) {
            lawyer.removeCase(this);
        }
        return true;
    }

    /**
     * Returns formatted string representation of the case.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Case [code=").append(code)
          .append(", accused=").append(accused)
          .append(", openedDate=").append(openDate)
          .append(", caseStatus=").append(caseStatus)
          .append(", caseType=").append(caseType)
          .append(", lawyer=").append(lawyer != null ? lawyer.getFirstName() : "null");
        sb.append("]");
        return sb.toString();
    }

    /**
     * Equality comparison based on case code.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Case)) return false;
        Case other = (Case) o;
        if (this.code == null || other.code == null) return false;
        return code.equals(other.code);
    }

    @Override
    public int hashCode() {
        if (code == null || code.isEmpty()) {
            return 0; // Return a default hash code for null/empty codes
        }
        return code.hashCode();
    }

    @Override
    public int compareTo(Case other) {
        return this.code.compareTo(other.code);
    }
    
    /**
     * Checks if this case can be marked as finished.
     * A case can only be finished if it has a verdict.
     * @return true if case can be finished, false otherwise
     */
    public boolean canBeFinished() {
        return this.verdict != null;
    }
    
    /**
     * Validates if the case status transition is allowed.
     * @param newStatus the new status to set
     * @return true if transition is valid, false otherwise
     */
    public boolean isValidStatusTransition(Status newStatus) {
        if (newStatus == Status.finished) {
            return canBeFinished();
        }
        return true; // All other status transitions are allowed
    }
}
