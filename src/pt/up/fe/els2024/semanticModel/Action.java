package pt.up.fe.els2024.semanticModel;

public abstract class Action {
        private ActionParameter params;
        private String type;
        public ActionParameter getParams(){return params;}
        private String getType() {return type;}
        abstract void run();
}
