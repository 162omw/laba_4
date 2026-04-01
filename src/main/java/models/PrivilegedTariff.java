package models;

public class PrivilegedTariff extends TariffBase {
    public PrivilegedTariff(String name, double price, double discountPercent) {
        super(name, price, new YesDiscountStrategy(discountPercent));
    }

    @Override
    public String getType() {
        return "Льготный";
    }
}