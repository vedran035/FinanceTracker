package financeapp;

import org.bson.Document;
import org.bson.types.ObjectId;

/** Jedan prihod ili rashod. */
public class Transaction {
    public static final String INCOME = "Prihod";
    public static final String EXPENSE = "Rashod";
    public static final String[] CATEGORIES = {"Plata", "Hrana", "Racuni", "Zabava", "Prijevoz", "Ostalo"};

    private final ObjectId id; // null dok transakcija nije spremljena
    private final String type;
    private final String category;
    private final double amount;
    private final String description;

    public Transaction(ObjectId id, String type, String category, double amount, String description) {
        this.id = id;
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.description = description;
    }

    public Document toDocument() {
        return new Document("type", type)
                .append("category", category)
                .append("amount", amount)
                .append("description", description);
    }

    public static Transaction fromDocument(Document d) {
        String category = d.getString("category");
        return new Transaction(d.getObjectId("_id"), d.getString("type"),
                category == null ? "Ostalo" : category,
                d.get("amount", Number.class).doubleValue(), d.getString("description"));
    }

    public ObjectId getId() { return id; }
    public String getType() { return type; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getDescription() { return description; }
}
