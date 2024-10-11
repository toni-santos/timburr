package pt.up.fe.els2024.ir.actions;

public record ActionConfigAverage (ActionConfigAverageParams params, String type) implements ActionConfig {
    @Override
    public String getType() {
        return this.type();
    }
}
