package com.sun.webkit.network;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import xyz.jphil.patterns.lambda.L;
import static xyz.jphil.patterns.lambda.L.ifError;

/**
 *
 * @author Thinkpad
 */
public class CookieStoreA {
    private final CookieStore c;

    public CookieStoreA(Object c) {
        this.c = (CookieStore)c;
    }
    
    private static MethodHandle getter;
    static {
        try {
            //--add-opens javafx.web/com.sun.webkit.network=ALL-UNNAMED
            Field bucketsF = CookieStore.class.getDeclaredField("buckets");
            bucketsF.setAccessible(true);
            getter = MethodHandles.lookup().unreflectGetter(bucketsF);
        } catch (Exception e) {
            System.out.println("missing --add-opens javafx.web/com.sun.webkit.network=ALL-UNNAMED");
            e.printStackTrace();
        }
    }
    
    public Map<String,Map<CookieA,CookieA>> buckets(){
        Object res = null;
        try {
            res = getter.invoke(c);
        } catch (Throwable e) {
            e.printStackTrace();
        }
        Map<String,Map<Cookie,Cookie>> m = (Map)res;
        Map<String,Map<CookieA,CookieA>> ma = new HashMap<>();
        
        for (Map.Entry<String, Map<Cookie, Cookie>> entry : m.entrySet()) {
            Map<Cookie, Cookie> m1 = entry.getValue();
            Map<CookieA, CookieA> m1a = new HashMap<>();
            
            for (Map.Entry<Cookie, Cookie> entry1 : m1.entrySet()) {
                m1a.put(new CookieA(entry1.getKey()), new CookieA(entry1.getValue()));
            }
            
            ma.put(entry.getKey(), m1a);
        }
        
        return ma;
    }

    public CookieA get(CookieA cookie) {
        return new CookieA(c.get(cookie.c));
    }

    public List<CookieA> get(String hostname, String path, boolean secureProtocol, boolean httpApi) {
        return c.get(hostname, path, secureProtocol, httpApi).stream()
                .map(e->new CookieA(e)).toList();
    }

    public void put(CookieA cookie) {
        c.put(cookie.c);
    }
    
}
