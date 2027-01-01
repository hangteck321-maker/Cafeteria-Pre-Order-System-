
/**
 * The Food class is a menu item that can be spicy or not spicy.
 */
public class Food extends MenuItem {

    private boolean spicy;

    public Food(String itemID, String name, double price, boolean available, boolean spicy) {
        super(itemID, name, "Food", price, available);
        this.spicy = spicy;
    }

    public boolean isSpicy() {
        return spicy;
    }

    public void setSpicy(boolean spicy) {
        this.spicy = spicy;
    }

    @Override
    public String getDetails() {
        if (spicy) {
            return "Spicy";
        }
        return "Not spicy";
    }

    @Override
    public String toFileLine() {
        return "Food|" + getItemID() + "|" + getName() + "|" + getCategory() + "|"
                + getPrice() + "|" + isAvailable() + "|" + spicy;
    }
}
