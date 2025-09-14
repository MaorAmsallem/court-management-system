package model;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

import enums.Gender;
import exceptions.InvalidBirthDateException;
import utils.UtilsMethods;

/**
 * Base class representing a person in the court system.
 * Handles common attributes and validates birthdate constraints.
 */
public class Person implements Comparable<Person>, Serializable {

    private static final Date REFERENCE_DATE = UtilsMethods.parseDate("26/11/2024");

    // Fields
    protected int id; //PK                
    protected String firstName;
    protected String lastName;
    protected Date birthdate;
    protected String address;
    protected String phoneNumber;
    protected String email;
    protected Gender gender;

    /**
     * Creates a new Person with the specified details.
     * Validates birthdate to ensure it's before the reference date.
     * @throws InvalidBirthDateException if birthdate is null or after reference date
     */
    public Person(int id,
                  String firstName,
                  String lastName,
                  Date birthdate,
                  String address,
                  String phoneNumber,
                  String email,
                  Gender gender) throws InvalidBirthDateException {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        setBirthdate(birthdate); // apply validation rule
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.gender = gender;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public Date getBirthdate() { return birthdate; }
    /**
     * Sets the birthdate with validation.
     * @param birthdate the birth date to set
     * @throws InvalidBirthDateException if birthdate is null or after reference date
     */
    public void setBirthdate(Date birthdate) throws InvalidBirthDateException {
        if (birthdate == null) {
            throw new InvalidBirthDateException();
        }
        if (!birthdate.before(REFERENCE_DATE)) {
            throw new InvalidBirthDateException();
        }
        this.birthdate = birthdate;
    }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }

    /**
     * Returns formatted base details string for use in subclasses.
     */
    protected String baseDetailsString() {
        // Keep labels/casing consistent so subclasses can embed 1:1.
        return "id =" + id
             + ", FirstName=" + String.valueOf(firstName)
             + ", LastName=" + String.valueOf(lastName)
             + ", BirthDate=" + String.valueOf(birthdate)
             + ", Address=" + String.valueOf(address)
             + ", PhoneNumber=" + String.valueOf(phoneNumber)
             + ", Email=" + String.valueOf(email)
             + ", Gender=" + String.valueOf(gender);
    }

    @Override
    public String toString() {
        return "Person [" + baseDetailsString() + "]";
    }

    /**
     * Equals method based on ID for entity identity.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Person)) return false;
        Person other = (Person) o;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public int compareTo(Person other) {
        return Integer.compare(this.id, other.id);
    }
}
