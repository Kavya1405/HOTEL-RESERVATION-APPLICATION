package Model;

import java.util.regex.Pattern;

public class Customer {
    private final String firstName;
    private final String lastName;
    private final String email;
    private final String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    public Customer(String firstName, String lastName, String email) {
        if(!Pattern.matches(emailRegex,email)){
            throw new IllegalArgumentException("Invalid email format"+email);
        }
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }
    public String getFirstName() {
        return firstName;
    }
    public String getLastName() {
        return lastName;
    }
    public String getEmail() {
        return email;
    }
    @Override
    public String toString() {
        return "Customer {" +
                "First Name = '" + firstName + '\'' +
                ", Last Name = '" + lastName + '\'' +
                ", Email ID = '" + email + '\'' +
                '}';
    }
}
