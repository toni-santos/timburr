package pt.up.fe.els2024.semanticModel.writers.html;

import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.writers.Writer;
import pt.up.fe.els2024.semanticModel.writers.html.tags.Tag;
import pt.up.fe.els2024.semanticModel.writers.html.tags.Text;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;


public class WriterHTML implements Writer {


    public Tag tag(String tagName, String content) {
        return new Tag(tagName, List.of(new Text(content)));
    }

    public Tag tag(String tagName, List<Tag> children) {
        return new Tag(tagName, children);

    }

    public Tag toTag(Table t) {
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
            styles = Files.readString(Paths.get("src/pt/up/fe/els2024/semanticModel/writers/html/tables.css"));
        } catch (IOException e) {
            System.err.println("Could Not Load CSS");
        }
        var css = tag("style", styles);

        String js = "console.log('Hello Table');";
        try {
            // https://dev.to/dcodeyt/creating-beautiful-html-tables-with-css-428l
            js = Files.readString(Paths.get("src/pt/up/fe/els2024/semanticModel/writers/html/table.js"));
        } catch (IOException e) {
            System.err.println("Could Not Load JS");
        }
        var script = tag("script", js);
        return tag("main", List.of(css, table, script));
    }

    @Override
    public String write(Table t) {
        return toTag(t).toString();
    }
}
