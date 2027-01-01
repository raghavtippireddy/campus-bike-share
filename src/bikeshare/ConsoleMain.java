package bikeshare;

import bikeshare.model.Item;
import bikeshare.model.ItemRepository;
import bikeshare.model.InMemoryItemRepository;
import java.util.List;

/**
 * @author Daniel Barretto
 * @author Raghav Tippireddy
 */
public class ConsoleMain {
    public static void main(String[] args) {
        // only this line changes to switch to a different storage
        ItemRepository repo = new InMemoryItemRepository();

        heading("1. CREATE - add ten bikes (seed data)");
        repo.save(new Item("B-101", "Cruiser", "Hicks Library", 2.00, true));
        repo.save(new Item("B-102", "Road", "Memorial Union", 4.00, true));
        repo.save(new Item("B-103", "Hybrid", "Armstrong Hall", 2.50, true));
        repo.save(new Item("B-104", "Mountain", "CoRec", 3.75, true));
        repo.save(new Item("B-105", "Cruiser", "Wiley Dining Court", 2.00, true));
        repo.save(new Item("B-106", "Electric", "Lawson Hall", 6.50, true));
        repo.save(new Item("B-107", "Hybrid", "Hillenbrand Hall", 2.50, true));
        repo.save(new Item("B-108", "Road", "Elliott Hall", 4.00, true));
        repo.save(new Item("B-109", "Folding", "Stewart Center", 3.25, true));
        Item electric =
                repo.save(new Item("B-110", "Electric", "Neil Armstrong Hall", 6.00, true));
        System.out.println("Last bike saved was given id " + electric.getId()
                + " automatically - the user never types an id.");

        heading("2. READ - list every bike");
        printAll(repo);

        heading("3. READ ONE - findById(3)");
        System.out.println(repo.findById(3));

        heading("4. UPDATE - change location, rate and availability of bike #" + electric.getId());
        Item changed = new Item(electric.getId(), "B-110", "Electric",
                "Krannert Building", 5.50, false);
        repo.save(changed);
        System.out.println("After update: " + repo.findById(electric.getId()));
        System.out.println("Bikes stored: " + repo.findAll().size() + " (update did not add a row)");

        heading("5. DELETE - remove bike #5");
        System.out.println("Deleting: " + repo.findById(5));
        repo.deleteById(5);
        System.out.println("findById(5) afterwards -> " + repo.findById(5));
        printAll(repo);

        heading("6. BAD INPUT - each is rejected and nothing stored changes");
        int before = repo.findAll().size();
        tryCreate(repo, "B-201", "Road", "Hicks Library", "");
        tryCreate(repo, "B-202", "Hybrid", "CoRec", "two dollars");
        tryCreate(repo, "B-203", "Cruiser", "Lawson Hall", "-3.00");
        tryCreate(repo, "", "Mountain", "Elliott Hall", "3.00");
        System.out.println("findById(99) -> " + repo.findById(99));
        repo.deleteById(99);
        System.out.println("deleteById(99) -> no error, nothing removed");
        try {
            repo.save(new Item(99, "B-999", "Road", "Nowhere Hall", 3.00, true));
        } catch (IllegalArgumentException e) {
            System.out.println("update id 99 -> rejected: " + e.getMessage());
        }
        System.out.println("Bikes stored before: " + before + ", after: " + repo.findAll().size());

        heading("7. DEFENSIVE COPY - changing the returned list does not change the repository");
        List<Item> copy = repo.findAll();
        copy.clear();
        System.out.println("Cleared the returned list (size " + copy.size() + "); repository still holds "
                + repo.findAll().size() + " bikes.");
    }

    // rate is text, so check it's a valid number
    private static void tryCreate(ItemRepository repo, String tag, String model,
            String location, String rateText) {
        String label = String.format("%-8s rate=\"%s\"", tag.isEmpty() ? "(no tag)" : tag, rateText);
        if (rateText.trim().isEmpty()) {
            System.out.println(label + " -> rejected: Hourly rate is required.");
            return;
        }
        double rate;
        try {
            rate = Double.parseDouble(rateText.trim());
        } catch (NumberFormatException e) {
            System.out.println(label + " -> rejected: Hourly rate must be a number, for example 2.50.");
            return;
        }
        try {
            Item saved = repo.save(new Item(tag, model, location, rate, true));
            System.out.println(label + " -> saved as #" + saved.getId());
        } catch (IllegalArgumentException e) {
            System.out.println(label + " -> rejected: " + e.getMessage());
        }
    }

    private static void printAll(ItemRepository repo) {
        for (Item b : repo.findAll()) {
            System.out.println(b);
        }
        System.out.println("(" + repo.findAll().size() + " bikes)");
    }

    private static void heading(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }
}
