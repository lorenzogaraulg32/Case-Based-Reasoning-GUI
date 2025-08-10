package testprogettazione;

import cbrlib.plugincomponentssystem.annotation.specification.MetadataType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;


public class enumTesting {

    @Test
    void listpropretyInside_enum()
    {
        MetadataType[] pp = MetadataType.values();

        ArrayList<MetadataType> pp2 = new ArrayList<>(List.of(MetadataType.values()));



    }


}
