package cbrlib.logging_exception.logger;

import java.util.ArrayList;

public class Logger {

    //private final static ArrayList<String> generalLogs = new ArrayList<String>();

    //private final static ArrayList<String> logs = new ArrayList<String>();
    private final static ArrayList<String> logsWarning = new ArrayList<String>();
    private final static ArrayList<String> logsError = new ArrayList<String>();

    //level LOGS
    private final static String log = "LOGS";
    private final static String Warning = "WARNING";
    private final static String Error = "ERROR";


    public static void generalWriteLogs(String nomeClass, String status, String log) {
        //generalLogs.add("From: "+nomeClass+" STATUS: "+status+" MESSAGE: "+log);

        //System.out.println("From: " + nomeClass + " STATUS: " + status + " MESSAGE: " + log);
    }


    public static void WriteLogs(String nomeClass, String log) {
        generalWriteLogs(nomeClass, Logger.log, log);

        //logs.add("From: "+nomeClass+" STATUS: "+Logger.log+" MESSAGE: "+log);
    }


    public static void writeLogsWarn(String nomeClass, String log) {
        generalWriteLogs(nomeClass, Logger.Warning, log);
        logsWarning.add("From: " + nomeClass + " STATUS: " + Logger.Warning + " MESSAGE: " + log);
    }

    public static void writeLogsErr(String nomeClass, String log) {
        generalWriteLogs(nomeClass, Logger.Error, log);
        logsError.add("From: " + nomeClass + " STATUS: " + Logger.Error + " MESSAGE: " + log);
    }

    public static void clearWarnLogs() {
        logsWarning.clear();
    }


    public static ArrayList<String> getWarningLogs() {
        return logsWarning;
    }

    public static void clearErrLogs() {
        logsError.clear();
    }


    public static ArrayList<String> getErrLogs() {
        return logsError;
    }
}
