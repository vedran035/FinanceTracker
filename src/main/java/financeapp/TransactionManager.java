package financeapp;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import org.bson.Document;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Rad s kolekcijom transakcija i računanje zbirova. */
public class TransactionManager {
    private final MongoCollection<Document> collection =
            MongoDBConnection.getDatabase().getCollection("transactions");

    public void addTransaction(Transaction t) {
        collection.insertOne(t.toDocument());
    }

    public void updateTransaction(Transaction t) {
        collection.replaceOne(Filters.eq("_id", t.getId()), t.toDocument());
    }

    public void deleteTransaction(Transaction t) {
        collection.deleteOne(Filters.eq("_id", t.getId()));
    }

    public List<Transaction> getAllTransactions() {
        List<Transaction> list = new ArrayList<>();
        for (Document d : collection.filter()) {
            list.add(Transaction.fromDocument(d));
        }
        return list;
    }

    public static double total(List<Transaction> list, String type) {
        return list.stream().filter(t -> t.getType().equals(type))
                .mapToDouble(Transaction::getAmount).sum();
    }

    public static Map<String, Double> expensesByCategory(List<Transaction> list) {
        Map<String, Double> result = new LinkedHashMap<>();
        for (Transaction t : list) {
            if (t.getType().equals(Transaction.EXPENSE)) {
                result.merge(t.getCategory(), t.getAmount(), Double::sum);
            }
        }
        return result;
    }
}
