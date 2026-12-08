package service;

import exception.CustomerNotFoundException;
import exception.ValidationException;
import model.Customer;

/** Simple console tests. Run: java -cp out service.CustomerManagerTest */
public class CustomerManagerTest {
    private static int passed = 0, failed = 0;

    public static void main(String[] args) throws Exception {
        CustomerManager m = new CustomerManager();
        int start = m.getCount();

        // valid add
        Customer c = m.addCustomer("Ana Lim", "09451234567", "3 Burgos St.");
        check("valid add increases count", m.getCount() == start + 1);
        check("ID auto-generated", c.getId().startsWith("C"));

        // empty inputs
        expectInvalid("empty name", () -> m.addCustomer("  ", "09451234567", "x"));
        expectInvalid("empty contact", () -> m.addCustomer("A", "", "x"));
        expectInvalid("empty address", () -> m.addCustomer("A", "09451234567", ""));
        expectInvalid("bad contact", () -> m.addCustomer("A", "abc123", "x"));
        expectInvalid("null name", () -> m.addCustomer(null, "09451234567", "x"));

        // update
        m.updateCustomer(c.getId(), "Ana L. Lim", "09451230000", "New Address");
        check("update works", m.findById(c.getId()).getName().equals("Ana L. Lim"));
        expectInvalid("update with empty name", () -> m.updateCustomer(c.getId(), "", "09451230000", "x"));

        // search
        check("search by name", m.searchCustomers("ana").size() == 1);
        check("search by contact", m.searchCustomers("0945123").size() == 1);
        check("search no match", m.searchCustomers("zzz").isEmpty());
        check("empty search returns all", m.searchCustomers("").size() == m.getCount());

        // delete + ID not reused
        m.deleteCustomer(c.getId());
        check("delete lowers count", m.getCount() == start);
        try { m.deleteCustomer(c.getId()); check("delete missing throws", false); }
        catch (CustomerNotFoundException e) { check("delete missing throws", true); }
        Customer d = m.addCustomer("Ben Uy", "09501234567", "9 Gen. Luna");
        check("deleted ID is not reused", !d.getId().equals(c.getId()));

        System.out.println(passed + " passed, " + failed + " failed");
    }

    interface Action { void run() throws Exception; }

    private static void expectInvalid(String label, Action a) {
        try { a.run(); check(label, false); }
        catch (ValidationException e) { check(label, true); }
        catch (Exception e) { check(label, false); }
    }

    private static void check(String label, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + label);
    }
}
