package testprogettazione;

import org.junit.jupiter.api.Test;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;

public class DisplayLanguageLocate {

    /* *
     *
     * the idea is to use the Locate class to retrive all possible numberFormat
     *
     */

    @Test
    public void displayLanguageLocate()
    {
        Locale[] locales = Locale.getAvailableLocales();

        System.out.println("Lingue disponibili:");
        for (Locale locale : locales)
        {
            System.out.println(locale.getDisplayName());
        }

        System.out.println("Lingue disponibili:");
        for (Locale locale : locales)
        {
            System.out.println(locale.getLanguage());

        }

    }


    @Test
    public void NumberFormatLanguage() throws ParseException {
        Locale locale = new Locale.Builder().setLanguage("en").build();

        String numero = "10.0";

        NumberFormat formatter = NumberFormat.getInstance(locale);
        double number = formatter.parse(numero).doubleValue();

        System.out.println("number parsed: "+number);

    }






}
