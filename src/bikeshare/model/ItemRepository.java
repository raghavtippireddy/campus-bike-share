package bikeshare.model;

import java.util.List;

/**
 * @author Daniel Barretto
 * @author Raghav Tippireddy
 */
public interface ItemRepository {
    List<Item> findAll();

    // returns null if no bike has that id
    Item findById(int id);

    // if the id is 0, add as new. If the id is anything else, update the corresponding bike
    Item save(Item bike);

    void deleteById(int id);
}
