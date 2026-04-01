package models;

import java.io.Serializable;

public abstract class TariffBase implements Serializable {
    private String name;
    private double price;
    protected DiscountStrategy discountStrategy;

    public TariffBase(String name, double price, DiscountStrategy discountStrategy) {
        this.name = name;
        this.price = price;
        this.discountStrategy = discountStrategy;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public DiscountStrategy getDiscountStrategy() { return discountStrategy; }
    public void setDiscountStrategy(DiscountStrategy discountStrategy) { this.discountStrategy = discountStrategy; }

    public double getFinalPrice() {
        return discountStrategy.applyDiscount(price);
    }

    public String getDiscountName() {
        return discountStrategy.getStrategyName();
    }

    public abstract String getType();
}