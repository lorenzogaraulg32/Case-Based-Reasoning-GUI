package cbrlib.plugincomponentssystem.annotation;

public enum PluginableType {

    MetadataType("MetadataType"),
    FeatureDistanceFunction("FeatureDistanceFunction"),

    RetrivalStrategy("ValidationStrategy"),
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
