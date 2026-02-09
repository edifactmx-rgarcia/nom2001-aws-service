
package mx.com.edifact.nom2001.cache;

import java.util.concurrent.ConcurrentHashMap;
import mx.com.edifact.nom2001.entity.Emisor;

/**
 *
 * @author rgarcia
 */
public class EmisorCache {

    private static final long TTL_MS = 15 * 60 * 1000; // 5 minutos

    private static final ConcurrentHashMap<String, CacheEntry> CACHE = new ConcurrentHashMap<>();

    public static Emisor get(String rfc) {
        CacheEntry entry = CACHE.get(rfc);
        if (entry == null) return null;

        if (System.currentTimeMillis() - entry.timestamp > TTL_MS) {
            CACHE.remove(rfc);
            return null;
        }
        return entry.emisor;
    }

    public static void put(String rfc, Emisor emisor) {
        CACHE.put(rfc, new CacheEntry(emisor));
    }

    private static class CacheEntry {
        final Emisor emisor;
        final long timestamp;

        CacheEntry(Emisor emisor) {
            this.emisor = emisor;
            this.timestamp = System.currentTimeMillis();
        }
    }
}
