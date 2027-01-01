
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

/**
 * The MenuFileHandler class saves the menu to a text file and loads it back.
 * Each line is one menu item, separated by |
 */
public class MenuFileHandler {

    public static final String FILE_NAME = "menu.txt";

    /**
     * Saves all the menu items to the file.
     *
     * @param menuList The list of menu items.
     * @throws IOException If the file cannot be written.
     */
    public static void save(ArrayList<MenuItem> menuList) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (MenuItem m : menuList) {
                out.println(m.toFileLine());
            }
        }
    }

    /**
     * Loads the menu items from the file into the list.
     *
     * @param menuList The list to fill.
     * @return false if the file does not exist yet, otherwise true.
     * @throws IOException If the file cannot be read.
     */
    public static boolean load(ArrayList<MenuItem> menuList) throws IOException {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return false;
        }

        menuList.clear();
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] p = line.split("\\|", -1);
                if (p.length < 6) {
                    continue;   // skip a wrong line
                }
                try {
                    double price = Double.parseDouble(p[4]);
                    boolean available = Boolean.parseBoolean(p[5]);
                    String extra = "";
                    if (p.length > 6) {
                        extra = p[6];
                    }

                    if (p[0].equals("Food")) {
                        menuList.add(new Food(p[1], p[2], price, available, extra.equals("true")));
                    } else if (p[0].equals("Drink")) {
                        menuList.add(new Drink(p[1], p[2], price, available, extra));
                    } else {
                        menuList.add(new MenuItem(p[1], p[2], p[3], price, available));
                    }
                } catch (NumberFormatException ex) {
                    // skip a line with a wrong price
                }
            }
        }
        return true;
    }
}
