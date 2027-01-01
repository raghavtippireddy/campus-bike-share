package bikeshare.controller;

import bikeshare.model.Item;
import bikeshare.model.ItemRepository;
import bikeshare.view.ItemView;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Daniel Barretto
 * @author Raghav Tippireddy
 */
public class ItemController {
    private final ItemRepository repository; // the interface type, so either storage can be handed in
    private final ItemView view;

    public ItemController(ItemRepository repository, ItemView view) {
        this.repository = repository;
        this.view = view;

        view.addCreateListener(e -> createBike());
        view.addUpdateListener(e -> updateBike());
        view.addDeleteListener(e -> deleteBike());
        view.addClearListener(e -> clearForm());
        view.addSelectionListener(this::showSelectedBike);

        try {
            loadSampleBikesIfEmpty();
            refreshTable();
            view.showMessage("Ready. " + repository.findAll().size() + " bikes loaded.");
        } catch (IllegalStateException e) {
            // say plainly what failed instead of acting like the data loaded
            reportFailure(e);
            view.showErrorDialog(e.getMessage()
                    + "\nThe window will open, but nothing can be saved until"
                    + "\nthe bike file can be read.");
        }
    }

    private void createBike() {
        Item bike = readForm(0); // id 0 so save() adds it as new
        if (bike == null) {
            return; // readForm already showed the error
        }
        try {
            Item saved = repository.save(bike);
            refreshTable();
            view.clearForm(); // only clears if the save worked, so nothing typed is lost
            view.showMessage("Saved " + saved.getTag() + " as #" + saved.getId() + ".");
        } catch (IllegalStateException e) {
            reportFailure(e);
        }
    }

    private void updateBike() {
        Item selected = view.getSelectedBike();
        if (selected == null) {
            view.showError("Nothing selected. Click a bike in the table first.");
            return;
        }
        Item changed = readForm(selected.getId()); // same id so save() replaces it instead of adding
        if (changed == null) {
            return;
        }
        try {
            repository.save(changed);
            refreshTable();
            view.clearForm();
            view.showMessage("Updated #" + changed.getId() + " " + changed.getTag() + ".");
        } catch (IllegalStateException e) {
            reportFailure(e);
        }
    }

    private void deleteBike() {
        Item selected = view.getSelectedBike();
        if (selected == null) {
            view.showError("Nothing selected. Click a bike in the table first.");
            return;
        }
        if (!view.confirm("Delete #" + selected.getId() + " " + selected.getTag() + "?")) {
            view.showMessage("Delete cancelled. Nothing was changed.");
            return;
        }
        try {
            repository.deleteById(selected.getId());
            refreshTable();
            view.clearForm();
            view.showMessage("Deleted " + selected.getTag() + ".");
        } catch (IllegalStateException e) {
            reportFailure(e);
        }
    }

    private void clearForm() {
        view.clearForm();
        view.showMessage("Form cleared. Nothing stored was changed.");
    }

    private void showSelectedBike() {
        Item selected = view.getSelectedBike();
        if (selected == null) {
            return; // clearing the form deselects the table, which also runs this
        }
        view.fillForm(selected);
        view.showMessage("Selected #" + selected.getId() + ". Edit, then Update or Delete.");
    }

    // returns null after showing the error, and leaves the form alone so nothing typed is lost
    private Item readForm(int id) {
        String rateText = view.getRateInput().trim();
        if (rateText.isEmpty()) {
            view.showError("Hourly rate is required.");
            return null;
        }
        double rate;
        try {
            rate = Double.parseDouble(rateText);
        } catch (NumberFormatException e) {
            view.showError("Hourly rate must be a number, for example 2.50.");
            return null;
        }
        try {
            // the Item setters catch a blank field or a negative rate
            return new Item(id, view.getTagInput(), view.getModelInput(),
                    view.getLocationInput(), rate, view.isAvailableInput());
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
            return null;
        }
    }

    // the user sees a plain message, the Output window gets the technical cause
    private void reportFailure(IllegalStateException e) {
        view.showError(e.getMessage() + " Nothing was changed.");
        System.err.println("Storage problem: " + e.getMessage() + " Cause: " + e.getCause());
    }

    private void refreshTable() {
        view.showBikes(repository.findAll());
    }

    private void loadSampleBikesIfEmpty() {
        if (repository.findAll().isEmpty()) {
            for (Item bike : sampleBikes()) {
                repository.save(bike);
            }
        }
    }

    private List<Item> sampleBikes() {
        List<Item> list = new ArrayList<>();
        list.add(new Item("B-101", "Cruiser", "Hicks Library", 2.00, true));
        list.add(new Item("B-102", "Road", "Memorial Union", 4.00, true));
        list.add(new Item("B-103", "Hybrid", "Armstrong Hall", 2.50, true));
        list.add(new Item("B-104", "Mountain", "CoRec", 3.75, true));
        list.add(new Item("B-105", "Cruiser", "Wiley Dining Court", 2.00, true));
        list.add(new Item("B-106", "Electric", "Lawson Hall", 6.50, true));
        list.add(new Item("B-107", "Hybrid", "Hillenbrand Hall", 2.50, true));
        list.add(new Item("B-108", "Road", "Elliott Hall", 4.00, true));
        list.add(new Item("B-109", "Folding", "Stewart Center", 3.25, true));
        list.add(new Item("B-110", "Electric", "Neil Armstrong Hall", 6.00, true));
        return list;
    }
}
