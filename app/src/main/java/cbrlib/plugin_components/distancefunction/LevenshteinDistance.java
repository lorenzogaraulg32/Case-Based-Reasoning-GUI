package cbrlib.plugin_components.distancefunction;

import cbrlib.feature.Feature;
import cbrlib.metadata.Metadata;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.plugincomponentssystem.annotation.SupportedFeature;
import cbrlib.metadata.distance.FeatureDistanceFunction;
import org.apache.commons.lang3.StringUtils;

@PluginableItem(typeAddon = PluginableType.FeatureDistanceFunction, commonName = "Levenshtein")
@CommonName(name = "Levenshtein")
@SupportedFeature(value = {"stringa","composito"})
public class LevenshteinDistance implements FeatureDistanceFunction
{
    public LevenshteinDistance(Metadata metaD) {}



    public Double calcolateDistance(Feature ft1, Feature ft2)
    {
        int diff = StringUtils.getLevenshteinDistance( (String) ft1.getValore() , (String) ft2.getValore() );

        return (double) diff;
    }

    //private Double stringFeature() {}

}
