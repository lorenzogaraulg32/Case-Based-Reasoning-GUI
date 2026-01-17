package cbrlib.annotation.loaderplugin;

import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;
import cbrlib.metadata.MetadataProprieta;
import cbrlib.metadata.default_type.MetadataBase;
import cbrlib.metadata.default_type.MetadataString;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.util.Map;

import static cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable.getComponents;
import static org.junit.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class AnalizeTest {

    @Test
    public void analize_classes() throws Exception
    {
        //LoaderPluginable.LoadPluginable();

        assertNotNull( getComponents(PluginableType.MetadataType.label) );
    }

    @Test
    public void Analize_CreateObject() throws Exception
    {
        /*   metadata definition   */
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        metaD.tipo = MetadataString.class.getAnnotation(CommonName.class).name();
        metaD.range = "s1"+ MetadataBase.SEPARATOREMETADATI +"s2"+ MetadataBase.SEPARATOREMETADATI +"s3"; //SEPARATORE: ";"

        metaD.opzionale = true;
        metaD.strongRange = true;
        metaD.funzionedistanza = "default";
        /*   metadata definition   */

        //load plugin
        //LoaderPluginable.LoadPluginable();
        assertNotNull( getComponents(PluginableType.MetadataType.label) );


        Map<String, Class<?>> MetaData = LoaderPluginable.getComponents(PluginableType.MetadataType.label);
        Class<?> MetaDataStringa = MetaData.get("stringa");

        Constructor<?> cons = MetaDataStringa.getConstructor(MetadataProprieta.class);
        MetadataString elm = (MetadataString) cons.newInstance(metaD);

        Assertions.assertNotNull(elm);
        assertEquals("provanome", elm.getName());
        assertEquals(MetadataString.class.getAnnotation(CommonName.class).name(), elm.getTipo());
        assertEquals("s1"+ MetadataBase.SEPARATOREMETADATI +"s2"+ MetadataBase.SEPARATOREMETADATI +"s3", elm.getRangeToString());

    }

}
