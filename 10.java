import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Row {
    private Map<String, Object> data;

    public Row() {
        this.data = new HashMap<>();
    }

    public void set(String column, Object value) {
        data.put(column, value);
    }

    public Object get(String column) {
        return data.get(column);
    }
}

class Table {
    private String name;
    private List<Row> rows;
    private Map<String, List<Row>> indexes;

    public Table(String name) {
        this.name = name;
        this.rows = new ArrayList<>();
        this.indexes = new HashMap<>();
    }

    public String getName() {
        return name;
    }

    public void addRow(Row row) {
        rows.add(row);
    }

    public List<Row> getRows() {
        return rows;
    }

    public void createIndex(String column) {
        indexes.put(column, new ArrayList<>(rows));
    }

    public List<Row> getIndexedRows(String column, Object value) {
        if (!indexes.containsKey(column)) {
            throw new IllegalArgumentException("No index on column: " + column);
        }
        List<Row> indexedRows = indexes.get(column);
        List<Row> result = new ArrayList<>();
        for (Row row : indexedRows) {
            if (row.get(column).equals(value)) {
                result.add(row);
            }
        }
        return result;
    }
}
class Index {
    private Map<String, Map<Object, List<Row>>> indexes;

    public Index() {
        this.indexes = new HashMap<>();
    }

    public void createIndex(String column, List<Row> rows) {
        Map<Object, List<Row>> index = new HashMap<>();
        for (Row row : rows) {
            Object value = row.get(column);
            index.computeIfAbsent(value, k -> new ArrayList<>()).add(row);
        }
        indexes.put(column, index);
    }

    public List<Row> getIndexedRows(String column, Object value) {
        if (!indexes.containsKey(column)) {
            throw new IllegalArgumentException("No index on column: " + column);
        }
        return indexes.get(column).getOrDefault(value, new ArrayList<>());
    }
}
class Transaction {
    private List<Table> tables;
    private boolean active;

    public Transaction() {
        this.tables = new ArrayList<>();
        this.active = true;
    }

    public void addTable(Table table) {
        tables.add(table);
    }

    public void commit() {
        if (!active) {
            throw new IllegalStateException("Transaction is not active");
        }
        // Commit logic here
        active = false;
    }

    public void rollback() {
        if (!active) {
            throw new IllegalStateException("Transaction is not active");
        }
        // Rollback logic here
        active = false;
    }

    public boolean isActive() {
        return active;
    }
}
import java.util.HashMap;
import java.util.Map;

class Database {
    private Map<String, Table> tables;
    private Transaction currentTransaction;

    public Database() {
        this.tables = new HashMap<>();
        this.currentTransaction = null;
    }

    public void createTable(String name) {
        tables.put(name, new Table(name));
    }

    public Table getTable(String name) {
        return tables.get(name);
    }

    public void beginTransaction() {
        if (currentTransaction != null && currentTransaction.isActive()) {
            throw new IllegalStateException("Transaction already active");
        }
        currentTransaction = new Transaction();
    }

    public void commitTransaction() {
        if (currentTransaction == null || !currentTransaction.isActive()) {
            throw new IllegalStateException("No active transaction to commit");
        }
        currentTransaction.commit();
        currentTransaction = null;
    }

    public void rollbackTransaction() {
        if (currentTransaction == null || !currentTransaction.isActive()) {
            throw new IllegalStateException("No active transaction to rollback");
        }
        currentTransaction.rollback();
        currentTransaction = null;
    }
}
public class Main {
    public static void main(String[] args) {
        Database db = new Database();

        // Create tables
        db.createTable("users");
        Table usersTable = db.getTable("users");

        // Add rows to the table
        Row row1 = new Row();
        row1.set("id", 1);
        row1.set("name", "Alice");
        usersTable.addRow(row1);

        Row row2 = new Row();
        row2.set("id", 2);
        row2.set("name", "Bob");
        usersTable.addRow(row2);

        // Create index on the 'id' column
        usersTable.createIndex("id");

        // Begin transaction
        db.beginTransaction();

        // Add another row within the transaction
        Row row3 = new Row();
        row3.set("id", 3);
        row3.set("name", "Charlie");
        usersTable.addRow(row3);

        // Commit transaction
        db.commitTransaction();

        // Query the table
        List<Row> result = usersTable.getIndexedRows("id", 1);
        for (Row row : result) {
            System.out.println("Found row: " + row.get("name"));
        }
    }
}