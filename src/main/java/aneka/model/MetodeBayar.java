package aneka.model;

public enum MetodeBayar {
    CASH("Cash"), QRIS("QRIS");

    private final String label;
    MetodeBayar(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
