package pt.up.fe.els2024.semanticModel.writers.html.tags;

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
