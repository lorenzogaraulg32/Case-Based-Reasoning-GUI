package cbrlib.logging_exception.logger;

public class LoggerV2 {

    public static LoggerV2 componentLog;

    public static LoggerV2 getPipeToLogger()
    {
        if (componentLog == null)
        {
            componentLog = new LoggerV2();
        }
        return componentLog;
    }








}
