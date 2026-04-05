package cbrlib.plugin_components.strategyvalidation;

import cbrlib.caso.Case;
import cbrlib.logging_exception.logger.Logger;
import cbrlib.packagedata.strategy.validation.ValidationStrategy;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;

import java.util.*;

@PluginableItem(typeAddon = PluginableType.ValidationStrategy, commonName = "RandomizeCrossValidation")
@CommonName(name = "RandomizeCrossValidation")
public class RandomizeCrossValidation extends ValidationStrategy {

    /* accepted parameter */
    public static final Set<String> ACCEPTED_PARAMETERS = Collections.unmodifiableSet(
            Set.of("testSetSize")
    );

    /* mapped parameter */
    private boolean RequireParametersSet;
    private Integer testSetSize;

    public RandomizeCrossValidation()
    {
        this.RequireParametersSet = false;
        this.testSetSize = null;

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
        String value = parameters.get("testSetSize");
        if(value == null)
        {
            Logger.writeLogsErr("RandomizeCrossValidation","value must be not null");
            throw new IllegalArgumentException("Error in RandomizeCrossValidation, Parameter required must be not null");
        }
        this.testSetSize = Integer.parseInt(value);


        this.RequireParametersSet = true;
    }

    @Override
    public boolean isFoldEnd()
    {
        //each experiment need to use the same matrix
        if ( (this.totalIteration != null) && (this.actualIteration != null) )
        {
            return this.actualIteration.equals(this.totalIteration-1);
        }

        return false;
    }


    @Override
    public int getTotalIterations(int datasetSize)
    {
        this.totalIteration = 1;
        return 1;
    }

    @Override
    public HashMap<Integer,Case> getTestSet(ArrayList<Case> dataset, int iteration)
    {
        if(!this.RequireParametersSet) //if false
        {
            throw new IllegalArgumentException("Error Required Parameters Must be set");
        }

        if (this.testSetSize > dataset.size())
        {
            throw new IllegalArgumentException("Error testSetSize Greater of dataset size");
        }

        this.actualIteration = 0;
        //init
        HashMap<Integer,Case> TestSet = new HashMap<>();

        Random random = new Random();
        for (int i = 0; i < this.testSetSize; i++)
        {
            int index = random.nextInt(0,dataset.size());
            TestSet.put(index,dataset.get(index));
        }


        return TestSet;
    }


}
