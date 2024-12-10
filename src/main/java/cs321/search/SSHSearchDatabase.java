package cs321.search;

import cs321.common.ParseArgumentException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SSHSearchDatabase {
    private static final String DB_URL_PREFIX = "jdbc:sqlite:";

    public static void main(String[] args) {
        try {
            SSHSearchDatabaseArguments parsedArgs = parseArguments(args);

            String dbUrl = DB_URL_PREFIX + parsedArgs.getDbName();
            try (Connection connection = DriverManager.getConnection(dbUrl)) {
                System.out.println("Connected to database: " + parsedArgs.getDbName());
                searchDatabase(connection, parsedArgs.getTableName(), parsedArgs.getTopFrequency());
            } catch (SQLException e) {
                System.err.println("Error connecting to the database: " + e.getMessage());
            }
        } catch (ParseArgumentException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static SSHSearchDatabaseArguments parseArguments(String[] args) throws ParseArgumentException {
        String dbName = null, tableName = null, topFrequency = null;

        for (String arg : args) {
            String[] parts = arg.split("=", 2);
            if (parts.length == 2) {
                switch (parts[0]) {
                    case "--database":
                        dbName = parts[1];
                        break;
                    case "--type":
                        tableName = parts[1];
                        break;
                    case "--top-frequency":
                        topFrequency = parts[1];
                        break;
                }
            }
        }

        if (dbName == null || tableName == null || topFrequency == null) {
            throw new ParseArgumentException("Database name, table name, and top frequency are required.");
        }
        return new SSHSearchDatabaseArguments(dbName, tableName, topFrequency);
    }

    public static void searchDatabase(Connection connection, String tableName, String topFrequency) throws SQLException {
        String sanitizedTableName = tableName.replace("-", "-");
        if (tableName.equalsIgnoreCase("accepted-ip")) tableName = "AcceptedIPs";
        if (tableName.equalsIgnoreCase("accepted-time")) tableName = "AcceptedTimes";
        if (tableName.equalsIgnoreCase("invalid-ip")) tableName = "InvalidIPs";
        if (tableName.equalsIgnoreCase("failed-ip")) tableName =  "FailedIPs";
        String query = "SELECT key, frequency FROM \"" + sanitizedTableName + "\" ORDER BY frequency DESC LIMIT ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, Integer.parseInt(topFrequency));
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.isBeforeFirst()) {
                    System.out.println("No data found for table: " + tableName);
                    return;
                }
                while (rs.next()) {
                    String key = rs.getString("key");
                    long frequency = rs.getLong("frequency");

                    // Adjust output formatting based on table name
                    if (tableName.startsWith("reverseaddress")) {
                        System.out.printf("reverse-%s %d%n", key, frequency);
                    } else if (tableName.startsWith("Address")) {
                        System.out.printf("Address-%s %d%n", key, frequency);
                    } else if (tableName.startsWith("Accepted")) {
                        System.out.printf("Accepted-%s %d%n", key, frequency);
                    } else if (tableName.startsWith("Failed")) {
                        System.out.printf("Failed-%s %d%n", key, frequency);
                    } else if (tableName.startsWith("Invalid")) {
                        System.out.printf("Invalid-%s %d%n", key, frequency);
                    } else {
                        System.out.println("Unknown table name: " + tableName);
                        System.out.printf("%s %d%n", key, frequency);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error executing query on table \"" + sanitizedTableName + "\": " + e.getMessage());
        }
    }
}