package cbrlib.logging_exception.logger;

public class Logger {
    
    //private final static ArrayList<String> generalLogs = new ArrayList<String>();

    //private final static ArrayList<String> logs = new ArrayList<String>();
    //private final static ArrayList<String> logsWarning = new ArrayList<String>();
    //private final static ArrayList<String> logsError = new ArrayList<String>();


    public static void generalWriteLogs(String nomeClass,String status, String log)
    {
        //generalLogs.add("From: "+nomeClass+" STATUS: "+status+" MESSAGE: "+log);

        System.out.println("From: "+nomeClass+" STATUS: "+status+" MESSAGE: "+log);
    }


    public static void WriteLogs(String nomeClass, String log)
    {
        generalWriteLogs(nomeClass, Level.INFO.label, log);

        //logs.add("From: "+nomeClass+" STATUS: "+Logger.log+" MESSAGE: "+log);
    }


    public static void writeLogsWarn(String nomeClass, String log)
    {
        generalWriteLogs(nomeClass,Level.WARN.label,log);
        //logsWarning.add("From: "+nomeClass+" STATUS: "+Logger.Warning+" MESSAGE: "+log);

    }

    public static void writeLogsErr(String nomeClass, String log)
    {
        generalWriteLogs(nomeClass,Level.ERROR.label,log);
        //logsError.add("From: "+nomeClass+" STATUS: "+Logger.Error+" MESSAGE: "+log);
    }


}
