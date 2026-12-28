public class MenuItem {

    private String itemID;
    private String name;
    private String category;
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

    public void setItemID(String itemID) {
        this.itemID = itemID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
