package model;

public class Order {

    private int id;
    private String date;
    private double total;
    private String customerName;
    private String phone;

    public Order() {
    }

    public Order(String date, double total) {
        this.date = date;
        this.total = total;
    }

    public Order(int id, String date, double total, String customerName, String phone) {
        this.id = id;
        this.date = date;
        this.total = total;
        this.customerName = customerName;
        this.phone = phone;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }


    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }


    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }


    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}