package models;

public class MenuItem {
    private int id;
    private String name;
    private String description;
    private double price;
    private String category;
    private boolean available;
    private String imagePath;
    private boolean isVeg;
    private int preparationTime; // in minutes
    private double averageRating; // calculated field

    public MenuItem() {}

    public MenuItem(int id, String name, String description, double price,
                    String category, boolean available, String imagePath,
                    boolean isVeg, int preparationTime) {
        this.id = id; this.name = name; this.description = description;
        this.price = price; this.category = category; this.available = available;
        this.imagePath = imagePath; this.isVeg = isVeg;
        this.preparationTime = preparationTime;
    }

    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }
    public String getName()                     { return name; }
    public void setName(String name)            { this.name = name; }
    public String getDescription()              { return description; }
    public void setDescription(String d)        { this.description = d; }
    public double getPrice()                    { return price; }
    public void setPrice(double price)          { this.price = price; }
    public String getCategory()                 { return category; }
    public void setCategory(String c)           { this.category = c; }
    public boolean isAvailable()                { return available; }
    public void setAvailable(boolean a)         { this.available = a; }
    public String getImagePath()                { return imagePath; }
    public void setImagePath(String p)          { this.imagePath = p; }
    public boolean isVeg()                      { return isVeg; }
    public void setVeg(boolean veg)             { this.isVeg = veg; }
    public int getPreparationTime()             { return preparationTime; }
    public void setPreparationTime(int t)       { this.preparationTime = t; }
    public double getAverageRating()            { return averageRating; }
    public void setAverageRating(double r)      { this.averageRating = r; }

    public String getPriceFormatted()           { return String.format("₹%.2f", price); }
    public String getVegLabel()                 { return isVeg ? "🟢 Veg" : "🔴 Non-Veg"; }
    public String getRatingStars() {
        if (averageRating == 0) return "No ratings";
        int stars = (int) Math.round(averageRating);
        return "★".repeat(stars) + "☆".repeat(5 - stars) + String.format(" (%.1f)", averageRating);
    }

    @Override
    public String toString() { return name + " - " + getPriceFormatted(); }
}
