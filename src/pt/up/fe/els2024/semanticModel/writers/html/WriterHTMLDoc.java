package pt.up.fe.els2024.semanticModel.writers.html;

import pt.up.fe.els2024.semanticModel.Table;
import pt.up.fe.els2024.semanticModel.writers.Writer;
import pt.up.fe.els2024.semanticModel.writers.html.tags.Tag;
import pt.up.fe.els2024.semanticModel.writers.html.tags.Text;

import java.util.LinkedList;
import java.util.List;

public class WriterHTMLDoc implements Writer {

    public String title;
    public List<String> inlineCSS;
    public List<String> inlineScript;
    public List<String> linkCSS;
    public List<String> linkScript;

    public Tag tag(String tagName, String content) {
        return new Tag(tagName, List.of(new Text(content)));
    }

    public Tag tag(String tagName, List<Tag> children) {
        return new Tag(tagName, children);

    }

    public Tag toTag(Table t) {

        List<Tag> headTags = new LinkedList<>();

        headTags.add(tag("title", "Table HTML"));

        headTags.addAll(linkCSS.stream().map(path -> {
            var res = new Tag("link");
            res.getAttribute("type").add("text/css");
            res.getAttribute("rel").add("stylesheet");
            res.getAttribute("href").add(path);
            return res;
        }).toList());

        headTags.addAll(linkScript.stream().map(path -> {
            var res = new Tag("script");
            res.getAttribute("src").add(path);
            res.addAttribute("defer");
            return res;
        }).toList());
        var head = tag("head", headTags);

        List<Tag> bodyTags = new LinkedList<>();

        var w = new WriterHTML();
        bodyTags.add(tag("main",List.of(w.toTag(t))));

        bodyTags.addAll(inlineCSS.stream().map(css -> tag("style", css)).toList());

        bodyTags.addAll(inlineScript.stream().map(code -> tag("script", code)).toList());
        var body = tag("body", bodyTags);

        var html = tag("html", List.of(head, body));
        return html;
    }

    @Override
    public String write(Table t) {
        return toTag(t).toString();
    }
}
