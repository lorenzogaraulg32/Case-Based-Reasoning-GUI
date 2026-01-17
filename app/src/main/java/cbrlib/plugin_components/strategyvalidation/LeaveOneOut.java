package cbrlib.plugin_components.strategyvalidation;

import cbrlib.caso.Case;
import cbrlib.packagedata.strategy.strategyvalidation.ValidationStrategy;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;

import java.util.ArrayList;
import java.util.HashMap;

@PluginableItem(typeAddon = PluginableType.ValidationStrategy)
@CommonName(name = "LeaveOneOut")
public class LeaveOneOut extends ValidationStrategy {

    public LeaveOneOut() {}

    @Override
    public ArrayList<String> getParameter() {
        return null;
    }

    @Override
    public void setParameter(HashMap<String, String> parameters) {}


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
        this.totalIteration = datasetSize;
        return datasetSize;
    }


    @Override
    public HashMap<Integer,Case> getTestSet(ArrayList<Case> dataset, int iteration)
    {
        //init
        this.actualIteration = iteration;

        HashMap<Integer,Case> test = new HashMap<>();
        test.put(iteration,dataset.get(iteration));
        return test;
    }


}
