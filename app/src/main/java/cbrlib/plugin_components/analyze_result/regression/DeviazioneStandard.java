package cbrlib.plugin_components.analyze_result.regression;

import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.packagedata.Regression.Regression;

import java.util.ArrayList;

@PluginableItem(typeAddon = PluginableType.RegressionComponent)
@CommonName(name = "Deviazione_Standard")
public class DeviazioneStandard implements Regression {

    public Double Calcolate(ArrayList<Double> numbers)
    {
        if (numbers.size() < 2)
        {
            return null;
        }

        return Math.sqrt( new VarianzaCampionaria().Calcolate(numbers) );
    }


}
