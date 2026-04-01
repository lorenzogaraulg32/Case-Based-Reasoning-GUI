package cbrlib.plugincomponentssystem.annotation.specification;

public enum PluginableType {

    MetadataType("MetadataType"),
    FeatureDistanceFunction("FeatureDistanceFunction"),

    Analysis("Analysis"),
    CategoricalEvaluator("CategoricalEvaluator"),
    NumericalEvaluator("NumericalEvaluator"),

    RetrivalStrategy("RetrivalStrategy"),
    ValidationStrategy("ValidationStrategy"),

    RegressionComponent("RegressionComponent"),
    ClassificationComponent("ClasificationComponent");

    /* ******************************************************/

    /* ***************************************
     *
     * INSTANCE CLASS
     *
     *********************************/

    //per ogni tipo accettato ha questo
    public final String label;

    private PluginableType(String label) {
        this.label = label;
    }


}
