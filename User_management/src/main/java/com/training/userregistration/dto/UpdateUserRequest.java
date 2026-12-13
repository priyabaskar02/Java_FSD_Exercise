package com.training.userregistration.dto;

import com.training.userregistration.model.Status;

public class UpdateUserRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String mobileNumber;
    private Status status;

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}