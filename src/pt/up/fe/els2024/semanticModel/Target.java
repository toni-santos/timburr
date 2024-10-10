package pt.up.fe.els2024.semanticModel;

import java.util.List;

public class Target {
    private String path;
    private List<String> extensions;
    private String id;

    public Target(String path, String id, List<String> extensions) {
        this.path = path;
        this.id = id;
        this.extensions = extensions;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public List<String> getExtensions() {
        return extensions;
    }

    public void setExtensions(List<String> extensions) {
        this.extensions = extensions;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
