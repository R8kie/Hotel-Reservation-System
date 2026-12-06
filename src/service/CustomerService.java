/** Shahina
Business logic for customers: validate first, then call the DAO. */
package service;
import dao.CustomerDao;
import exception.CustomerNotFoundException;
import model.Customer;
import util.Validator;

import java.sql.SQLException;
import java.util.List;

public class CustomerService {
    private final CustomerDao customerDao = new CustomerDao();

    public Customer addCustomer(String name, String email, String phone) throws SQLException {
        Validator.requireNonBlank(name, "Name");
        Validator.validateEmail(email);
        Validator.validatePhone(phone);
        Customer c = new Customer(0, name.trim(), email.trim(), phone.trim());
        c.setCustomerId(customerDao.insert(c));
        return c;
    }

    public void updateCustomer(int id, String name, String email, String phone)
            throws SQLException, CustomerNotFoundException {
        Customer c = getCustomer(id);   // throws if not found
        Validator.requireNonBlank(name, "Name");
        Validator.validateEmail(email);
        Validator.validatePhone(phone);
        c.setName(name.trim());
        c.setEmail(email.trim());
        c.setPhone(phone.trim());
        customerDao.update(c);
    }

    //returns true if deleted, false if the customer still has active bookings
    public boolean deleteCustomer(int id) throws SQLException, CustomerNotFoundException {
        getCustomer(id);   // throws if not found
        return customerDao.delete(id) > 0;
    }

    public Customer getCustomer(int id) throws SQLException, CustomerNotFoundException {
        Customer c = customerDao.findById(id);
        if (c == null) {
            throw new CustomerNotFoundException("No customer found with ID " + id + ".");
        }
        return c;
    }

    public List<Customer> getAllCustomers() throws SQLException {
        return customerDao.findAll();
    }
}
