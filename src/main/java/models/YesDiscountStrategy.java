package models;

public class YesDiscountStrategy implements DiscountStrategy {
    private final double discountPercent;

    public YesDiscountStrategy(double discountPercent) {
        this.discountPercent = discountPercent;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    @Override
    public double applyDiscount(double price) {
        return price - (price * (discountPercent / 100.0));
    }

    @Override
    public String getStrategyName() {
        return "Скидка " + (int) discountPercent + "%";
    }
}