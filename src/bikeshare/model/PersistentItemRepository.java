package bikeshare.model;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * @author Daniel Barretto
 * @author Raghav Tippireddy
 */
public class PersistentItemRepository implements ItemRepository {
    private static final String FILE_NAME = "bikes.csv"; // looked for in the folder the program runs from
    private static final String HEADER = "id,tag,model,location,hourlyRate,available";

    private final File file = new File(FILE_NAME);

    @Override
    public List<Item> findAll() {
        return readFile(); // a new list every time, so nothing outside can change what's stored
    }

    @Override
    public Item findById(int id) {
        for (Item bike : readFile()) {
            if (bike.getId() == id) {
                return bike;
            }
        }
        return null;
    }

    @Override
    public Item save(Item bike) {
        if (bike == null) {
            throw new IllegalArgumentException("Cannot save a missing bike.");
        }
        if (hasComma(bike)) {
            // a comma would split one field into two when the file is read back
            throw new IllegalStateException("Could not save " + bike.getTag()
                    + ": commas aren't allowed in the text fields.");
        }
        List<Item> bikes = readFile();
        if (bike.getId() == 0) {
            bike.setId(nextId(bikes));
            bikes.add(bike);
            writeFile(bikes);
            return bike;
        }
        for (int i = 0; i < bikes.size(); i++) {
            if (bikes.get(i).getId() == bike.getId()) {
                bikes.set(i, bike);
                writeFile(bikes);
                return bike;
            }
        }
        throw new IllegalArgumentException("No bike with id " + bike.getId() + " to update.");
    }

    @Override
    public void deleteById(int id) {
        List<Item> bikes = readFile();
        if (bikes.removeIf(bike -> bike.getId() == id)) {
            writeFile(bikes);
        }
    }

    // first run: no file yet, so make an empty one and carry on with an empty list
    private List<Item> readFile() {
        List<Item> bikes = new ArrayList<>();
        if (!file.exists()) {
            writeFile(bikes);
            return bikes;
        }
        try (Scanner in = new Scanner(file)) {
            int lineNumber = 0;
            while (in.hasNextLine()) {
                String line = in.nextLine();
                lineNumber++;
                if (line.trim().isEmpty() || line.equals(HEADER)) {
                    continue;
                }
                bikes.add(toBike(line, lineNumber));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read the bikes from " + FILE_NAME + ".", e);
        }
        return bikes;
    }

    private void writeFile(List<Item> bikes) {
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            out.println(HEADER);
            for (Item b : bikes) {
                out.println(b.getId() + "," + b.getTag() + "," + b.getModel() + ","
                        + b.getLocation() + "," + b.getHourlyRate() + "," + b.isAvailable());
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not save the bikes to " + FILE_NAME + ".", e);
        }
    }

    // one line of the file becomes one Item; a broken line stops the read instead of losing data
    private Item toBike(String line, int lineNumber) {
        String[] parts = line.split(",");
        if (parts.length != 6) {
            throw new IllegalStateException(FILE_NAME + " is damaged: line " + lineNumber
                    + " doesn't have 6 values.");
        }
        try {
            int id = Integer.parseInt(parts[0].trim());
            double rate = Double.parseDouble(parts[4].trim());
            String availableText = parts[5].trim();
            if (!availableText.equals("true") && !availableText.equals("false")) {
                throw new IllegalArgumentException("available must be true or false");
            }
            return new Item(id, parts[1], parts[2], parts[3], rate, availableText.equals("true"));
        } catch (IllegalArgumentException e) { // also catches NumberFormatException
            throw new IllegalStateException(FILE_NAME + " is damaged: line " + lineNumber
                    + " has a value that doesn't make sense.", e);
        }
    }

    private int nextId(List<Item> bikes) {
        int highest = 0;
        for (Item b : bikes) {
            if (b.getId() > highest) {
                highest = b.getId();
            }
        }
        return highest + 1;
    }

    private boolean hasComma(Item b) {
        return b.getTag().contains(",") || b.getModel().contains(",") || b.getLocation().contains(",");
    }
}
