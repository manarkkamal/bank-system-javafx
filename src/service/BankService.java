package service;

import models.Transaction;
import models.Account;
import java.util.HashMap;
import java.util.Map;
import java.io.*;
import java.time.*;


public class BankService {

    private Map<String, Account> accounts;
    private static final String FILE_NAME = "bank_data.txt";


    public BankService(){
        accounts= new HashMap<>();
    }

    public Account createAccount(String accountNumber,String holderName , String pin){

        if(accounts.containsKey(accountNumber)){
            return null;
        }
        Account account = new Account(accountNumber,holderName,pin);
        accounts.put(accountNumber,account);

        return account;
    }

    public Account login(String accountNumber,String pin){
        Account account=accounts.get(accountNumber);

        if(account != null && account.checkPin(pin)){
            return account;
        }
        return null;
    }

    public void saveToFile() {

        try (PrintWriter writer =
                     new PrintWriter(new FileWriter(FILE_NAME))) {

            for (Account acc : accounts.values()) {

                writer.println(
                        "ACCOUNT|" +
                                acc.getAccountNumber() + "|" +
                                acc.getHolderName() + "|" +
                                acc.getPin() + "|" +
                                acc.getBalance()
                );

                for (Transaction tx : acc.getTransactions()) {
                    writer.println(
                            "TX|" +
                                    tx.getType() + "|" +
                                    tx.getAmount() + "|" +
                                    tx.getDate()
                    );
                }

                writer.println("END");
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadFromFile() {

        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;
            Account current = null;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split("\\|");

                if (parts[0].equals("ACCOUNT")) {

                    current = new Account(
                            parts[1],
                            parts[2],
                            parts[3]
                    );

                    double balance =
                            Double.parseDouble(parts[4]);

                    if (balance > 0) {
                        current.deposit(balance);
                    }

                    accounts.put(current.getAccountNumber(), current);

                } else if (parts[0].equals("TX") && current != null) {

                    current.addTransaction(
                            new Transaction(
                                    parts[1],
                                    Double.parseDouble(parts[2]),
                                    LocalTime.parse(parts[3])
                            )
                    );

                } else if (parts[0].equals("END")) {
                    current = null;
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }



}
