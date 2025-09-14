package com.koma.jvecinal.models;

public class Payment {
    private int id;
    private String dni ;
    private double amount ;
    private String period;
    private String createdAt;

    // Constructores, getters y setters
    public Payment() {}

    public Payment(String dni, double amount, String period) {
        this.dni = dni;
        this.amount = amount;
        this.period  = period;
    }

    // Getters y setters...
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

}
