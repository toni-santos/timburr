package pt.up.fe.els2024.semanticModel.writers.html.tags;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class Tag {
    public class Attribute {
        private String name;
        private HashSet<String> values;

        public Attribute(String name) {
            this.name = name;
            this.values = new HashSet<>();
        }

        public void add(String value) {
            this.values.add(value);

        }

        public void toggle(String value) {
            if (this.values.contains(value)) {
                this.values.remove(value);
            } else {
                this.values.add(value);
            }

        }

        public void remove(String value) {
            this.values.remove(value);
        }

        @Override
        public String toString() {
            if (values.isEmpty()) {
                return this.name;
            }
            return this.name + "=\"" + String.join(" ", values) + "\"";
        }
    }

    public String name;
    public List<Tag> children;

    public Attribute id = new Attribute("id");
    public Attribute cls = new Attribute("cls");

    public Map<String, Attribute> attributes = Map.of("id", id, "cls", cls);

    public Tag(String name) {
        this.name = name;
        this.children = new LinkedList<>();
    }

    public Tag(String name, List<Tag> children) {
        this.name = name;
        this.children = children;
    }

    public void addAttribute(String name) {
        if (!attributes.containsKey(name)) {
            attributes.put(name, new Attribute(name));
        }
    }

    public Attribute getAttribute(String name) {
        if (!attributes.containsKey(name)) {
            attributes.put(name, new Attribute(name));
        }
        return attributes.get(name);
    }

    public String toString(int nested) {
        var s = new StringBuilder("<");
        s.append(name);
        for (var attr : this.attributes.entrySet()) {
            s.append(attr.getValue().toString());
        }
        s.append(">");
        if (!children.isEmpty()) {
            if (children.get(0).name.equals("text")) {
                s.append(children.get(0).toString());
            } else {
                s.append("\n");
                for (var child : children) {
                    s.repeat(" ", (nested + 1) * 2);
                    s.append(child.toString(nested + 1));
                }
                s.repeat(" ", nested * 2);
            }
        }
        s.append("</");
        s.append(name);
        s.append(">");
        s.append("\n");
        return s.toString();

    }

    @Override
    public String toString() {
        return toString(0);
    }


}
