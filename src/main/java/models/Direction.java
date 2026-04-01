package models;

public enum Direction {
    MOSCOW_SPB("Москва — Санкт-Петербург"),
    MOSCOW_KAZAN("Москва — Казань"),
    MOSCOW_NOVOSIBIRSK("Москва — Новосибирск"),
    MOSCOW_SOCHI("Москва — Сочи");

    private final String label;

    Direction(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
