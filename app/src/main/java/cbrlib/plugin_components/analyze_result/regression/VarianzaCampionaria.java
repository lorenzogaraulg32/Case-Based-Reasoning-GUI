package cbrlib.plugin_components.analyze_result.regression;

import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.PluginableType;
import cbrlib.packagedata.Regression.Regression;

import java.util.ArrayList;

@PluginableItem(typeAddon = PluginableType.RegressionComponent)
@CommonName(name = "Varianza_campionaria")
public class VarianzaCampionaria implements Regression {

    public Double Calcolate(ArrayList<Double> numbers)
    {
        double VarCamp = 0.0;

        Double media = new MediaCampionaria().Calcolate(numbers);


        for (Double elm: numbers)
        {
            VarCamp = VarCamp + Math.pow((elm - media), 2);
        }

        return ( 1 / ( 1 - numbers.size() ) ) * VarCamp;

    }


}
