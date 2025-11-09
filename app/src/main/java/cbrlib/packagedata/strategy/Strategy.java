package cbrlib.packagedata.strategy;

import java.util.ArrayList;
import java.util.HashMap;

public abstract class Strategy {

    protected boolean RequireParametersSet;


    protected Strategy()
    {
        RequireParametersSet=false;
    }

    public abstract ArrayList<String> getParameter();

    public abstract void setParameter(HashMap<String, String> parameters);

}
