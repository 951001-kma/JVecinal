package com.koma.jvecinal.models;

public class User {
    private int id;
    private String name;
    private String dni ;
    private String address ;
    private int phone;
    private int active;
    private String createdAt;

    // Constructores, getters y setters
    public User() {}

    public User(String name, String dni, String address, int phone, int active) {
        this.name = name;
        this.dni = dni;
        this.address = address;
        this.phone  = phone;
        this.active = active;
    }

    // Getters y setters...
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public int getPhone() { return phone; }
    public void setPhone(int phone) { this.phone = phone; }
    public int getActive() { return active; }
    public void setActive(int active) { this.active = active; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}