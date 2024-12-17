package pt.up.fe.els2024.ir;

import java.util.Map;

public class Options {
    Map<String, Object> options;

    public Options (Map<String, Object> options) {
        this.options = options;
    }

    public Boolean keepFileCol() {
        Boolean exists = options.containsKey("keepFileCol");
        if (exists) return (Boolean) options.get("keepFileCol");
        return false;
    }

    public Boolean convertFileToFolder() {
        Boolean exists = options.containsKey("convertFileToFolder");
        if (exists) return (Boolean) options.get("convertFileToFolder");
        return false;
    }

    public Map<String, Object> subConfig() {
        Boolean exists = options.containsKey("subConfig");
        if (exists) return (Map<String, Object>) options.get("subConfig");
        return null;
    }

    public String sourceBasis() {
        Boolean exists = options.containsKey("sourceBasis");
        if (exists) return (String) options.get("sourceBasis");
        return null;
    }
}
