package pt.up.fe.els2024.semanticModel.writers;

import pt.up.fe.els2024.semanticModel.Table;

import java.util.LinkedList;
import java.util.List;


public class WriterHTML implements Writer {

    public class Tag {
        public List<Tag> children;
        public String name;

        public Tag(String name) {
            this.name = name;
            this.children = new LinkedList<>();
        }

        public Tag(String name, List<Tag> children) {
            this.name = name;
            this.children = children;
        }

        public String toString(int nested) {
            var s = new StringBuilder("<");
            s.append(name);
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

    public class Text extends Tag {
        public String text;

        public Text(String text) {
            super("text");
            this.text = text;
        }

        @Override
        public String toString() {
            return this.text;
        }

        @Override
        public String toString(int c) {
            return this.text;
        }
    }

    public Tag tag(String tagName, String content) {
        return new Tag(tagName, List.of(new Text(content)));

    }

    public Tag tag(String tagName, List<Tag> children) {
        return new Tag(tagName, children);

    }

    @Override
    public String write(Table t) {
        var s = new StringBuilder();
        var table = tag("table", List.of(
                tag("thead",
                        t.getColumnList().stream().map(h -> tag("th", h)).toList()
                ),
                tag("tbody",
                        t.getMatrix().stream().map(row -> tag("tr", row.stream().map(v -> tag("td", v)).toList()
                        )).toList()
                )
        ));
        return table.toString();

    }
}
