package com.sun.webkit.network;

import java.lang.reflect.Constructor;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.json.JSONObject;
import xyz.jphil.patterns.lambda.L;
import static xyz.jphil.patterns.lambda.L.ifError;

/**
 *
 * @author Thinkpad
 */
public class CookieA {
    final Cookie c;

    public CookieA(Cookie c) {
        this.c = c;
    }
    
    private static Constructor<Cookie> prvCstr;
    static {
        try {
            //--add-opens javafx.web/com.sun.webkit.network=ALL-UNNAMED
            prvCstr = Cookie.class.getDeclaredConstructor(
                String.class,String.class,long.class,String.class,String.class,
                    ExtendedTime.class,long.class,boolean.class,
                    boolean.class,boolean.class,boolean.class
            );
            prvCstr.setAccessible(true);
        } catch (Exception e) {
            System.out.println("missing --add-opens javafx.web/com.sun.webkit.network=ALL-UNNAMED");
            e.printStackTrace();
        }
    }
    
    public CookieA(String name, String value, long expiryTime, String domain,
            String path, ExtendedTimeA creationTime, long lastAccessTime,
            boolean persistent, boolean hostOnly, boolean secureOnly,
            boolean httpOnly){
        
        /*
        Cookie(String name, String value, long expiryTime, String domain,
            String path, ExtendedTime creationTime, long lastAccessTime,
            boolean persistent, boolean hostOnly, boolean secureOnly,
            boolean httpOnly)
        */
        this.c = ifError(()->prvCstr.newInstance(
                name,value,expiryTime,domain,
                path,creationTime.extendedTime,lastAccessTime,
                persistent,hostOnly,secureOnly,
                httpOnly),null,L.ERR);
    }

    public static CookieA parse(String setCookieString, ExtendedTime currentTime) {
        return new CookieA(Cookie.parse(setCookieString, currentTime));
    }

    public String getName() {
        return c.getName();
    }

    public String getValue() {
        return c.getValue();
    }

    public long getExpiryTime() {
        return c.getExpiryTime();
    }

    public String getDomain() {
        return c.getDomain();
    }

    public void setDomain(String domain) {
        c.setDomain(domain);
    }

    public String getPath() {
        return c.getPath();
    }

    public void setPath(String path) {
        c.setPath(path);
    }

    public ExtendedTimeA getCreationTime() {
        return new ExtendedTimeA(c.getCreationTime());
    }

    public void setCreationTime(ExtendedTimeA creationTime) {
        c.setCreationTime(creationTime.extendedTime);
    }

    public long getLastAccessTime() {
        return c.getLastAccessTime();
    }

    public void setLastAccessTime(long lastAccessTime) {
        c.setLastAccessTime(lastAccessTime);
    }

    public boolean getPersistent() {
        return c.getPersistent();
    }

    public boolean getHostOnly() {
        return c.getHostOnly();
    }

    public void setHostOnly(boolean hostOnly) {
        c.setHostOnly(hostOnly);
    }

    public boolean getSecureOnly() {
        return c.getSecureOnly();
    }

    public boolean getHttpOnly() {
        return c.getHttpOnly();
    }

    public boolean hasExpired() {
        return c.hasExpired();
    }

    public boolean equals(Object obj) {
        return c.equals(obj);
    }

    public int hashCode() {
        return c.hashCode();
    }

    public String toString() {
        return c.toString();
    }

    public static boolean domainMatches(String domain, String cookieDomain) {
        return Cookie.domainMatches(domain, cookieDomain);
    }

    public static String defaultPath(URI uri) {
        return Cookie.defaultPath(uri);
    }

    public static boolean pathMatches(String path, String cookiePath) {
        return Cookie.pathMatches(path, cookiePath);
    }
    
    public final String toJsonString(){
        Map<String, Object> json = new HashMap<>();
        json.put("name", getName());
        json.put("value", getValue());
        json.put("expiryTime", getExpiryTime());
        json.put("domain", getDomain());
        json.put("path", getPath());
        json.put("creationTime", getCreationTime().asLongTimestamp());
        json.put("lastAccessTime", getLastAccessTime());
        json.put("persistent", getPersistent());
        json.put("hostOnly", getHostOnly());
        json.put("secureOnly", getSecureOnly());
        json.put("httpOnly", getHttpOnly());
        
        return json.entrySet().stream()
                .map(e -> "\"" + e.getKey() + "\":" + formatValue(e.getValue()))
                .collect(Collectors.joining(",", "{", "}"));
    }
    
    private static String formatValue(Object v) {
        if(v==null)return "";
        if (v instanceof String) {
            return "\"" + v + "\"";
        } else {
            return v.toString();
        }
    }
    
    public final static CookieA fromJsonString(String jsonString){
        var json = new JSONObject(jsonString);
        CookieA cookie = new CookieA(
            json.getString("name"),
            json.getString("value"),
            json.getLong("expiryTime"),
            json.getString("domain"),
            json.getString("path"),
            new ExtendedTimeA(json.getLong("creationTime")),
            json.getLong("lastAccessTime"),
            json.getBoolean("persistent"),
            json.getBoolean("hostOnly"),
            json.getBoolean("secureOnly"),
            json.getBoolean("httpOnly")
        );
        
        return cookie;
    }
    
    private final static CookieA fromJsonString1(String jsonString){
        Map<String, Object> json = new HashMap<>();
        Pattern pattern = Pattern.compile("\"([\\p{L}\\p{N}_-]+)\"\\s*:\\s*\"?(.*?)\"?\\s*,?");
        Matcher matcher = pattern.matcher(jsonString);
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = matcher.group(2);
            json.put(key, value);
        }

        CookieA cookie = new CookieA(
                (String) json.get("name"),
                (String) json.get("value"),
                (long) Long.parseLong((String) json.get("expiryTime")),
                (String) json.get("domain"),
                (String) json.get("path"),
                new ExtendedTimeA(Long.parseLong((String) json.get("creationTime"))),
                (long) Double.parseDouble((String) json.get("lastAccessTime")),
                (boolean) json.get("persistent").equals("true"),
                (boolean) json.get("hostOnly").equals("true"),
                (boolean) json.get("secureOnly").equals("true"),
                (boolean) json.get("httpOnly").equals("true")
        );
        
        return cookie;
    }
    
}
