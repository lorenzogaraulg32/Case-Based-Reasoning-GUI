package cbrlib.packagedata.strategy.inference;

import cbrlib.caso.CaseResult;
import cbrlib.logging_exception.logger.Logger;
import cbrlib.packagedata.strategy.Strategy;
import cbrlib.plugincomponentssystem.annotation.OperatorInfo;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;

import java.util.ArrayList;
import java.util.Map;

public abstract class InferenceBase extends Strategy {


    protected Integer AnalyzedCases;

    protected Boolean load_completed = false;


    protected void validateStateForInference()
    {
        if ( !this.RequireParametersSet)
        {
            Logger.writeLogsErr("Inference", "Parameters must be set before calling this method");
            throw new IllegalStateException("Parameters must be set before calling this method");
        }
    }



    /* *************************************
     *
     *  UTILITY STATIC FUNCTION
     *
     ***************************************/

    /**
     * Retrieves all supported types (only for Regression or Classification) for the specified pluginable type, filtered by the validation condition.
     *
     * @param type the pluginable type for which supported types are to be retrieved
     * @param OnlySupportValidation a Boolean indicating whether to include only those types that support validation
     * @return a list of supported type names that meet the validation condition
     */
    protected static ArrayList<String> getFilteredSupportedTypes(PluginableType type, Boolean OnlySupportValidation)
    {
              //se non è nullo e                               Classificazione            o                  Regressione
        assert( (type != null) && (type.equals(PluginableType.ClassificationComponent) || type.equals(PluginableType.RegressionComponent)) );

        Map<String, Class<?>> components = LoaderPluginable.getComponents(type.label);
        ArrayList<String> allSupportedTypes = new ArrayList<>();

        //filtrare tutti i componenti con solo le classi che rispettano le condizioni del boolean
        for (Map.Entry<String, Class<?>> entry : components.entrySet())
        {
            OperatorInfo note = entry.getValue().getAnnotation(OperatorInfo.class);
            if (note != null && (note.Validation() == OnlySupportValidation) )
            {
                allSupportedTypes.add(entry.getKey());
            }
        }

        return allSupportedTypes;
    }



}
