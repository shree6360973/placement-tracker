package com.tracker;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Synopsis Module 4: Custom Validation Exception
class InvalidDriveException extends Exception {
    public InvalidDriveException(String message) {
        super(message);
    }
}

// Synopsis Module 2 & 3: Abstract Base Class implementing Comparable interface for sorting
public abstract class Drive implements Comparable<Drive> {
    protected String studentName;
    protected String company;
    protected String role;
    protected LocalDate testDate; 

    public Drive(String studentName, String company, String role, String dateStr) throws InvalidDriveException {
        if(studentName == null || studentName.trim().isEmpty()) {
            throw new InvalidDriveException("Student Name verification failed!");
        }
        this.studentName = studentName;
        this.company = company;
        this.role = role;
        this.testDate = LocalDate.parse(dateStr); 
    }

    public abstract String getDriveCategory();

    public long getDaysRemaining() {
        return ChronoUnit.DAYS.between(LocalDate.now(), this.testDate);
    }

    @Override
    public int compareTo(Drive other) {
        return this.testDate.compareTo(other.testDate);
    }
}

// Subclass 1: Inheritance Model
class InternshipDrive extends Drive {
    public InternshipDrive(String sName, String comp, String role, String dateStr) throws InvalidDriveException {
        super(sName, comp, role, dateStr);
    }
    @Override
    public String getDriveCategory() { return "Internship"; }
}

// Subclass 2: Inheritance Model
class PlacementDrive extends Drive {
    public PlacementDrive(String sName, String comp, String role, String dateStr) throws InvalidDriveException {
        super(sName, comp, role, dateStr);
    }
    @Override
    public String getDriveCategory() { return "Full-Time Placement"; }
}
