package model;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a legal verdict issued by a judge for a case.
 * Contains summary, issue date and links to judge and case.
 */
public class Verdict implements Comparable<Verdict>, Serializable {

    private static final AtomicInteger COUNTER = new AtomicInteger(0);

    // Fields
    private final int verdictID;       
    private String verdictSummary;
    private Date issuedDate;
    private Judge judge;
    private Case caseObj;
    private Appeal appeal; 

    /**
     * Creates a new verdict with specified details.
     */
    public Verdict(String verdictSummary, Date issuedDate, Judge judge, Case caseObj) {
        this.verdictID = COUNTER.getAndIncrement();
        this.verdictSummary = verdictSummary;
        this.issuedDate = issuedDate;
        this.judge = judge;
        this.caseObj = caseObj;
    }

    // Getters and Setters
    public int getVerdictID() { return verdictID; }

    public String getVerdictSummary() { return verdictSummary; }
    public void setVerdictSummary(String verdictSummary) { this.verdictSummary = verdictSummary; }

    public Date getIssuedDate() { return issuedDate; }
    public void setIssuedDate(Date issuedDate) { this.issuedDate = issuedDate; }

    public Judge getJudge() { return judge; }
    public void setJudge(Judge judge) { this.judge = judge; }

    public Case getCaseObj() { return caseObj; }
    public void setCaseObj(Case caseObj) { this.caseObj = caseObj; }

    public Appeal getAppeal() { return appeal; }
    public void setAppeal(Appeal appeal) { this.appeal = appeal; }

    /**
     * Returns formatted verdict information including case and judge details.
     */
    @Override
    public String toString() {
        return "Verdict [id=" + verdictID
             + ", caseID=" + (caseObj != null ? caseObj.getCaseID() : "N/A")
             + ", summary=" + verdictSummary
             + ", issuedDate=" + issuedDate
             + ", judge=" + (judge != null ? judge.getFirstName() + " " + judge.getLastName() : "N/A")
             + "]";
    }

    /**
     * Equality comparison based on verdict ID.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Verdict)) return false;
        Verdict other = (Verdict) o;
        return this.verdictID == other.verdictID;
    }

    @Override
    public int hashCode() {
        return Objects.hash(verdictID);
    }

    @Override
    public int compareTo(Verdict other) {
        return Integer.compare(this.verdictID, other.verdictID);
    }
}
