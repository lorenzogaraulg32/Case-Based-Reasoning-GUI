package cbrlib.plugin_components.analyze_result.regression;

import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.packagedata.Regression.Regression;

import java.util.ArrayList;

@PluginableItem(typeAddon = PluginableType.RegressionComponent)
@CommonName(name = "Media_campionaria")
public class MediaCampionaria implements Regression {

    public Double Calcolate(ArrayList<Double> numbers)
    {
        if (numbers.isEmpty())
        {
            return null;
        }


        Double sum = 0.0;

        for (Double elm: numbers)
        {
            sum = sum + elm;
        }

        return sum / numbers.size();
    }


}
