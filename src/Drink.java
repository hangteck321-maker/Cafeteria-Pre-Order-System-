
/**
 * The Drink class is a menu item that is served hot or cold.
 */
public class Drink extends MenuItem {

    private String temperature;   // "Hot" or "Cold"

    public Drink(String itemID, String name, double price, boolean available, String temperature) {
        super(itemID, name, "Drink", price, available);
        this.temperature = temperature;
    }

    public String getTemperature() {
        return temperature;
    }

    public void setTemperature(String temperature) {
        this.temperature = temperature;
    }

    @Override
    public String getDetails() {
        return temperature;
    }

    @Override
    public String toFileLine() {
        return "Drink|" + getItemID() + "|" + getName() + "|" + getCategory() + "|"
                + getPrice() + "|" + isAvailable() + "|" + temperature;
    }
}
