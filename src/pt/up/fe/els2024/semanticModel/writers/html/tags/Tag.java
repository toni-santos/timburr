package pt.up.fe.els2024.semanticModel.writers.html.tags;

import java.util.*;

public class Tag {
    public class Attribute {
        public String name;
        public HashSet<String> values;

        public Attribute(String name) {
            this.name = name;
            this.values = new HashSet<>();
        }

        public void add(String value) {
            this.values.add(value);
        }

        public boolean isEmpty() {
            return this.values.isEmpty();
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
    public Attribute cls = new Attribute("class");

    public Map<String, Attribute> attributes;

    {
        attributes = new HashMap<>();
        attributes.put("id", id);
        attributes.put("class", cls);
    }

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
        var specialAttrs = Set.of("class", "id");
        for (var entry : this.attributes.entrySet()) {
            var attr = entry.getValue();
            if (!(specialAttrs.contains(attr.name) && attr.isEmpty())) {
                s.append(" ");
                s.append(attr);
            }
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
