package pt.up.fe.els2024.semanticModel;

public class Column {
    private String name;
    private String id;
    private String value;
    private String default_;

    public Column(String name, String id, String value, String default_) {
        this.name = name;
        this.id = id;
        this.value = value;
        this.default_ = default_;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getDefault_() {
        return default_;
    }

    public void setDefault_(String default_) {
        this.default_ = default_;
    }
}
