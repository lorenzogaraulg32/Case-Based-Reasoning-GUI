// package CBRlib.CBRreader;

// import org.junit.jupiter.api.Test;

// import static org.junit.jupiter.api.Assertions.*;

// import java.io.BufferedWriter;
// import java.io.File;
// import java.io.FileWriter;
// import java.io.IOException;

// import org.apache.commons.io.FileUtils;
// import org.junit.jupiter.api.AfterAll;


// public class CBRreaderTest {
    
//     // CONSTRUCTOR CBRelmtoStringConf
//     @Test void Constructor1createCBRReader() throws Exception 
//     {


//         CBReader elm = new CBReader("./TestReaderData");
//         assertNotNull(elm);

//         CBReader elm2 = new CBReader("./TestReaderData");
//         assertNotNull(elm2);

//     }


//     @Test void Constructor2CBRReaderLoad() throws Exception 
//     {
//         String path = "./TestReaderData";

//         CBReader elm = new CBReader(path);
//         assertNotNull(elm);
//         genCSV(path+"/csvdata/");

//         elm.loadCSVFiles();

//         elm.printAllDB(System.out);
//     }



//     //elimina tutti i file generati dai test
//     @AfterAll static void CleanTestData() throws Exception
//     {
//         File testdir = new File("./TestReaderData");
//         FileUtils.deleteQuietly(testdir);

//         if (testdir.exists()) {
//             throw new Exception("la cartella esiste ancora!!");
//         }

//     }

//     /******************************************
//      * 
//      *  UTILITY TEST
//      * 
//      *******************************************/


//      public static void genCSV(String path)
//     {
//         BufferedWriter bw = null;
//         File f = null;

//         //write file 1
//         f = new File(path+"prova.csv");
//         try {
//             bw = new BufferedWriter(new FileWriter(f));
//             bw.write("t1;t2;t3;t4;t5;t6;t7;t8;t9;t10;t11;t12;t13;t14");
//             bw.newLine();
//             bw.write("pippo1;;pippo3;pippo4;pippo5;pippo6;pippo7;;;;;;;");
//             bw.newLine();
//             bw.write("ciao1;ciao2;ciao3;ciao4;;ciao6;ciao7;;;;;;;");
//             bw.newLine();
//             bw.close();
//         } 
//         catch (IOException e) 
//         {
//             e.printStackTrace();
//         }


//         //write file 2
//         f = new File(path+"prova2.csv");
//         try {
//             bw = new BufferedWriter(new FileWriter(f));
//             bw.write("t1;t2;t3;t4;t5;t6;t7;t8;t9;t10;t11;t12;t13;t15");
//             bw.newLine();
//             bw.write("pippo1;;pippo3;pippo4;pippo5;pippo6;pippo7;;;;;;;");
//             bw.newLine();
//             bw.write("ciao1;ciao2;ciao3;ciao4;;ciao6;ciao7;;;;;;;");
//             bw.newLine();
//             bw.close();
//         } 
//         catch (IOException e) 
//         {
//             e.printStackTrace();
//         }


//         //write file 3
//         f = new File(path+"prova3.csv");
//         try {
//             bw = new BufferedWriter(new FileWriter(f));
//             bw.write("t1;t2;t3;t4;t5;t6;t7;t8;t9;t10;t11;t12;t13;t14");
//             bw.newLine();
//             bw.write("pippo1;;pippo3;pippo4;pippo5;pippo6;pippo7;;;;;;;");
//             bw.newLine();
//             bw.write("ciao1;ciao2;ciao3;ciao4;;ciao6;ciao7;;;;;;;");
//             bw.newLine();
//             bw.close();
//         } 
//         catch (IOException e) 
//         {
//             e.printStackTrace();
//         }


//         //write file 3
//         f = new File(path+"prova4.csv");
//         try {
//             bw = new BufferedWriter(new FileWriter(f));
//             bw.write("t1;t2;t3;t4;t5;t6;t7;t8;t10;t11;t12;t13;t15");
//             bw.newLine();
//             bw.write("pippo1;;pippo3;pippo4;pippo5;pippo6;pippo7;;;;;;");
//             bw.newLine();
//             bw.write("ciao3;ciao4;;ciao6;ciao7;;;;;;;");
//             bw.newLine();
//             bw.close();
//         } 
//         catch (IOException e) 
//         {
//             e.printStackTrace();
//         }





//     }



// }
