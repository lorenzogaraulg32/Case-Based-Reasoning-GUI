package cbrlib.plugin_components.strategyvalidation;

import cbrlib.caso.Case;
import cbrlib.logging_exception.logger.Logger;
import cbrlib.packagedata.strategy.validation.ValidationStrategy;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;

import java.util.*;

@PluginableItem(typeAddon = PluginableType.ValidationStrategy, commonName = "KFold")
@CommonName(name = "KFold")
public class KFold extends ValidationStrategy {

    /* accepted parameter */
    public static final Set<String> ACCEPTED_PARAMETERS = Collections.unmodifiableSet(
            Set.of("Kiteration")
    );

    /* mapped parameter */
    private Integer Kiteration;


    public KFold()
    {
        super();

        this.Kiteration = null;
    }

    @Override
    public ArrayList<String> getParameter()
    {
        return new ArrayList<>(ACCEPTED_PARAMETERS);
    }

    @Override
    public void setParameter(HashMap<String, String> parameters)
    {
        //K_iteration Parameter
        String value = parameters.get("Kiteration");
        if(value == null)
        {
            Logger.writeLogsErr("KFoldIter","value must be not null");
            throw new IllegalArgumentException("Error in KFoldIter, Parameter required must be not null");
        }
        this.Kiteration = Integer.parseInt(value);


        this.RequireParametersSet = true;
    }


    @Override
    public int getTotalIterations(int datasetSize)
    {
        if(!this.RequireParametersSet) //if false
            throw new IllegalArgumentException("Error Required Parameters Must be set");

        return Kiteration;
    }

    @Override
    public boolean isFoldEnd()
    {
        //each experiment need to use a new matrix
        return true;
    }


    @Override
    public HashMap<Integer,Case> getTestSet(ArrayList<Case> dataset, int iteration)
    {
        if(!this.RequireParametersSet) //if false
        {
            throw new IllegalArgumentException("Error Required Parameters Must be set");
        }

        if (iteration < 0 || iteration >= Kiteration)
        {
            throw new IllegalArgumentException("Error: Iteration index out of bounds");
        }

        //init
        int foldSize = dataset.size() / Kiteration;
        int start = iteration * foldSize;
        int end = (iteration == Kiteration - 1) ? dataset.size() : start + foldSize;

        HashMap<Integer,Case> TestSet = new HashMap<>();
        for (int i = start; i < end; i++)
        {
            TestSet.put(i, dataset.get(i));
        }

        return TestSet;
    }


}
