package pt.up.fe.els2024.semanticModel.writers.html;

import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.writers.Writer;
import pt.up.fe.els2024.semanticModel.writers.html.tags.Tag;
import pt.up.fe.els2024.semanticModel.writers.html.tags.Text;

import java.util.List;


public class WriterHTML implements Writer {


    public Tag tag(String tagName, String content) {
        return new Tag(tagName, List.of(new Text(content)));
    }

    public Tag tag(String tagName, List<Tag> children) {
        return new Tag(tagName, children);

    }

    public Tag objectToTag(Object object) {
        if (object instanceof Table) {
            return toTag((Table) object);
        }
        return new Text(object.toString());
    }

    public Tag toTag(Table t) {
        return tag("table", List.of(
                tag("thead", List.of(
                        tag("tr", t.getHeader().stream().map(h -> tag("th", h)).toList()))
                ),
                tag("tbody",
                        t.getMatrix().stream().map(row -> tag("tr", row.stream().map(v -> tag("td", List.of(objectToTag(v)))).toList()
                        )).toList()
                )
        ));
    }

    @Override
    public String write(Table t) {
        return toTag(t).toString();
    }
}
