package testprogettazione;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

public class ArrayListTest {

    @Test
    public void testPassAndCheckArrayList()
    {
        ArrayList<String> tmp = new ArrayList<>();
        tmp.add("A");
        tmp.add("B");
        tmp.add("C");
        ArrayList<String> tmp2 = getArrayList(tmp);

        System.out.println("print tmp2: "+tmp2);
        System.out.println("print tmp: "+tmp);

    }


    public ArrayList<String> getArrayList(ArrayList<String> lista)
    {
        ArrayList<String> tmp = new ArrayList<>(lista);

        tmp.add("A");
        return tmp;


    }


    /* *******TEST Rimozione e reinserimento***********/
    @Test
    public void testRemoveAndInsert()
    {
        ArrayList<String> tmp = new ArrayList<>();
        tmp.add("A");
        tmp.add("B");
        tmp.add("C");
        tmp.add("D");
        tmp.add("E");
        tmp.add("F");


        //wrong
        /*
        for (int i = 0; i < tmp.size(); i++)
        {
            String pippo= tmp.remove(i);
            System.out.println(pippo);
            tmp.add(pippo);
        }*/

        //wrong and exception "ConcurrentModification"
        /*
        for (String pippo : tmp)
        {
            tmp.remove(pippo);
            System.out.println(pippo);
            tmp.add(pippo);
        }*/

        //good idea
        for (int i = 0; i < tmp.size(); i++)
        {
            String pippo= tmp.remove(i);
            System.out.println(pippo);
            tmp.add(i,pippo);
        }



    }


    @Test
    public void testFindStringOnObject()
    {
        ArrayList<Object> tmp = new ArrayList<>();
        tmp.add("A");
        tmp.add("B");
        tmp.add(25);
        tmp.add("D");
        tmp.add("E");
        tmp.add("F");

        int index = tmp.indexOf(25);

        System.out.println(index);

    }

    @Test
    public void testToCheckEquals()
    {
        String n1 = "ciao";
        String n2 = "ciao";
        String n3 = "pippo";

        Object o1 = (String) n1;
        Object o2 = (String) n2;
        Object o3 = (String) n3;

        System.out.println(o1.equals(o2));
        System.out.println(o1.equals(o3));
    }







}