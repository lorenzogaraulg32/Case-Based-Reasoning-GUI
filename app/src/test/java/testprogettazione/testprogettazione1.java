package testprogettazione;

import cbrlib.feature.Feature;
import cbrlib.plugin_components.type_feature.feature.FeatureComposit;
import cbrlib.plugin_components.type_feature.feature.FeatureDouble;
import cbrlib.feature.default_type.FeatureString;
import org.junit.jupiter.api.Test;
//import org.reflections.Reflections;

import java.util.Hashtable;

//import static org.reflections.ReflectionUtils.*;


public class testprogettazione1 {

    @Test
    void Constructor1record()
    {
        Hashtable<String, Integer> featureUsage = new Hashtable<>();

        featureUsage.put("prova",1);

        Integer val = featureUsage.get("pippo");
        System.out.println(val);
        val = featureUsage.get("prova");
        System.out.println(val);

    }

    @Test
    void check1instanceofinterface()
    {
        Feature prova1 = new FeatureString("prova","poppo");

        if (prova1 instanceof FeatureString)
        {
            System.out.println("prova1 è istanza di FeatureString");
        }else
        {
            System.out.println("prova1 non è istanza di FeatureString");
        }

        if (prova1 instanceof FeatureComposit)
        {
            System.out.println("prova1 è istanza di FeatureComposit");
        }
        else
        {
            System.out.println("prova1 non è istanza di FeatureComposit");
        }


        if (    !(prova1 instanceof FeatureString) &&
                !(prova1 instanceof FeatureDouble) &&
                !(prova1 instanceof FeatureComposit)
        )
        {
            throw new IllegalArgumentException("no accepted type");
        }


    }

    @Test
    void check2instanceofinterface()
    {
        Feature prova1 = new FeatureString("prova","poppo");

        if (    !(prova1 instanceof FeatureString) &&
                !(prova1 instanceof FeatureDouble) &&
                !(prova1 instanceof FeatureComposit)
        )
        {
            throw new IllegalArgumentException("no accepted type");
        }

    }


}
