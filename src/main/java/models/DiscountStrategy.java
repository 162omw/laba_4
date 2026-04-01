package models;

import java.io.Serializable;

public interface DiscountStrategy extends Serializable {
    double applyDiscount(double price);
    String getStrategyName();
}