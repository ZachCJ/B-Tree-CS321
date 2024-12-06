package cs321.common;


/**
 * SSHParseKeys is a class that manages keys for SSH Btrees
 */
public class SSHParseKeys {

    static enum keyType {
        accepted_IP,
        accepted_Time,
        failed_IP,
        failed_Time,
        invalid_IP,
        invalid_Time,
        reverseAddress_IP,
        reverseAddress_Time,
        user_IP
    }
    
    public static keyType SSHKeyType;

    /**
     * Processes a line from a SSH log file into a usable key for a BTree
     *      based on the keytype of the tree;
     * 
     * @param line The SSH line to process
     * @return  A valid key if one is present, or null if no valid key is present
     */
    public static String parseSSHLogLine(String line) {
        String key = "";
        String IP = parseSSHLogLineIP(line);
        String time= parseSSHLogLineTime(line);
        String temp;
        switch (SSHKeyType) {
            case accepted_IP:
                temp = parseSSHLogLineAccepted(line);
                if(IP == null || temp == null) {
                    return null;
                }
                key = temp + "-" + IP;
                break;
            case accepted_Time:
                temp = parseSSHLogLineAccepted(line);
                if(time == null || temp == null) {
                    return null;
                }
                key = temp + "-" + time;
                break;
            case failed_IP:
                temp = parseSSHLogLineFailed(line);
                if(IP == null || temp == null) {
                    return null;
                }
                key = temp + "-" + IP;
                break;
            case failed_Time:
                temp = parseSSHLogLineFailed(line);
                if(time == null || temp == null) {
                    return null;
                }
                key = temp + "-" + time;
                break;
            case invalid_IP:
                temp = parseSSHLogLineInvalid(line);
                if(IP == null || temp == null) {
                    return null;
                }
                key = temp + "-" + IP;
                break;
            case invalid_Time:
                temp = parseSSHLogLineInvalid(line);
                if(time == null || temp == null) {
                    return null;
                }
                key = temp + "-" + time;
                break;
            case reverseAddress_IP:
                temp = parseSSHLogLineReverse(line);
                if(IP == null || temp == null) {
                    return null;
                }
                key = temp + "-" + IP;
                break;
            case reverseAddress_Time:
                temp = parseSSHLogLineReverse(line);
                if(time == null || temp == null) {
                    return null;
                }
                key = temp + "-" + time;
                break;
            case user_IP:
                temp = parseSSHLogLineUser(line);
                if(IP == null || temp == null) {
                    return null;
                }
                key = temp + "-" + IP;
                break;
            default:
                return null;
        }
        return key;
    }

    /**
     * Retruns a string representation of the keyType
     * 
     * @return the keyType in string form
     */
    public static String getKeyType() {
        switch(SSHKeyType) {
            case accepted_IP:
                return "accepted-ip";
            case accepted_Time:
                return "accepted-time";
            case failed_IP:
                return "failed-ip";
            case failed_Time:
                return "failed-time";
            case invalid_IP:
                return "invalid-ip";
            case invalid_Time:
                return "invalid-time";
            case reverseAddress_IP:
                return "reverseaddress-ip";
            case reverseAddress_Time:
                return "reverseaddress-time";
            case user_IP:
                return "user-ip";
            default:
                return null;
        }
    }

    /**
     * Extracts the keyType from a line
     * 
     * @param line - The line to parse
     * @return - A string representation of keyType
     */
    public static String getKeyTypeFromLine(String line) {
        String IP = parseSSHQueryIP(line);
        String time= parseSSHQueryTime(line);
        String temp;
        temp = parseSSHLogLineAccepted(line);
        if(IP != null && temp != null) {
            return "accepted-ip";
        }
        temp = parseSSHLogLineAccepted(line);
        if(time != null && temp != null) {
            return "accepted-time";
        }
        temp = parseSSHLogLineFailed(line);
        if(IP != null && temp != null) {
            return "failed-ip";
        }
        temp = parseSSHLogLineFailed(line);
        if(time != null && temp != null) {
            return "failed-time";
        }
        temp = parseSSHLogLineInvalid(line);
        if(IP != null && temp != null) {
            return "invalid-ip";
        }
        temp = parseSSHLogLineInvalid(line);
        if(time != null && temp != null) {
            return "invalid-time";
        }
        temp = parseSSHLogLineReverse(line);
        if(IP != null && temp != null) {
            return "reverseaddress-ip";
        }
        temp = parseSSHLogLineReverse(line);
        if(time != null && temp != null) {
            return "reverseaddress-time";
        }
        temp = parseSSHLogLineUser(line);
        if(IP != null && temp != null) {
            return "user-ip";
        }
        return null;
    }

    /**
     * Sets the SSHKeyType based of the type given
     *      In SSHCreateBTree the type is set by 
     * 
     * @param type - the treetype to save in this class
     */
    public static void setTreeType(String type) {
        switch (type) {
            case "accepted-ip":
                SSHKeyType = keyType.accepted_IP;
            case "accepted-time":
                SSHKeyType = keyType.accepted_Time;
            case "invalid-ip":
                SSHKeyType = keyType.invalid_IP;
            case "invalid-time":
                SSHKeyType = keyType.invalid_Time;
            case "failed-ip":
                SSHKeyType = keyType.failed_IP;
            case "failed-time":
                SSHKeyType = keyType.failed_Time;
            case "reverseaddress-ip":
                SSHKeyType = keyType.reverseAddress_IP;
            case "reverseaddress-time":
                SSHKeyType = keyType.reverseAddress_Time;
            case "user-ip":
                SSHKeyType = keyType.user_IP;
            default:
                throw new IllegalArgumentException("Unrecognized tree type");
        }
    }

