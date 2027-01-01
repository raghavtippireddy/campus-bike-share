package bikeshare;

import bikeshare.controller.ItemController;
import bikeshare.model.ItemRepository;
import bikeshare.model.PersistentItemRepository;
import bikeshare.view.ItemView;
import javax.swing.SwingUtilities;

/**
 * @author Raghav Tippireddy
 * @author Daniel Barretto
 */
public class Main {
    public static void main(String[] args) {
        // Swing isn't thread-safe, so the window is built on the event dispatch thread
        SwingUtilities.invokeLater(() -> {
            // the only line that changes to switch storage, for example to InMemoryItemRepository
            ItemRepository repo = new PersistentItemRepository();
            ItemView view = new ItemView();
            new ItemController(repo, view);
            view.setVisible(true); // last, so the window never shows up empty
        });
    }
}
