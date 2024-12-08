package cs321.search;

/**
 * Helper class for storing parsed command-line arguments.
 */
public class SSHSearchDatabaseArguments {
    private final String dbName;
    private final String tableName;
    private final String topFrequency;

    public SSHSearchDatabaseArguments(String dbName, String tableName, String topFrequency) {
        this.dbName = dbName;
        this.tableName = tableName;
        this.topFrequency = topFrequency;
    }

    public String getDbName() {
        return dbName;
    }

    public String getTableName() {
        return tableName;
    }

    public String getTopFrequency() {
        return topFrequency;
    }
}