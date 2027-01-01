package bikeshare.model;

/**
 * @author Raghav Tippireddy
 * @author Daniel Barretto
 */
public class Item {
    private int id; // 0 means it's not saved yet
    private String tag;
    private String model;
    private String location;
    private double hourlyRate;
    private boolean available;

    public Item(String tag, String model, String location, double hourlyRate, boolean available) {
        this(0, tag, model, location, hourlyRate, available);
    }

    public Item(int id, String tag, String model, String location, double hourlyRate, boolean available) {
        // go through the setter to make sure a bad value isn't included in the constructor
        setId(id);
        setTag(tag);
        setModel(model);
        setLocation(location);
        setHourlyRate(hourlyRate);
        setAvailable(available);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("Id cannot be negative: " + id);
        }
        this.id = id;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            throw new IllegalArgumentException("Tag cannot be empty.");
        }
        this.tag = tag.trim();
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("Model cannot be empty.");
        }
        this.model = model.trim();
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location cannot be empty.");
        }
        this.location = location.trim();
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        if (hourlyRate < 0) {
            throw new IllegalArgumentException("Hourly rate cannot be negative: " + hourlyRate);
        }
        this.hourlyRate = hourlyRate;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return String.format("#%-2d %-6s %-10s %-22s $%5.2f/hr  %s",
                id, tag, model, location, hourlyRate, available ? "Available" : "Rented");
    }
}
