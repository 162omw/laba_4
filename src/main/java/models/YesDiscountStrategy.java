package models;

public class YesDiscountStrategy implements DiscountStrategy {
    private final int discountPercent;

    public YesDiscountStrategy(int discountPercent) {
        this.discountPercent = discountPercent;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    @Override
    public double applyDiscount(double price) {
        return price - (price * (discountPercent / 100.0));
    }

    @Override
    public String getStrategyName() {
        return "Скидка " + discountPercent + "%";
    }
}