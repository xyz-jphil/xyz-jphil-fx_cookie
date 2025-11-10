package xyz.jphil.fx_cookie;

import com.sun.webkit.network.CookieA;
import com.sun.webkit.network.CookieManager;
import com.sun.webkit.network.CookieStoreA;
import com.sun.webkit.network.ExtendedTimeA;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.net.CookieHandler;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import static java.nio.file.StandardOpenOption.*;
import java.util.ArrayList;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.json.JSONArray;
import xyz.jphil.patterns.lambda.L;
import static xyz.jphil.patterns.lambda.L.ifError;

/**
 *
 * @author Thinkpad
 */
public class JFxCookieStore {
    private static MethodHandle getter;
    static {
        try {
            //https://stackoverflow.com/questions/14385233/setting-a-cookie-using-javafxs-webengine-webview
            //--add-opens javafx.web/com.sun.webkit.network=ALL-UNNAMED
            Field storeF = CookieManager.class.getDeclaredField("store");
            storeF.setAccessible(true);
            getter = MethodHandles.lookup().unreflectGetter(storeF);
        } catch (Exception e) {
            System.out.println("missing --add-opens javafx.web/com.sun.webkit.network=ALL-UNNAMED");
            e.printStackTrace();
        }
    }
    
    public static CookieStoreA get(){
        try {
            return new CookieStoreA(getter.invoke(CookieHandler.getDefault()));
        } catch (Throwable e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public static void loadCookiesFromFirefoxCookiesJson(String jsonString){
        JSONArray jsonArray = new JSONArray(jsonString);
        //CookieA wd = new CookieA("wd","1280x720",9223372036854770000L,"facebook.com","/",new  ExtendedTimeA(1685970828877L),1685970838940L,false,false,true,false);
            
        var cs = JFxCookieStore.get();

        for (int i = 0; i < jsonArray.length(); i++) {
            var c = jsonArray.getJSONObject(i);
            var name= c.getString("name");
            var value= c.getString("value");
            var domain= c.getString("domain");
            var hostOnly= c.getBoolean("hostOnly");
            var path= c.getString("path");
            var secure= c.getBoolean("secure");
            var httpOnly= c.getBoolean("httpOnly");
            //var persistent= ifError(()->c.getBoolean("persistent"),false,L.D);
            var sameSite= ifError(()->c.getString("sameSite"),null,L.D); //no_restriction
            var session= ifError(()->c.getBoolean("session"),false,L.D);
            var firstPartyDomain= ifError(()->c.getString("firstPartyDomain"),null,L.D);
            var partitionKey= ifError(()->c.getString("partitionKey"),null,L.D);
            var storeId= ifError(()->c.getString("storeId"),null,L.D);
            var expirationDate= ifError(()->c.getLong("expirationDate"),0l,L.D);
            var maxAge= ifError(()->c.getLong("maxAge"),0l,L.D);
            
            long expiryTime = 0;
            boolean persistent;
            if (maxAge > 0L) {
                persistent = true;
                expiryTime = maxAge*1000L;
            } else if (expirationDate > 0) {
                persistent = true;
                expiryTime = expirationDate*1000L;
            } else {
                persistent = false;
                expiryTime = Long.MAX_VALUE;
            }
            // domain correction from .facebook.com to facebook.com
            if(domain.startsWith(".")){
                domain = domain.substring(1);
            }
            long jt = System.currentTimeMillis();
            CookieA ck = new CookieA(name,value,expiryTime,domain,path,
                    new ExtendedTimeA(jt),jt,persistent,hostOnly,secure,httpOnly);
            cs.put(ck);
            System.out.println("Loading firefox cookie: "+ck.getName()+" = "+ck.getValue());
        }
    }
    
    public static String exportToJsonString(){
        return exportToJsonString(e->true);
    }
    
    public static boolean exportToDirectory(Path p){
        var f = p.resolve("cookies.jfxwebkit.json");
        try {
            Files.writeString(f, exportToJsonString(),
                StandardCharsets.UTF_8,CREATE,WRITE,TRUNCATE_EXISTING);
             return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public static boolean importFromDirectory(Path p){
        boolean firefox = false;
        var f = p.resolve("cookies.jfxwebkit.json");
        if(!Files.exists(f)){
            System.out.println("cookies.jfxwebkit.json not found");
            f = p.resolve("cookies.firefox.json");
            if(!Files.exists(f)){
                System.out.println("cookies.firefox.json not found");
                return false;
            }else {
                System.out.println("Detected cookies.firefox.json");
            }
            firefox = true;
        }else {
            System.out.println("Detected cookies.jfxwebkit.json");
        }
        try {
            var json = Files.readString(f,StandardCharsets.UTF_8);
            if(firefox){
                System.out.println("Loading from Firefox");
                loadCookiesFromFirefoxCookiesJson(json);
                exportToDirectory(p.getParent());
                return true;
            }else {
                System.out.println("Loading from JFxWebkit saved cookies");
                importFromJsonString(json);
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public static String exportToJsonString(Predicate<CookieA> f){
        var exportList = new ArrayList<CookieA>();
        for (var bckt : get().buckets().entrySet() ) {
            var v = bckt.getValue();
            for (var e : v.entrySet()) {
                var ev = e.getValue();
                if(f.test(ev)){
                    exportList.add(ev);
                }
            }
        }
        return exportList.stream()
                .map(e->e.toJsonString())
                .collect(Collectors.joining(",\n","[\n","]"));
    }
    
    public static void importFromJsonString(String json){
        Pattern pattern = Pattern.compile("(\\{[^\\[\\]\\{\\}]*?\\})");
        Matcher matcher = pattern.matcher(json);
        var cs = JFxCookieStore.get();
        while(matcher.find()){
            var p = matcher.group(1);
            if(!p.isBlank()){
                var c = CookieA.fromJsonString(p);
                if(c!=null){
                    System.out.println("Loading webkit cookie : "+c.toJsonString());
                    cs.put(c);
                }
                else {
                    System.out.println("Cookie was null "+p);    
                }
            }
        }
        
    }
    
}
