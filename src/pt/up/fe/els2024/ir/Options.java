package pt.up.fe.els2024.ir;

import java.util.Map;

public class Options {
    Map<String, Boolean> options;

    public Options (Map<String, Boolean> options) {
        this.options = options;
    }

    public Boolean keepFileCol() {
        Boolean exists = options.containsKey("keepFileCol");
        if (exists) return options.get("keepFileCol");
        return false;
    }

    public Boolean convertFileToFolder() {
        Boolean exists = options.containsKey("convertFileToFolder");
        if (exists) return options.get("convertFileToFolder");
        return false;
    }
}
