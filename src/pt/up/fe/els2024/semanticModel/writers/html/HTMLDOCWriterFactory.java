package pt.up.fe.els2024.semanticModel.writers.html;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class HTMLDOCWriterFactory {

    public static WriterHTMLDoc prettyHTMLDoc() throws IOException {
        var builder = new HTMLDOCWriterBuilder()
                .setTitle("Pretty Table")
                .addInilineCss(Files.readString(Paths.get("src/pt/up/fe/els2024/semanticModel/writers/html/tables.css")))
                .addInLineScript(Files.readString(Paths.get("src/pt/up/fe/els2024/semanticModel/writers/html/table.js")));
        return builder.build();
    }

    public static WriterHTMLDoc rawHTMLDoc() {
        var builder = new HTMLDOCWriterBuilder()
                .setTitle("Raw HTML");
        return builder.build();
    }

    public static WriterHTMLDoc prettyHTMLDocLink() throws IOException {
        var builder = new HTMLDOCWriterBuilder()
                .setTitle("Pretty Table")
                .addLinkCss("src/pt/up/fe/els2024/semanticModel/writers/html/tables.css")
                .addInLineScript("src/pt/up/fe/els2024/semanticModel/writers/html/table.js");
        return builder.build();
    }

    public static WriterHTMLDoc nestedTablesForeignKey() throws IOException {
        //TODO
        return prettyHTMLDoc();
    }

    public static WriterHTMLDoc nestedTablesTrue() throws IOException {
        //TODO
        return prettyHTMLDoc();
    }

}
