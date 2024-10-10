package pt.up.fe.els2024.semanticModel;

import java.util.List;

public class Source {
    private String path;
    private List<String> ids;

    public Source(String path, List<String> ids) {
        this.path = path;
        this.ids = ids;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public List<String> getIds() {
        return ids;
    }

    public void setIds(List<String> ids) {
        this.ids = ids;
    }
}
