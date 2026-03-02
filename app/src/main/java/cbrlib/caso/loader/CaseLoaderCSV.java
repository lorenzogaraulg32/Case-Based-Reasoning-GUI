package cbrlib.caso.loader;

import cbrlib.caso.Case;
import cbrlib.logging.ErrorMsg;
import cbrlib.logging.Logger;
import cbrlib.packagedata.PackData;
import com.opencsv.CSVParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;

public class CaseLoaderCSV implements CaseLoader {

    //separetor for split
    public static final char CSV_SEPARETOR = ';';


    private final File DataFile;   //file with all Entities file
    private final ArrayList<ArrayList<String>> first2Line;

    public CaseLoaderCSV(File DataFile) throws FileNotFoundException
    {
        this.DataFile = DataFile;
        if ( (this.DataFile != null) && (this.DataFile.exists() )&& (this.DataFile.length() > 0))
        {
            if (DataFile.isDirectory())   //( (ConfigFolder instanceof File) || (!ConfigFolder.isDirectory()))
            {
                Logger.writeLogsWarn("CaseLoaderCSV", "il DataFile è una cartella");
                throw new IllegalArgumentException(ErrorMsg.ERRORE_FILE_NOT_FOUND+": directory");
            }
        }
        else
        {
            throw new FileNotFoundException(ErrorMsg.ERRORE_FILE_NOT_FOUND+"-csv");
        }
        
        this.first2Line = new ArrayList<>();
    }


    /* ************************************************
     *
     *  READ First TWO LINE FILE
     *
     ***************************************************/

    public ArrayList<ArrayList<String>> readHeaderANDFirstLineData() throws IOException
    {
        Reader reader = new BufferedReader(new FileReader(this.DataFile));

        //CSV parser
        CSVParser parser = new CSVParserBuilder()
                .withSeparator(CSV_SEPARETOR)
                .withIgnoreQuotations(true)
                .build();

        //CSV reader
        CSVReader csvReader = new CSVReaderBuilder(reader)
                .withSkipLines(0)
                .withCSVParser(parser)
                .build();

        String[] lineCSV;
        int cnt = 0;

        try {
            while( ( (lineCSV = csvReader.readNext()) != null ) && (cnt <= 2))
            {
                this.first2Line.add( new ArrayList<>( Arrays.asList(lineCSV) ) );
                cnt++;
            }

        }
        finally
        {
            csvReader.close();
        }

        return this.first2Line;
    }


    /* ************************************************
     *
     *  READ FILE
     *
     ***************************************************/

    public void loadFiles(PackData metadata) throws Exception
    {
        this.ReadCSVFile(this.DataFile,metadata);
    }

    /**
     * <p>legge il file CSV dato in input </p>
     * @param f CSV file con i record
     * @throws Exception t
     */
    private void ReadCSVFile(File f, PackData metadata) throws Exception
    {
        Reader reader = new BufferedReader(new FileReader(f));

        //CSV parser
        CSVParser parser = new CSVParserBuilder()
                .withSeparator(CSV_SEPARETOR)
                .withIgnoreQuotations(true)
                .build();

        //CSV reader
        CSVReader csvReader = new CSVReaderBuilder(reader)
                .withSkipLines(1)
                .withCSVParser(parser)
                .build();

        String[] lineCSV;
        //LOG
        System.out.println("--------------------------");
        System.out.println("analisi file: "+f.getName());

        //! LEGGE IL FILE E CREA I CASI!
        try {
            while( (lineCSV = csvReader.readNext()) != null)
            {
                metadata.addCase(this.newCase(lineCSV,metadata));
            }
        }
        finally
        {
            csvReader.close();
        }

    }

    /**
     * <p>From array of string convert to CBRRecordDB</p>
     * @param FeatureValue linea del file CSV
     * @return CBRRecordDB
     * @throws Exception t
     */
    private Case newCase(String[] FeatureValue, PackData metadata) throws Exception
    {
        //System.out.println(Arrays.asList(lineCSV).toString());
        //System.out.println(Arrays.asList(lineCSV).get(1).isBlank()+" "+Arrays.asList(lineCSV).get(1).isEmpty());

        //System.out.println(Integer.toString(lineCSV.length) +" "+this.headerCSV.size());

        Case tmp = new Case();

        for (int i = 0; i < FeatureValue.length; i++)
        {
            String namePrt = this.first2Line.get(0).get(i);

            tmp.addFeature(namePrt, metadata.newFeature(namePrt, FeatureValue[i]));
        }

        return tmp;
    }




}
