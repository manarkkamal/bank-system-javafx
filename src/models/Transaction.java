package models;

import java.time.*;
public class Transaction {
    private final String type;
    private final double amount;
    private final LocalTime date;

    public Transaction(String type, double amount){
        this.type=type;
        this.amount=amount;
        this.date=LocalTime.now();
    }
    public Transaction(String type, double amount, LocalTime date) {
        this.type = type;
        this.amount = amount;
        this.date = date;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public LocalTime getDate() {
        return date;
    }


}
