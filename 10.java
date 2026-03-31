import java.util.*;

// Database class
class Database {
    private Map<String, Table> tables;
    private Map<String, Index> indexes;
    private TransactionManager transactionManager;

    public Database() {
        this.tables = new HashMap<>();
        this.indexes = new HashMap<>();
        this.transactionManager = new TransactionManager();
    }

    public void createTable(String tableName, List<String> columns) {
        Table table = new Table(tableName, columns);
        tables.put(tableName, table);
    }

    public void dropTable(String tableName) {
        tables.remove(tableName);
    }

    public void insert(String tableName, List<String> values) {
        Table table = tables.get(tableName);
        if (table != null) {
            table.insert(values);
        }
    }

    public void update(String tableName, List<String> values, String condition) {
        Table table = tables.get(tableName);
        if (table != null) {
            table.update(values, condition);
        }
    }

    public void delete(String tableName, String condition) {
        Table table = tables.get(tableName);
        if (table != null) {
            table.delete(condition);
        }
    }

    public List<List<String>> select(String tableName, List<String> columns, String condition) {
        Table table = tables.get(tableName);
        if (table != null) {
            return table.select(columns, condition);
        }
        return null;
    }

    public void createIndex(String tableName, String columnName) {
        Table table = tables.get(tableName);
        if (table != null) {
            Index index = new Index(tableName, columnName);
            indexes.put(tableName + "." + columnName, index);
            table.createIndex(index);
        }
    }

    public void dropIndex(String tableName, String columnName) {
        indexes.remove(tableName + "." + columnName);
    }

    public void beginTransaction() {
        transactionManager.beginTransaction();
    }

    public void commitTransaction() {
        transactionManager.commitTransaction();
    }

    public void rollbackTransaction() {
        transactionManager.rollbackTransaction();
    }
}

// Table class
class Table {
    private String name;
    private List<String> columns;
    private List<List<String>> rows;
    private Map<String, Index> indexes;

    public Table(String name, List<String> columns) {
        this.name = name;
        this.columns = columns;
        this.rows = new ArrayList<>();
        this.indexes = new HashMap<>();
    }

    public void insert(List<String> values) {
        rows.add(values);
    }

    public void update(List<String> values, String condition) {
        for (List<String> row : rows) {
            if (evaluateCondition(row, condition)) {
                for (int i = 0; i < values.size(); i++) {
                    row.set(i, values.get(i));
                }
            }
        }
    }

    public void delete(String condition) {
        rows.removeIf(row -> evaluateCondition(row, condition));
    }

    public List<List<String>> select(List<String> columns, String condition) {
        List<List<String>> result = new ArrayList<>();
        for (List<String> row : rows) {
            if (evaluateCondition(row, condition)) {
                List<String> newRow = new ArrayList<>();
                for (String column : columns) {
                    int columnIndex = this.columns.indexOf(column);
                    newRow.add(row.get(columnIndex));
                }
                result.add(newRow);
            }
        }
        return result;
    }

    public void createIndex(Index index) {
        indexes.put(index.getColumnName(), index);
    }

    private boolean evaluateCondition(List<String> row, String condition) {
        // Evaluate condition using indexes if possible
        // For simplicity, assume condition is in the format "column = value"
        String[] parts = condition.split(" = ");
        String columnName = parts[0];
        String value = parts[1];
        Index index = indexes.get(columnName);
        if (index != null) {
            return index.evaluateCondition(value);
        }
        // Fallback to full table scan
        int columnIndex = columns.indexOf(columnName);
        return row.get(columnIndex).equals(value);
    }
}

// Index class
class Index {
    private String tableName;
    private String columnName;
    private Map<String, List<Integer>> values;

    public Index(String tableName, String columnName) {
        this.tableName = tableName;
        this.columnName = columnName;
        this.values = new HashMap<>();
    }

    public String getColumnName() {
        return columnName;
    }

    public void addValue(String value, int rowId) {
        values.computeIfAbsent(value, k -> new ArrayList<>()).add(rowId);
    }

    public boolean evaluateCondition(String value) {
        return values.containsKey(value);
    }
}

// Transaction manager class
class TransactionManager {
    private List<Transaction> transactions;

    public TransactionManager() {
        this.transactions = new ArrayList<>();
    }

    public void beginTransaction() {
        transactions.add(new Transaction());
    }

    public void commitTransaction() {
        transactions.remove(transactions.size() - 1);
    }

    public void rollbackTransaction() {
        transactions.remove(transactions.size() - 1);
    }
}

// Transaction class
class Transaction {
    // Store transaction state and implement commit/rollback logic
}

public class Main {
    public static void main(String[] args) {
        Database database = new Database();

        // Create table
        database.createTable("users", Arrays.asList("id", "name", "email"));

        // Insert data
        database.insert("users", Arrays.asList("1", "John Doe", "john@example.com"));
        database.insert("users", Arrays.asList("2", "Jane Doe", "jane@example.com"));

        // Create index
        database.createIndex("users", "email");

        // Select data using index
        List<List<String>> result = database.select("users", Arrays.asList("name", "email"), "email = 'john@example.com'");
        System.out.println(result);

        // Update data
        database.update("users", Arrays.asList("John Doe Updated", "john@example.com"), "id = '1'");

        // Delete data
        database.delete("users", "id = '2'");

        // Commit transaction
        database.commitTransaction();
    }
}