    /**
     * Returns the key separated into it's two parts
     *      The key must have come from this class to work.
     * 
     * @param key   the key to process
     * @return null if there is no valid key, or a String array of two elements that
     *                  contain the two parts of the key.
     */
    public static String[] separateKeyElements(String key) {
        if( key == null) {
            return null;
        }
        int i = 0;
        while( key.charAt(i) != '-') {
            i++;
            if(i >= key.length()) {
                return null;
            }
        }
        return new String[]{key.substring(0, i), key.substring(i + 1, key.length())};
    }

    /**
     * Parses a line from the SSH log file to extract a IP.
     *
     * @param line The line to parse
     * @return The extracted IP, or null if no IP is found
     */
    private static String parseSSHLogLineIP(String line) {
        // This regex matches IP addresses in the log line
        String ipRegex = "\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(ipRegex);
        java.util.regex.Matcher matcher = pattern.matcher(line);

        if (matcher.find()) {
            String target = matcher.group();
            return target.substring(1,target.length());
        }

        return null;
    }

    /**
     * Parses a line from a SSH query to extract a IP.
     *
     * @param line The line to parse
     * @return The extracted IP, or null if no IP is found
     */
    private static String parseSSHQueryIP(String line) {
        // This regex matches IP addresses in the log line
        String ipRegex = "-(?:\\d{1,3}\\.){3}\\d{1,3}\\b";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(ipRegex);
        java.util.regex.Matcher matcher = pattern.matcher(line);

        if (matcher.find()) {
            String target = matcher.group();
            return target.substring(1,target.length());
        }

        return null;
    }

    /**
     * Parses a line from the SSH log file to extract a status.
     *
     * @param line The line to parse
     * @return The extracted status, or null if no status is found
     */
    private static String parseSSHLogLineAccepted(String line) {
        // This regex matches IP addresses in the log line
        if(line.contains("Accepted")) {
            return "accepted";
        }

        return null;
    } 

    /**
     * Parses a line from the SSH log file to extract a status.
     *
     * @param line The line to parse
     * @return The extracted status, or null if no status is found
     */
    private static String parseSSHLogLineFailed(String line) {
        // This regex matches IP addresses in the log line
        if(line.contains("Failed")) {
            return "failed";
        }

        return null;
    } 

    /**
     * Parses a line from the SSH log file to extract a status.
     *
     * @param line The line to parse
     * @return The extracted status, or null if no status is found
     */
    private static String parseSSHLogLineInvalid(String line) {
        // This regex matches IP addresses in the log line
        if(line.contains("Invalid")) {
            return "invalid";
        }

        return null;
    } 

    /**
     * Parses a line from the SSH log file to extract a status.
     *
     * @param line The line to parse
     * @return The extracted status, or null if no status is found
     */
    private static String parseSSHLogLineReverse(String line) {
        // This regex matches IP addresses in the log line
        if(line.contains("reverse")) {
            return "reverse";
        }

        return null;
    } 

    /**
     * Parses a line from the SSH log file to extract a time.
     *
     * @param line The line to parse
     * @return The extracted time, or null if no time is found
     */
    private static String parseSSHLogLineTime(String line) {
        String timeRegex = "^(?:\\d{1,2})/(?:\\d{1,2})\\b(\\d{1,2}:){1,2}\\d{1,2}";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(timeRegex);
        java.util.regex.Matcher matcher = pattern.matcher(line);

        if (matcher.find()) {
            String target = matcher.group();
            return target.substring(1,target.length());
        }

        return null;
    }

    /**
     * Parses a line from a SSH query to extract a time.
     *
     * @param line The line to parse
     * @return The extracted time, or null if no time is found
     */
    private static String parseSSHQueryTime(String line) {
        String timeRegex = "-(?:\\d{1,2})/(?:\\d{1,2})\\b(\\d{1,2}:){1,2}\\d{1,2}";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(timeRegex);
        java.util.regex.Matcher matcher = pattern.matcher(line);

        if (matcher.find()) {
            String target = matcher.group();
            return target.substring(1,target.length());
        }

        return null;
    }

      /**
     * Parses a line from the SSH log file to extract a time.
     *
     * @param line The line to parse
     * @return The extracted time, or null if no time is found
     */
    private static String parseSSHLogLineUser(String line) {
        int spaceCount = 0;
        int i = 0;
        int j = 0;
        while (spaceCount < 5 && j < line.length()) {
            if(line.charAt(i) == ' ') {
                spaceCount++;
            }
            if(spaceCount < 4) {
                i++;
            }
            j++;
        }
        //if no user is specified next element is IP
        if(parseSSHLogLineIP(line.substring(i, j)) != null) {
            return null;
        }

        return line.substring(i, j);
    }
}
