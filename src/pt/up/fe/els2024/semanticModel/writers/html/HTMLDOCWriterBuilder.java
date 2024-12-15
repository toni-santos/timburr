package pt.up.fe.els2024.semanticModel.writers.html;

import java.util.LinkedList;
import java.util.List;

public class HTMLDOCWriterBuilder {

    private String title;
    private List<String> inlineCSS;
    private List<String> inlineScript;
    private List<String> linkCSS;
    private List<String> linkScript;

    public HTMLDOCWriterBuilder(){
        title = "Table";
        inlineCSS = new LinkedList<>();
        inlineScript = new LinkedList<>();
        linkCSS = new LinkedList<>();
        linkScript = new LinkedList<>();

    }
    public HTMLDOCWriterBuilder setTitle(String title) {
        this.title = title;
        return this;
    }

    public HTMLDOCWriterBuilder addInilineCss(String css) {
        this.inlineCSS.add(css);
        return this;
    }

    public HTMLDOCWriterBuilder addLinkCss(String path) {
        this.linkCSS.add(path);
        return this;
    }

    public HTMLDOCWriterBuilder addLinkScript(String path) {
        this.linkScript.add(path);
        return this;
    }

    public HTMLDOCWriterBuilder addInLineScript(String path) {
        this.inlineScript.add(path);
        return this;
    }

    public WriterHTMLDoc build() {
        var writer = new WriterHTMLDoc();
        // TODO: Are Strings Immutable?
        writer.title = title;
        writer.inlineCSS = List.copyOf(inlineCSS);
        writer.inlineScript = List.copyOf(inlineScript);
        writer.linkCSS = List.copyOf(linkCSS);
        writer.linkScript = List.copyOf(linkScript);
        return writer;
    }

}
