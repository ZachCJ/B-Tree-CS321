package cs321.common;

/**
 * SSHParseKeys is a class that manages keys for SSH Btrees
 */
public class SSHParseKeys {

    public static enum KeyType {
        ACCEPTED_IP,
        ACCEPTED_TIME,
        FAILED_IP,
        FAILED_TIME,
        INVALID_IP,
        INVALID_TIME,
        REVERSEADDRESS_IP,
        REVERSEADDRESS_TIME,
        USER_IP
    }

    public static KeyType SSHKeyType;

    /**
     * Processes a line from a SSH log file into a usable key for a BTree
     * based on the key type of the tree.
     *
     * @param line The SSH line to process
     * @return A valid key if one is present, or null if no valid key is present
     */
    public static String parseSSHLogLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null; // Skip invalid or empty lines
        }

        String key = null;
        String ip = parseSSHLogLineIP(line); // Extract IP
        String time = parseSSHLogLineTime(line); // Extract time
        String logType = extractLogType(line); // Extract log type (Accepted, Failed, etc.)

        switch (SSHKeyType) {
            case ACCEPTED_IP:
                if ("Accepted".equals(logType) && ip != null) {
                    key = "Accepted-" + ip;
                }
                break;
            case ACCEPTED_TIME:
                if ("Accepted".equals(logType) && time != null) {
                    key = "Accepted-" + time;
                }
                break;
            case FAILED_IP:
                if ("Failed".equals(logType) && ip != null) {
                    key = "Failed-" + ip;
                }
                break;
            case FAILED_TIME:
                if ("Failed".equals(logType) && time != null) {
                    key = "Failed-" + time;
                }
                break;
            case INVALID_IP:
                if ("Invalid".equals(logType) && ip != null) {
                    key = "Invalid-" + ip;
                }
                break;
            case INVALID_TIME:
                if ("Invalid".equals(logType) && time != null) {
                    key = "Invalid-" + time;
                }
                break;
            case REVERSEADDRESS_IP:
                if ("reverse".equals(logType) && ip != null) {
                    key = "reverse-" + ip;
                }
                if("Address".equals(logType) && time != null) {
                    key = "Address-" + ip;
                }
                break;
            case REVERSEADDRESS_TIME:
                if ("reverse".equals(logType) && time != null) {
                    key = "reverse-" + time;
                }
                if("Address".equals(logType) && time != null) {
                    key = "Address-" + time;
                }
                break;
            case USER_IP:
                String user = parseSSHLogLineUser(line);
                if (user != null && ip != null) {
                    key = user + "-" + ip;
                }
                break;
            default:
                return null; // No matching key type
        }
        if(key != null && key.length() >= 32) {
            return key.substring(0, 32);
        }
        return key;
    }

    /**
     * Extracts the IP address from a log line.
     */
    private static String extractIP(String line) {
        String ipRegex = "\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(ipRegex);
        java.util.regex.Matcher matcher = pattern.matcher(line);
        return matcher.find() ? matcher.group() : null;
    }

    /**
     * Extracts the time (HH:MM:SS) from a log line.
     */
    private static String extractTime(String line) {
        String timeRegex = "\\d{2}:\\d{2}:\\d{2}";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(timeRegex);
        java.util.regex.Matcher matcher = pattern.matcher(line);
        return matcher.find() ? matcher.group() : null;
    }

    /**
     * Extracts the log type (Accepted, Failed, Invalid, reverse) from a log line.
     *
     * @param line The log line to analyze
     * @return The log type as a string, or null if no match is found
     */
    private static String extractLogType(String line) {
        if (line.contains("Accepted")) {
            return "Accepted";
        } else if (line.contains("Failed")) {
            return "Failed";
        } else if (line.contains("Invalid")) {
            return "Invalid";
        } else if (line.contains("reverse")) {
            return "reverse";
        } else if (line.contains("Address")) {
            return "Address";
        }
        return null;
    }

    /**
     * Extracts the user from the log line, if available.
     */
    private static String extractUser(String line) {
        String[] parts = line.split(" ");
        if (parts.length >= 5) {
            String potentialUser = parts[4];
            // Validate if the extracted part is not an IP
            if (!potentialUser.matches("\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b")) {
                return potentialUser;
            }
        }
        return null;
    }

    /**
     * Sets the SSHKeyType based on the type provided.
     */
    public static void setTreeType(String type) {
        switch (type.toLowerCase()) {
            case "accepted-ip":
                SSHKeyType = KeyType.ACCEPTED_IP;
                break;
            case "accepted-time":
                SSHKeyType = KeyType.ACCEPTED_TIME;
                break;
            case "failed-ip":
                SSHKeyType = KeyType.FAILED_IP;
                break;
            case "failed-time":
                SSHKeyType = KeyType.FAILED_TIME;
                break;
            case "invalid-ip":
                SSHKeyType = KeyType.INVALID_IP;
                break;
            case "invalid-time":
                SSHKeyType = KeyType.INVALID_TIME;
                break;
            case "reverseaddress-ip":
                SSHKeyType = KeyType.REVERSEADDRESS_IP;
                break;
            case "reverseaddress-time":
                SSHKeyType = KeyType.REVERSEADDRESS_TIME;
                break;
            case "user-ip":
                SSHKeyType = KeyType.USER_IP;
                break;
            default:
                throw new IllegalArgumentException("Invalid tree type: " + type);
        }
    }

    /**
     * Determines the SSHKeyType of a given line based on its content.
     *
     * @param line The SSH log line to analyze
     * @return The matching KeyType as a string, or null if no match is found
     */
    public static String getKeyTypeFromLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null; // Invalid or empty line
        }

        String logType = extractLogType(line); // Extract the log type
        String ip = parseSSHLogLineIP(line); // Extract IP
        String time = parseSSHLogLineTime(line); // Extract time

        // Match the log type and key elements
        if ("Accepted".equals(logType)) {
            if (ip != null) {
                return "accepted-ip";
            } else if (time != null) {
                return "accepted-time";
            }
        } else if ("Failed".equals(logType)) {
            if (ip != null) {
                return "failed-ip";
            } else if (time != null) {
                return "failed-time";
            }
        } else if ("Invalid".equals(logType)) {
            if (ip != null) {
                return "invalid-ip";
            } else if (time != null) {
                return "invalid-time";
            }
        } else if ("reverse".equals(logType) || "Address".equals(logType)) {
            if (ip != null) {
                return "reverseaddress-ip";
            } else if (time != null) {
                return "reverseaddress-time";
            }
        }

        return null; // No valid KeyType found
    }

    /**
     * Parses a line from the SSH log file to extract an IP address.
     *
     * @param line The line to parse
     * @return The extracted IP, or null if no valid IP is found
     */
    private static String parseSSHLogLineIP(String line) {
        if (line == null || line.isEmpty()) {
            return null;
        }

        // Regex for a valid IPv4 address
        String ipRegex = "\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(ipRegex);
        java.util.regex.Matcher matcher = pattern.matcher(line);

        // Return the first valid IP found
        if (matcher.find()) {
            if(matcher.groupCount() == 2) {
                return matcher.group(1);
            }
            return matcher.group();
        }
        return null;
    }

    /**
     * Parses a line from the SSH log file to extract a time.
     *
     * @param line The line to parse
     * @return The extracted time in HH:MM format, or null if no valid time is found
     */
    private static String parseSSHLogLineTime(String line) {
        if (line == null || line.isEmpty()) {
            return null;
        }

        // Regex for a valid time in HH:MM format
        String timeRegex = "\\b\\d{2}:\\d{2}\\b";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(timeRegex);
        java.util.regex.Matcher matcher = pattern.matcher(line);

        // Return the first valid time found
        if (matcher.find()) {
            return matcher.group();
        }
        return null;
    }

    /**
     * Parses a line from the SSH log file to extract the username.
     *
     * @param line The line to parse
     * @return The extracted username, or null if no valid username is found
     */
    private static String parseSSHLogLineUser(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }

        // Split the line into parts
        String[] parts = line.split("\\s");

        // Check if the line contains enough parts to include a username
        if(parts.length == 5 ) {
            String ipRegex = "\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b";
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(ipRegex);
            java.util.regex.Matcher matcher = pattern.matcher(line);
            matcher.find();
            if(!parts[3].equals(matcher.group()) && parts[3].length() < 16 && !parts[3].contains(".") && !parts[3].equals("no-data")){
                return parts[3];
            }
        }
        return null;
        //return null;
    }
}