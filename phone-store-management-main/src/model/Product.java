package model;

public class Product {

    private int id;
    private String name;
    private String brand;
    private double importPrice;
    private double sellPrice;
    private int quantity;

    public Product() {
    }

    public Product(String name, String brand, double importPrice, double sellPrice, int quantity) {
        this.name = name;
        this.brand = brand;
        this.importPrice = importPrice;
        this.sellPrice = sellPrice;
        this.quantity = quantity;
    }

    public Product(int id, String name, String brand, double importPrice, double sellPrice, int quantity) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.importPrice = importPrice;
        this.sellPrice = sellPrice;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }


    public double getImportPrice() {
        return importPrice;
    }

    public void setImportPrice(double importPrice) {
        this.importPrice = importPrice;
    }


    public double getSellPrice() {
        return sellPrice;
    }

    public void setSellPrice(double sellPrice) {
        this.sellPrice = sellPrice;
    }


    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}