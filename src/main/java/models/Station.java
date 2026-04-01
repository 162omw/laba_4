package models;

import java.util.ArrayList;
import java.util.List;

public class Station {
    private final List<TariffBase> tariffs = new ArrayList<>();

    public void addRegularTariff(Direction direction, double price) throws TariffException {
        if (direction == null) throw new TariffException("Направление не указано.");
        if (price <= 0) throw new TariffException("Цена билета должна быть > 0.");

        TariffBase t = new RegularTariff(direction.label(), price);
        tariffs.add(t);
    }

    public void addPrivilegedTariff(Direction direction,
                                    double price,
                                    double discountPercent) throws TariffException {
        if (direction == null) throw new TariffException("Направление не указано.");
        if (price <= 0) throw new TariffException("Цена билета должна быть > 0.");

        // Обновленная проверка (от 1 до 99)
        if (discountPercent < 1 || discountPercent > 99) {
            throw new TariffException("Процент скидки должен быть в диапазоне 1..99.");
        }

        TariffBase t = new PrivilegedTariff(direction.label(), price, discountPercent);
        tariffs.add(t);
    }

    public List<TariffBase> getTariffs() {
        return new ArrayList<>(tariffs);
    }

    public TariffBase findCheapestTariff() throws TariffException {
        if (tariffs.isEmpty()) {
            throw new TariffException("На вокзале нет ни одного тарифа.");
        }
        TariffBase cheapest = tariffs.get(0);
        for (TariffBase t : tariffs) {
            if (t.getFinalPrice() < cheapest.getFinalPrice()) {
                cheapest = t;
            }
        }
        return cheapest;
    }
}