package bikeshare.model;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Raghav Tippireddy
 * @author Daniel Barretto
 */
public class InMemoryItemRepository implements ItemRepository {
    private final List<Item> bikes = new ArrayList<>();
    private int nextId = 1;

    @Override
    public List<Item> findAll() {
        return new ArrayList<>(bikes); // made a copy, so outside code can't change the list
    }

    @Override
    public Item findById(int id) {
        for (Item b : bikes) {
            if (b.getId() == id) {
                return b;
            }
        }
        return null;
    }

    @Override
    public Item save(Item bike) {
        if (bike == null) {
            throw new IllegalArgumentException("Cannot save a missing bike.");
        }
        if (bike.getId() == 0) {
            bike.setId(nextId++); // bike keeps this id. saving it again updates instead of adding
            bikes.add(bike);
            return bike;
        }
        for (int i = 0; i < bikes.size(); i++) {
            if (bikes.get(i).getId() == bike.getId()) {
                bikes.set(i, bike); // replace it, so an edit doesn't create a duplicate
                return bike;
            }
        }
        throw new IllegalArgumentException("No bike with id " + bike.getId() + " to update.");
    }

    @Override
    public void deleteById(int id) {
        bikes.removeIf(bike -> bike.getId() == id);
    }
}
