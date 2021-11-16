package org.academiadecodigo.javabank.services.jdbc;

import org.academiadecodigo.javabank.model.Customer;
import org.academiadecodigo.javabank.model.account.Account;
import org.academiadecodigo.javabank.persistence.ConnectionManager;
import org.academiadecodigo.javabank.services.AccountService;
import org.academiadecodigo.javabank.services.CustomerService;

import java.sql.*;
import java.util.*;

public class JdbcCustomerService implements CustomerService {

    private ConnectionManager connectionManager;
    private Connection connection;

    private AccountService accountService;

    public void setAccountService(AccountService accountService) {
        this.accountService = accountService;
    }

    public void setConnectionManager(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
        this.connection = connectionManager.getConnection();
    }

    @Override
    public Customer get(Integer id) {
        String query = "SELECT customer.id, name, account.id AS account_id FROM customer " +
                "LEFT JOIN account " +
                "ON customer.id = account.customer_id " +
                "WHERE customer.id = ?";

        System.out.println(query);
        Customer customer = null;
        PreparedStatement statement = null;

        try {

            statement = connection.prepareStatement(query);
            statement.setInt(1, id);

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {

                if (customer == null) {
                    customer = buildCustomer(resultSet);
                }

                int accountId = resultSet.getInt("account_id");
                Account account = accountService.get(accountId);

                if (account == null) {
                    break;
                }

                customer.addAccount(account);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        } finally {
            closeStatement(statement);
        }

        return customer;
    }


    @Override
    public List<Customer> list() {
        String query = "SELECT customer.id, name, account.id AS account_id " +
                "FROM customer " +
                "LEFT JOIN account " +
                "ON customer.id = account.customer_id";

        List<Customer> customers = new LinkedList<>();
        PreparedStatement statement = null;

        try {

            statement = connection.prepareStatement(query);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {

                int customerId = resultSet.getInt("id");
                int accountId = resultSet.getInt("account_id");

                if (!customerAlreadyExists(customers, customerId)) {
                    Customer customer = buildCustomer(resultSet);
                    customers.add(customer);
                }

                Account account = accountService.get(accountId);
                Customer customer = getCustomerById(customers, customerId);

                if (customer != null) {
                    customer.addAccount(account);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeStatement(statement);
        }

        return customers;
    }


    @Override
    public Set<Integer> listCustomerAccountIds(Integer id) {
        Customer customer = get(id);

        if (customer == null) {
            throw new IllegalArgumentException("Customer does not exist");
        }

        List<Account> accounts = customer.getAccounts();

        if (accounts.size() == 0) {
            return Collections.emptySet();
        }

        Set<Integer> customerAccountIds = new HashSet<>();

        for (Account account : accounts) {
            customerAccountIds.add(account.getId());
        }

        return customerAccountIds;
    }

    @Override
    public double getBalance(int id) {
        Customer customer = get(id);

        if (customer == null) {
            throw new IllegalArgumentException("Customer does not exist");
        }

        List<Account> accounts = customer.getAccounts();

        double balance = 0;
        for (Account account : accounts) {
            balance += account.getBalance();
        }

        return balance;
    }

    @Override
    public void add(Customer customer) {

        connectionManager.beginWrite();

        if (customer.getId() != null && get(customer.getId()) != null) {
            return;
        }

        String query = "INSERT INTO customer(name) VALUES (?);";
        PreparedStatement statement = null;

        try {
            statement = connection.prepareStatement(query);
            statement.setString(1, customer.getName());

            statement.executeUpdate(query, Statement.RETURN_GENERATED_KEYS);

            ResultSet generatedKeys = statement.getGeneratedKeys();

            if (generatedKeys.next()) {
                customer.setId(generatedKeys.getInt(1));
            }

            connection.commit();

        } catch (SQLException e) {
            e.printStackTrace();

            connectionManager.rollback();

        } finally {
            closeStatement(statement);
        }
    }

    private Customer buildCustomer(ResultSet resultSet) throws SQLException {

        Customer customer = new Customer();

        customer.setId(resultSet.getInt("id"));
        customer.setName(resultSet.getString("name"));

        return customer;
    }

    private Customer getCustomerById(List<Customer> customers, int customerId) {

        for (Customer customer : customers) {
            if (customer.getId().equals(customerId)) {
                return customer;
            }
        }

        return null;
    }

    private boolean customerAlreadyExists(List<Customer> customers, Integer customerId) {

        for (Customer customer : customers) {

            if (customer.getId().equals(customerId)) {
                return true;
            }
        }

        return false;
    }

    private void closeStatement(Statement statement) {
        try {
            if (statement != null) {
                statement.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
