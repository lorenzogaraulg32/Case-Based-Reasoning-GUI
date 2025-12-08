package testprogettazione;

import org.junit.jupiter.api.Test;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DoubleParserTest {

    /*--------TEST parser Double---------------*/
    @Test
    public void test1_100withpunto()
    {
        Double pp = parsingStringToDoubleV2("100.0");



        assertEquals(100.0, pp);
    }

    @Test
    public void test2_100withComma()
    {
        Double pp = parsingStringToDoubleV2("100,0");

        assertEquals(100.0, pp);
    }

    @Test
    public void test3_100noDecimal()
    {
        Double pp = parsingStringToDoubleV2("100");

        assertEquals(100.0, pp);
    }


    /*----------------------- TestingFunction ------------------------------*/

    public static Double parsingStringToDoubleV1(String number)
    {
        double returnValue;

        try
        {
            NumberFormat nf = NumberFormat.getInstance(Locale.getDefault());
            returnValue = nf.parse(number).doubleValue();
        }
        catch (ParseException e)
        {
            throw new IllegalArgumentException("format not legal, "+e);
        }


        return returnValue;
    }


    public static Double parsingStringToDoubleV2(String number)
    {
        double returnValue;

        returnValue = Double.parseDouble(number.replaceAll(",","."));


        return returnValue;
    }





    /*--------- double parser V3 -----------*/


    @Test
    public void test1V2_howFindFirstCharacter()
    {
        String number = "100,000,000,000.0";


        ArrayList<Integer> positionsForComma = new ArrayList<>();
        ArrayList<Integer> positionsForPoint = new ArrayList<>();

        // Iterazione da sinistra
        int i = number.length()-1;
        while ( (0 < i) && ( positionsForComma.isEmpty() || positionsForPoint.isEmpty() ))
        {
            if (number.charAt(i) == ',') //trovato ','
            {
                positionsForComma.add(i);
            }
            else if (number.charAt(i) == '.') //travato '.'
            {
                positionsForPoint.add(i);
            }

            i -= 1;
        }

        Comparator<Integer> descendingComparator = Comparator.naturalOrder();
        positionsForComma.sort(descendingComparator);

        System.out.println("Posizioni da comma: " + positionsForComma);
        System.out.println("Posizioni da punto: " + positionsForPoint);

        //idea ottimizzazione se trovo il carattere più di una volta non è il separatore della parte decimale

    }

    @Test
    public void test1V2_100withpunto() throws ParseException
    {
        Double pp = DetectAndParseNumberFormat("100.0");



        assertEquals(100.0, pp);
    }

    @Test
    public void test1V2_100withComma() throws ParseException
    {
        Double pp = DetectAndParseNumberFormat("100,0");

        assertEquals(100.0, pp);
    }

    @Test
    public void test1V2_100noDecimal() throws ParseException
    {
        Double pp = DetectAndParseNumberFormat("100");

        assertEquals(100.0, pp);
    }

    @Test
    public void test1V2_combination_of_separator() throws ParseException
    {
        Double pp = DetectAndParseNumberFormat("1.100.100");



        assertEquals(1100100.0, pp);
    }

    @Test
    public void test2V2_combination_of_separator() throws ParseException
    {
        Double pp = DetectAndParseNumberFormat("1.100.100,21");



        assertEquals(1100100.21, pp);
    }



    @Test
    public void test3V2_combination_of_separator() throws ParseException
    {
        Double pp = DetectAndParseNumberFormat("1,100,100");

        assertEquals(1100100.0, pp);
    }

    @Test
    public void test4V2_combination_of_separator() throws ParseException
    {
        Double pp = DetectAndParseNumberFormat("1,100,100.21");



        assertEquals(1100100.21, pp);
    }




    /**
     * this function need to try to detect the number format using the position
     * of "." and "," and using a default if i have only 1 separator in the String rapresentative the number
     * to parse
     * @param number numero in formato sconosciuto
     * @return il numero convertito nel formato Double
     */
    public static Double DetectAndParseNumberFormat(String number) throws ParseException
    {
        double returnValue;


        //analyse string
        ArrayList<Integer> positionsForComma = new ArrayList<>();
        ArrayList<Integer> positionsForPoint = new ArrayList<>();

        // Iterazione da sinistra
        int i = number.length()-1; //init counter
        while ( (0 < i) &&
                ( positionsForComma.isEmpty() || positionsForPoint.isEmpty() ) &&
                (positionsForComma.size() < 2 && positionsForPoint.size() < 2 )    )
        {
            if (number.charAt(i) == ',') //trovato ','
            {
                positionsForComma.add(i);
            }
            else if (number.charAt(i) == '.') //travato '.'
            {
                positionsForPoint.add(i);
            }

            i -= 1;
        }

        //debug
        System.out.println("Posizioni da comma: " + positionsForComma);
        System.out.println("Posizioni da punto: " + positionsForPoint);



        //detect the number format
        if (positionsForComma.isEmpty() && positionsForPoint.isEmpty())
        {
            NumberFormat nf = NumberFormat.getInstance(Locale.getDefault());
            returnValue = nf.parse(number).doubleValue();
            return returnValue;
        }


        //default case trait the separator as decimal separator
        if (positionsForComma.isEmpty() && positionsForPoint.size() == 1)
        {
            //debug
            System.out.println("comma vuoto, 1 point");

            NumberFormat nf = NumberFormat.getInstance(Locale.US);
            returnValue = nf.parse(number).doubleValue();
            return returnValue;
        }
        else if (positionsForPoint.isEmpty() && positionsForComma.size() == 1)
        {
            //debug
            System.out.println("point vuoto, 1 comma");

            NumberFormat nf = NumberFormat.getInstance(Locale.ITALIAN);
            returnValue = nf.parse(number).doubleValue();

            return returnValue;
        }

        //more then one character and other empty
        if (positionsForComma.isEmpty() && positionsForPoint.size() > 1) //point is not the separator for decimal
        {
            //debug
            System.out.println("comma vuoto, 2 point");

            NumberFormat nf = NumberFormat.getInstance(Locale.ITALIAN);
            returnValue = nf.parse(number).doubleValue();

            return returnValue;
        }
        else if (positionsForPoint.isEmpty() && positionsForComma.size() > 1) //comma is not the separator for decimal
        {
            //debug
            System.out.println("point vuoto, 2 comma");


            NumberFormat nf = NumberFormat.getInstance(Locale.US);
            returnValue = nf.parse(number).doubleValue();

            return returnValue;
        }


        //if i have the position of 2 different separator
        if (positionsForComma.get(0) > positionsForPoint.get(0))
        {
            //debug
            System.out.println("comma più a sinistra");

            NumberFormat nf = NumberFormat.getInstance(Locale.ITALIAN);
            returnValue = nf.parse(number).doubleValue();

            return returnValue;
        }
        else if (positionsForComma.get(0) < positionsForPoint.get(0))
        {
            //debug
            System.out.println("comma più a destra");

            NumberFormat nf = NumberFormat.getInstance(Locale.US);
            returnValue = nf.parse(number).doubleValue();

            return returnValue;
        }


        throw new ParseException("Errore durante la lettura delle comma", 0);
    }




}
