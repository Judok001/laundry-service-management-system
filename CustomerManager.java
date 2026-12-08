package service;

import exception.CustomerNotFoundException;
import exception.DuplicateCustomerException;
import exception.ValidationException;
import model.Customer;

import java.util.ArrayList;
import java.util.List;

/**
 * Customer rules and in-memory storage (ArrayList).
 * The GUI calls these methods; no Swing code belongs here.
 */
public class CustomerManager {
    private final ArrayList<Customer> customers = new ArrayList<>();
    private int nextNumber = 1; // only goes up, so IDs are never reused after a delete

    public CustomerManager() {
        loadSampleData();
    }

    // ---------- ADD ----------
    /** Creates a customer with an auto-generated unique ID (C001, C002, ...). */
    public Customer addCustomer(String name, String contactNumber, String address)
            throws ValidationException {
        name = clean(name);
        contactNumber = clean(contactNumber);
        address = clean(address);
        validate(name, contactNumber, address);

        Customer customer = new Customer(generateId(), name, contactNumber, address);
        customers.add(customer);
        return customer;
    }

    // ---------- UPDATE ----------
    public void updateCustomer(String id, String name, String contactNumber, String address)
            throws ValidationException, CustomerNotFoundException {
        Customer customer = findById(id); // throws if missing
        name = clean(name);
        contactNumber = clean(contactNumber);
        address = clean(address);
        validate(name, contactNumber, address);

        customer.setName(name);
        customer.setContactNumber(contactNumber);
        customer.setAddress(address);
    }

    // ---------- DELETE ----------
    public void deleteCustomer(String id) throws CustomerNotFoundException {
        customers.remove(findById(id));
    }

    // ---------- SEARCH ----------
    /** Matches name or contact number, case-insensitive. Empty keyword returns everyone. */
    public ArrayList<Customer> searchCustomers(String keyword) {
        String key = clean(keyword).toLowerCase();
        if (key.isEmpty()) {
            return getAllCustomers();
        }
        String digitsKey = key.replaceAll("[\\s\\-]", "");
        ArrayList<Customer> results = new ArrayList<>();
        for (Customer c : customers) {
            boolean nameMatch = c.getName().toLowerCase().contains(key);
            boolean contactMatch = c.getContactNumber().replaceAll("[\\s\\-]", "").contains(digitsKey);
            if (nameMatch || contactMatch) {
                results.add(c);
            }
        }
        return results;
    }

    // ---------- READ ----------
    /** Returns a copy so the GUI cannot change the internal list by accident. */
    public ArrayList<Customer> getAllCustomers() {
        return new ArrayList<>(customers);
    }

    public Customer findById(String id) throws CustomerNotFoundException {
        for (Customer c : customers) {
            if (c.getId().equalsIgnoreCase(clean(id))) {
                return c;
            }
        }
        throw new CustomerNotFoundException(id);
    }

    public int getCount() {
        return customers.size();
    }

    // ---------- HELPERS ----------
    private String clean(String text) {
        return text == null ? "" : text.trim();
    }

    private void validate(String name, String contactNumber, String address)
            throws ValidationException {
        if (name.isEmpty()) {
            throw new ValidationException("Customer name is required.");
        }
        if (contactNumber.isEmpty()) {
            throw new ValidationException("Contact number is required.");
        }
        if (!contactNumber.matches("\\+?[0-9\\s\\-]{7,15}")) {
            throw new ValidationException(
                "Contact number must contain only digits (7-15), e.g. 09171234567.");
        }
        if (address.isEmpty()) {
            throw new ValidationException("Address is required.");
        }
    }

    private String generateId() {
        String id;
        do {
            id = String.format("C%03d", nextNumber++);
        } while (idExists(id));
        return id;
    }

    private boolean idExists(String id) {
        for (Customer c : customers) {
            if (c.getId().equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }

    /** Fake sample data only. */
    private void loadSampleData() {
        try {
            addCustomer("Juan Dela Cruz", "09171234567", "12 Rizal St., Iloilo City");
            addCustomer("Maria Santos", "09281234567", "45 Mabini St., Jaro");
            addCustomer("Pedro Reyes", "09391234567", "8 Luna St., Mandurriao");
        } catch (ValidationException e) {
            // Sample data is valid, so this should never happen.
            throw new IllegalStateException(e);
        }
    }
}
