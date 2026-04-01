package models;

public class RegularTariff extends TariffBase {
    public RegularTariff(String name, double price) {
        super(name, price, new NoDiscountStrategy());
    }

    @Override
    public String getType() {
        return "Обычный";
    }
}