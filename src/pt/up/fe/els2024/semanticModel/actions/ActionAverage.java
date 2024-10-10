package pt.up.fe.els2024.semanticModel.actions;

// TODO: how to pass on the value???
public class ActionAverage implements Action {

    private final String type = "average";
    private final ActionAverageParams params;

    public ActionAverage(ActionAverageParams params){
        this.params = params;
    }
    public String getType() {return type;}
    public ActionParams getParams() {return params;}

    @Override
    public void run() {
        double average = 0;
        double sum = 0.0;
        int count = 0;
        // TODO: GET TABLE FROM ID
//        var column = this.params.table().getColumn(this.params.column());
//        for (int i = 1; i < column.size(); i++) {
//            Object value = column.get(i);
//            try {
//                double numericValue = Double.parseDouble(value.toString().trim());
//                sum += numericValue;
//                count++;
//            } catch (NumberFormatException e) {
//                throw new IllegalArgumentException("Non-numeric value found: " + value);
//            }
//        }

        if (count != 0) average = sum / count;
        // TODO: Only for now
        System.out.printf("Average: %f",average);
        throw new IllegalArgumentException("No numeric values found.");
    }
}
