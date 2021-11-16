package org.academiadecodigo.javabank.services.jdbc;

import org.academiadecodigo.javabank.factories.AccountFactory;
import org.academiadecodigo.javabank.model.account.Account;
import org.academiadecodigo.javabank.model.account.AccountType;
import org.academiadecodigo.javabank.persistence.ConnectionManager;
import org.academiadecodigo.javabank.services.AccountService;

import java.sql.*;

public class JdbcAccountService implements AccountService {

    private ConnectionManager connectionManager;
    private Connection connection;

    public void setConnectionManager(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
        this.connection = connectionManager.getConnection();
    }

    /**
     * @see AccountService#add(Account, Integer)
     */
    @Override
    public Account get(Integer id) {

        String query = "SELECT * FROM account WHERE id=?;";

        Account account = null;
        PreparedStatement statement = null;

        try {

            statement = connection.prepareStatement(query);
            statement.setInt(1, id);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {

                AccountType type = AccountType.valueOf(resultSet.getString("account_type"));
                account = AccountFactory.createAccount(type);

                account.setId(resultSet.getInt("id"));
                account.credit(resultSet.getDouble("balance"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeStatement(statement);
        }

        return account;
    }

    /**
     * @see AccountService#add(Account, Integer)
     */
    @Override
    public void add(Account account, Integer customerId) {

        String query = "INSERT INTO account(balance, account_type, customer_id) VALUES (?,?,?);";

        if (account.getId() != null) {
            return;
        }

        PreparedStatement statement = null;

        try {
            connectionManager.beginWrite();

            statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

            statement.setDouble(1, account.getBalance());
            statement.setString(2, account.getAccountType().name());
            statement.setInt(3, customerId);

            statement.executeUpdate();

            ResultSet generatedKeys = statement.getGeneratedKeys();

            // System.out.println(account);
            if (generatedKeys.next()) {
                account.setId(generatedKeys.getInt(1));
            }

            connectionManager.commit();
        } catch (SQLException e) {
            e.printStackTrace();
            connectionManager.rollback();
        } finally {
            closeStatement(statement);
        }
    }

    /**
     * @see AccountService#deposit(int, double)
     */
    @Override
    public void deposit(int id, double amount) {

        Account account = get(id);

        if (account == null) {
            return;
        }

        try {

            connectionManager.beginWrite();

            account.credit(amount);

            updateBalance(id, account.getBalance());

            connectionManager.commit();
        } catch (SQLException e) {
            e.printStackTrace();
            connectionManager.rollback();
        }
    }

    /**
     * @see AccountService#withdraw(int, double)
     */
    @Override
    public void withdraw(int id, double amount) {

        Account account = get(id);

        if (account == null || !account.canWithdraw()) {
            return;
        }

        try {

            connectionManager.beginWrite();

            account.debit(amount);

            updateBalance(id, account.getBalance());

            connectionManager.commit();
        } catch (SQLException e) {
            e.printStackTrace();
            connectionManager.rollback();
        }
    }

    /**
     * @see AccountService#transfer(int, int, double)
     */
    @Override
    public void transfer(int srcId, int dstId, double amount) {
        Account scrAccount = get(srcId);
        Account dstAccount = get(dstId);

        if (scrAccount == null || dstAccount == null) {
            return;
        }

        try {
            connectionManager.beginWrite();

            if (scrAccount.canDebit(amount) && dstAccount.canCredit(amount)) {
                scrAccount.debit(amount);
                dstAccount.credit(amount);
            }

            updateBalance(srcId, scrAccount.getBalance());
            updateBalance(dstId, dstAccount.getBalance());

            connectionManager.commit();
        } catch (SQLException e) {
            e.printStackTrace();
            connectionManager.rollback();
        }
    }

    private void updateBalance(int id, double amount) throws SQLException {

        String query = "UPDATE account SET balance = ? WHERE id=?";

        PreparedStatement statement = connection.prepareStatement(query);
        statement.setDouble(1, amount);
        statement.setInt(2, id);

        statement.executeUpdate();
        closeStatement(statement);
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
