package com.hdfc.minibank;

import java.time.LocalDate;
import java.util.Objects;
import java.util.regex.Pattern;

public class Customer {
    private final String customerId; // e.g., CUST001
    private String name;
    private String email;
    private String phone;
    private LocalDate dob;

    private static final Pattern EMAIL_RX =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_RX =
            Pattern.compile("^[6-9]\\d{9}$"); // Indian 10-digit mobile

    public Customer(String customerId, String name, String email, String phone, LocalDate dob) {
        this.customerId = customerId;
        setName(name);
        setEmail(email);
        setPhone(phone);
        this.dob = dob;
    }

    public String getCustomerId() { return customerId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = Objects.requireNonNull(name); }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        if (!EMAIL_RX.matcher(email).matches()) throw new IllegalArgumentException("Invalid email");
        this.email = email;
    }

    public String getPhone() { return phone; }
    public void setPhone(String phone) {
        if (!PHONE_RX.matcher(phone).matches()) throw new IllegalArgumentException("Invalid phone");
        this.phone = phone;
    }

    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer)) return false;
        Customer that = (Customer) o;
        return customerId.equals(that.customerId);
    }
    @Override public int hashCode() { return Objects.hash(customerId); }

    @Override public String toString() {
        return customerId + " - " + name + " (" + email + ", " + phone + ")";
    }
}