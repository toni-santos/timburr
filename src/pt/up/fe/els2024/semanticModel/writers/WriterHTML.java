package pt.up.fe.els2024.semanticModel.writers;

import pt.up.fe.els2024.semanticModel.Table;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.LinkedList;
import java.util.List;


public class WriterHTML implements Writer {

    public class Tag {
        public List<Tag> children;
        public String id = null;
        public List<String> cls = null;
        public String name;

        public Tag(String name) {
            this.name = name;
            this.children = new LinkedList<>();
            this.id = null;
            this.cls = new LinkedList<>();
        }

        public Tag(String name, List<Tag> children) {
            this.name = name;
            this.children = children;
            this.id = null;
            this.cls = new LinkedList<>();
        }

        public String toString(int nested) {
            var s = new StringBuilder("<");
            s.append(name);
            if (this.id != null) {
                s.append(" id=\"");
                s.append(id);
                s.append("\"");
            }
            if (!this.cls.isEmpty()) {
                s.append(" class=\"");
                s.append(String.join(" ", this.cls));
                s.append("\"");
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
        table.cls.add("styled-table");
        table.cls.add("test");

        String styles = "* { color: red;}";
        try {
            // https://dev.to/dcodeyt/creating-beautiful-html-tables-with-css-428l
            styles = Files.readString(Paths.get("src/pt/up/fe/els2024/semanticModel/writers/tables.css"));
        } catch (IOException e) {
            System.err.println("Could Not Load CSS");
        }
        var css = tag("style", styles);

        String js = "console.log('Hello Table');";
        try {
            // https://dev.to/dcodeyt/creating-beautiful-html-tables-with-css-428l
            js = Files.readString(Paths.get("src/pt/up/fe/els2024/semanticModel/writers/table.js"));
        } catch (IOException e) {
            System.err.println("Could Not Load JS");
        }
        var script = tag("script", js);
        return tag("main", List.of(css, table, script)).toString();

    }
}
