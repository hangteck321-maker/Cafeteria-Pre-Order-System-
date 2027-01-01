
/**
 * The MenuItem class is the base class for the items on the menu.
 * Food and Drink extend this class.
 */
public class MenuItem {

    private final String itemID;
    private String name;
    private final String category;
    private double price;
    private boolean available;

    public MenuItem(String itemID, String name, String category, double price, boolean available) {
        this.itemID = itemID;
        this.name = name;
        this.category = category;
        this.price = price;
        this.available = available;
    }

    public String getItemID() {
        return itemID;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    // Extra detail of the item. Food and Drink override this.
    public String getDetails() {
        return "-";
    }

    // One line of text to save this item in the menu file. Food and Drink override this.
    public String toFileLine() {
        return "Item|" + itemID + "|" + name + "|" + category + "|" + price + "|" + available + "|";
    }
}
