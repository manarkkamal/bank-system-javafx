import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleStringProperty;
import javafx.animation.FadeTransition;
import javafx.util.Duration;
import javafx.scene.Node;
import javafx.scene.image.Image;

import models.Account;
import models.Transaction;
import service.BankService;

public class Main extends Application {

    private BankService bankService;

    @Override
    public void start(Stage stage) {

        bankService = new BankService();
        bankService.loadFromFile();

        stage.setOnCloseRequest(e -> bankService.saveToFile());
        stage.getIcons().add(
                new Image(getClass().getResourceAsStream("/assets/bank.png"))
        );

        Label title = new Label("Welcome to Bank System");
        title.getStyleClass().add("title");

        Button loginBtn = new Button("Login");
        Button createBtn = new Button("Create New Account");

        loginBtn.setOnAction(e -> showLoginScreen(stage));
        createBtn.setOnAction(e -> showCreateAccountScreen(stage));

        VBox panel = new VBox(20);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(20));
        panel.getChildren().addAll(title, loginBtn, createBtn);

        Scene scene = new Scene(panel, 350, 250);
        scene.getStylesheets().add("style.css");

        stage.setScene(scene);
        stage.setTitle("Bank System");
        stage.show();

        animate(panel);
    }

    private void showLoginScreen(Stage stage) {

        Label title = new Label("Login");
        title.getStyleClass().add("title");

        TextField accountField = new TextField();
        accountField.setPromptText("Account Number");

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("PIN");

        Button loginBtn = new Button("Login");
        loginBtn.setDefaultButton(true);

        loginBtn.setOnAction(e -> {
            Account account = bankService.login(
                    accountField.getText(),
                    pinField.getText()
            );

            if (account != null) {
                showDashboard(stage, account);
            } else {
                showAlert(Alert.AlertType.ERROR,
                        "Login Failed",
                        "Invalid account number or PIN");
            }
        });

        Button backBtn = new Button("Back");
        backBtn.setOnAction(e -> start(stage));

        VBox panel = new VBox(10);
        panel.setPadding(new Insets(20));
        panel.getChildren().addAll(
                title,
                accountField,
                pinField,
                loginBtn,
                backBtn
        );

        Scene scene = new Scene(panel, 350, 300);
        scene.getStylesheets().add("style.css");
        stage.setScene(scene);

        animate(panel);
    }

    private void showCreateAccountScreen(Stage stage) {

        Label title = new Label("Create New Account");
        title.getStyleClass().add("title");

        TextField accField = new TextField();
        accField.setPromptText("Account Number");

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("PIN");

        Button createBtn = new Button("Create Account");

        createBtn.setOnAction(e -> {

            if (accField.getText().isEmpty()
                    || nameField.getText().isEmpty()
                    || pinField.getText().isEmpty()) {

                showAlert(Alert.AlertType.ERROR,
                        "Error",
                        "All fields are required");
                return;
            }

            Account account = bankService.createAccount(
                    accField.getText(),
                    nameField.getText(),
                    pinField.getText()
            );

            if (account != null) {
                bankService.saveToFile();
                showDashboard(stage, account);
            } else {
                showAlert(Alert.AlertType.ERROR,
                        "Error",
                        "Account number already exists");
            }
        });

        Button backBtn = new Button("Back");
        backBtn.setOnAction(e -> start(stage));

        VBox panel = new VBox(10);
        panel.setPadding(new Insets(20));
        panel.getChildren().addAll(
                title,
                accField,
                nameField,
                pinField,
                createBtn,
                backBtn
        );

        Scene scene = new Scene(panel, 350, 350);
        scene.getStylesheets().add("style.css");
        stage.setScene(scene);

        animate(panel);
    }

    private void showDashboard(Stage stage, Account account) {

        Label title = new Label("Bank Dashboard");
        title.getStyleClass().add("title");

        Label nameLabel = new Label(account.getHolderName());
        nameLabel.getStyleClass().add("account-name");

        Label accLabel = new Label("Account • " + account.getAccountNumber());

        Label balanceLabel = new Label("Balance: $" + account.getBalance());
        balanceLabel.getStyleClass().add("account-balance");

        VBox accountCard = new VBox(5);
        accountCard.getStyleClass().add("account-card");
        accountCard.getChildren().addAll(
                nameLabel,
                accLabel,
                balanceLabel
        );


        TableView<Transaction> table = new TableView<>();

        ObservableList<Transaction> transactionData =
                FXCollections.observableArrayList(account.getTransactions());

        table.setItems(transactionData);

        TableColumn<Transaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getType()));

        TableColumn<Transaction, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(d ->
                new SimpleStringProperty(String.valueOf(d.getValue().getAmount())));

        TableColumn<Transaction, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getDate().toString()));

        table.getColumns().addAll(typeCol, amountCol, dateCol);

        Button depositBtn = new Button("Deposit");
        depositBtn.getStyleClass().add("deposit");

        Button withdrawBtn = new Button("Withdraw");
        withdrawBtn.getStyleClass().add("withdraw");

        Button darkModeBtn = new Button("🌙 Dark Mode");

        VBox panel = new VBox(10);
        panel.setPadding(new Insets(20));

        darkModeBtn.setOnAction(e -> {
            if (panel.getStyleClass().contains("dark")) {
                panel.getStyleClass().remove("dark");
            } else {
                panel.getStyleClass().add("dark");
            }
        });

        depositBtn.setOnAction(e ->
                handleDeposit(account, balanceLabel, transactionData));

        withdrawBtn.setOnAction(e ->
                handleWithdraw(account, balanceLabel, transactionData));

        Button logoutBtn = new Button("Logout");
        logoutBtn.setOnAction(e -> {
            bankService.saveToFile();
            start(stage);
        });

        panel.getChildren().addAll(
                title,
                nameLabel,
                accLabel,
                balanceLabel,
                darkModeBtn,
                table,
                depositBtn,
                withdrawBtn,
                logoutBtn
        );

        Scene scene = new Scene(panel, 500, 450);
        scene.getStylesheets().add("style.css");
        stage.setScene(scene);

        animate(panel);
    }

    private void handleDeposit(
            Account account,
            Label balanceLabel,
            ObservableList<Transaction> transactionData) {

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Deposit");
        dialog.setHeaderText("Enter amount");

        dialog.showAndWait().ifPresent(input -> {
            try {
                double amount = Double.parseDouble(input);

                if (account.deposit(amount)) {
                    balanceLabel.setText("Balance: $" + account.getBalance());
                    transactionData.add(
                            account.getTransactions()
                                    .get(account.getTransactions().size() - 1)
                    );
                } else {
                    showAlert(Alert.AlertType.ERROR,
                            "Invalid Amount",
                            "Enter a positive number");
                }
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR,
                        "Invalid Input",
                        "Please enter a valid number");
            }
        });
    }

    private void handleWithdraw(
            Account account,
            Label balanceLabel,
            ObservableList<Transaction> transactionData) {

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Withdraw");
        dialog.setHeaderText("Enter amount");

        dialog.showAndWait().ifPresent(input -> {
            try {
                double amount = Double.parseDouble(input);

                if (account.withdraw(amount)) {
                    balanceLabel.setText("Balance: $" + account.getBalance());
                    transactionData.add(
                            account.getTransactions()
                                    .get(account.getTransactions().size() - 1)
                    );
                } else {
                    showAlert(Alert.AlertType.ERROR,
                            "Withdraw Failed",
                            "Insufficient balance or invalid amount");
                }
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR,
                        "Invalid Input",
                        "Please enter a valid number");
            }
        });
    }

    private void animate(Node node) {
        FadeTransition ft = new FadeTransition(Duration.millis(400), node);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch();
    }
}
