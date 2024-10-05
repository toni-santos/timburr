package pt.up.fe.els2024.frontend;

import java.util.Map;

class RowProcessor {
    private String filename;
    private Map<String, Object> data;

    public RowProcessor(String filename, Map<String, Object> data) {
        this.filename = filename;
        this.data = data;

        System.out.println("Processed file: " + this.filename);

    }

    public Map<String, Object> getData() {
        return data;
    }
}