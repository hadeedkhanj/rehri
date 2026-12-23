package src.rehri.model;

import java.util.List;

public class Vendor {
    private final int id;
    private final String label;       // smth like "kulfi wala", no real names or phone numbers yet
    private final Category category;
    private final List<String> tags;  // examples like: "shoes", "jackets", "gol gappay"
    private boolean listed;           // true = the vendor agreed to be shown to customers

    public Vendor(int id, String label, Category category, List<String> tags, boolean listed) {
        this.id = id;
        this.label = label;
        this.category = category;
        this.tags = tags;
        this.listed = listed;
    }

    public int getId() { return id; }
    public String getLabel() { return label; }
    public Category getCategory() { return category; }
    public List<String> getTags() { return tags; }
    public boolean isListed() { return listed; }
    public void setListed(boolean listed) { this.listed = listed; }

    @Override
    public String toString() { return label + " (" + category + ")"; }
}
