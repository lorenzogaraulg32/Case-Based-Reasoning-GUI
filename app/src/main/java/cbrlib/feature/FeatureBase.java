package cbrlib.feature;

import cbrlib.logging_exception.logger.Logger;

public abstract class FeatureBase implements Feature {

    protected final String nameElm;


    public FeatureBase(String nameFeature)
    {
        if (nameFeature == null)
        {
            Logger.writeLogsErr("FeatureBase", "nameFeature is null");
            throw new IllegalArgumentException("nameFeature is null");
        }
        this.nameElm = nameFeature;
    }



    @Override
    public String getname()
    {
        return this.nameElm;
    }
}
