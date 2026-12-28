package mst2.eu.cluster;
/* Stand-in: what the status page shows. */
public final class MenuBridge {
    public static String logs="";
    public static String logState(){return logs;} public static String logEntry(){return "start-12/143055";} public static void saveLogs(Runnable done){logs="saved";} public static void reconnect(){} public static void event(String t){if(t.indexOf("FAILED")>0||t.indexOf("MISSING")>0)System.out.println(t);} public static void failure(){failures++;} public static int failures; public static int failures(){return failures;} public static boolean killed(){return false;}
    public static EggShow egg(EggShow.Screen s){return null;}
    public static String[] status(){return new String[]{"status.protection","off","status.guidance","1287","status.track","Bohemian Rhapsody - Remastered 2011 / Queen","status.cover","shown","status.failures","0"};}
}
