package cbrlib.plugin_components.distancefunction;

import cbrlib.feature.Feature;
import cbrlib.metadata.Metadata;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.PluginableType;
import cbrlib.plugincomponentssystem.annotation.specification.MetadataType;
import cbrlib.metadata.distance.FeatureDistanceFunction;
import org.apache.commons.lang3.StringUtils;

@PluginableItem(typeAddon = PluginableType.FeatureDistanceFunction)
@CommonName(name = "Levenshtein")
public class LevenshteinDistance implements FeatureDistanceFunction
{


    public LevenshteinDistance(Metadata metaD) throws IllegalArgumentException
    {


        //qui decidere quali tipi di Feature sono accettate
        if (!(
                ( metaD.getTipo().equals(MetadataType.CBRELMSTRING.label) ) ||
                ( metaD.getTipo().equals(MetadataType.CBRELMCOMPOSIT.label) )
            ))
        {
            throw new IllegalArgumentException("LevenshteinDistance non accetta questa Feature");
        }
    }



    public Double calcolateDistance(Feature ft1, Feature ft2)
    {
        int diff = StringUtils.getLevenshteinDistance( (String) ft1.getValore() , (String) ft2.getValore() );

        return (double) diff;
    }

    //private Double stringFeature() {}

}
