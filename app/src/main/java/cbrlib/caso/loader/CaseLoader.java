package cbrlib.caso.loader;


import cbrlib.caso.Case;
import cbrlib.packagedata.PackData;

import java.io.IOException;
import java.util.ArrayList;

//not in usage
public interface CaseLoader {


    ArrayList<ArrayList<String>> readHeaderANDFirstLineData() throws IOException;

    void loadFiles(PackData metadata) throws Exception;



}
