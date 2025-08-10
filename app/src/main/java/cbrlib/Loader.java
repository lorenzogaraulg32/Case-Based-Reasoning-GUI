package cbrlib;

import cbrlib.caso.loader.CaseLoader;
import cbrlib.logging.Logger;
import cbrlib.metadata.loader.MetadataLoader;
import cbrlib.plugincomponentssystem.annotation.PluginableType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.loader.MetadataLoaderJson;
import cbrlib.packagedata.PackData;

import java.io.File;
import java.util.ArrayList;

public class Loader {

    private final MetadataLoader loaderMetadata;

    private final CaseLoader loaderEntityData;

    //parsed data
    private PackData packData;


    private Boolean enableLoadData = false;

    public Loader(CaseLoader DataFile, MetadataLoader MetadataFile) throws Exception
    {
        LoaderPluginable.LoadPluginable();


        //Metadata Loader
        this.loaderMetadata = MetadataFile;

        //Case Loader
        this.loaderEntityData = DataFile;
    }


    public void checkHeader() throws Exception
    {
        this.loaderMetadata.loadConfig();

        ArrayList<ArrayList<String>> first2Line = this.loaderEntityData.readHeaderANDFirstLineData();

        this.loaderMetadata.checkHeader(first2Line);


        this.packData = new PackData(first2Line.get(0),this.loaderMetadata.getConfig());
                      //new PackageData(new ArrayList<String>(this.loaderMetadata.getConfig().keySet()),this.loaderMetadata.getConfig());

        this.enableLoadData = true;
    }


    public void loadData() throws Exception
    {
        if (!this.enableLoadData)
        {
            throw new IllegalArgumentException("funzione non abilitata");
        }

        this.loaderEntityData.loadFiles(this.packData);

    }

    public PackData getPackData() throws Exception
    {
        this.checkHeader();
        this.loadData();

        return this.packData;
    }


}
