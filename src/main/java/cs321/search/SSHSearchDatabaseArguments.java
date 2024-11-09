package cs321.search;

/**
 * Helper class for storing parsed command-line arguments.
 */
public class SSHSearchDatabaseArguments {
    private final String dbName;
    private final String tableName;
    private final String key;

    public SSHSearchDatabaseArguments(String dbName, String tableName, String key) {
        this.dbName = dbName;
        this.tableName = tableName;
        this.key = key;
    }

    public String getDbName() {
        return dbName;
    }

    public String getTableName() {
        return tableName;
    }

    public String getKey() {
        return key;
    }
}