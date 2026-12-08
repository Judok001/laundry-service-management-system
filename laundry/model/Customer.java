package model;

/** Plain data class for one laundry customer. */
public class Customer {
    private String id;
    private String name;
    private String contactNumber;
    private String address;

    public Customer(String id, String name, String contactNumber, String address) {
        this.id = id;
        this.name = name;
        this.contactNumber = contactNumber;
        this.address = address;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getContactNumber() { return contactNumber; }
    public String getAddress() { return address; }

    // No setId(): an ID never changes once created.
    public void setName(String name) { this.name = name; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public void setAddress(String address) { this.address = address; }

    @Override
    public String toString() {
        return id + " | " + name + " | " + contactNumber + " | " + address;
    }
}
