package org.academiadecodigo.javabank;

import org.academiadecodigo.javabank.controller.Controller;
import org.academiadecodigo.javabank.persistence.ConnectionManager;
import org.academiadecodigo.javabank.services.*;
import org.academiadecodigo.javabank.services.jdbc.JdbcAccountService;
import org.academiadecodigo.javabank.services.jdbc.JdbcCustomerService;

public class App {

    public static void main(String[] args) {
        App app = new App();
        app.bootStrap();
    }

    private void bootStrap() {
        ConnectionManager connectionManager = new ConnectionManager();

        JdbcAccountService accountService = new JdbcAccountService();
        accountService.setConnectionManager(connectionManager);
        JdbcCustomerService customerService = new JdbcCustomerService();
        customerService.setConnectionManager(connectionManager);
        customerService.setAccountService(accountService);


        Bootstrap bootstrap = new Bootstrap();
        bootstrap.setAuthService(new AuthServiceImpl());
        bootstrap.setAccountService(accountService);
        bootstrap.setCustomerService(customerService);

        Controller controller = bootstrap.wireObjects();

        // start application
        controller.init();
    }
}
