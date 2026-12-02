
package model;

public abstract class Person {

    // Common details shared by all people in the rescue system
    private String name;
    private String phone;
    private String email;

    // Protected constructor: accessible to subclasses
    protected Person(String name, String phone, String email) {
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    // Returns the person's name
    public String getName() {
        return name;
    }

    // Returns the person's phone number
    public String getPhone() {
        return phone;
    }

    // Returns the person's email address
    public String getEmail() {
        return email;
    }

    // Each subclass must provide its own role
    public abstract String getRole();
}
