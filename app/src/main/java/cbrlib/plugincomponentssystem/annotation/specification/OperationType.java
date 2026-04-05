package cbrlib.plugincomponentssystem.annotation.specification;

public enum OperationType {

    None("None"),

    //Inference Type
    InferenceClassification("Classification"),
    InferenceRegression("Regression"),

    //Validation Type
    ValidationClassification("ValidClassification"),
    ValidationRegression("ValidRegression");

    /* ***************************************
     *
     * INSTANCE CLASS
     *
     *********************************/

    //per ogni tipo accettato ha questo
    public final String label;

    private OperationType(String label) {
        this.label = label;
    }
}
