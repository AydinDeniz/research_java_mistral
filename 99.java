99.
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import redis.clients.jedis.Jedis;

interface CacheBackend {
    void put(String key, String value, long expirationTime);
    String get(String key);
    void remove(String key);
    boolean contains(String key);
}

class InMemoryCache implements CacheBackend {
    private final ConcurrentHashMap<String, CacheEntry> cache = new ConcurrentHashMap<>();

    @Override
    public void put(String key, String value, long expirationTime) {
        cache.put(key, new CacheEntry(value, expirationTime));
    }

    @Override
    public String get(String key) {
        CacheEntry entry = cache.get(key);
        if (entry != null && entry.isExpired()) {
            cache.remove(key);
            return null;
        }
        return entry != null ? entry.value : null;
    }

    @Override
    public void remove(String key) {
        cache.remove(key);
    }

    @Override
    public boolean contains(String key) {
        return cache.containsKey(key);
    }
}

class RedisCache implements CacheBackend {
    private final Jedis jedis;

    public RedisCache(String host, int port) {
        this.jedis = new Jedis(host, port);
    }

    @Override
    public void put(String key, String value, long expirationTime) {
        jedis.setex(key, (int) expirationTime, value);
    }

    @Override
    public String get(String key) {
        return jedis.get(key);
    }

    @Override
    public void remove(String key) {
        jedis.del(key);
    }

    @Override
    public boolean contains(String key) {
        return jedis.exists(key);
    }
}

class FileCache implements CacheBackend {
    private final String cacheDir;

    public FileCache(String cacheDir) {
        this.cacheDir = cacheDir;
    }

    @Override
    public void put(String key, String value, long expirationTime) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(cacheDir + "/" + key))) {
            writer.write(value);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public String get(String key) {
        try (BufferedReader reader = new BufferedReader(new FileReader(cacheDir + "/" + key))) {
            return reader.readLine();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public void remove(String key) {
        new File(cacheDir + "/" + key).delete();
    }

    @Override
    public boolean contains(String key) {
        return new File(cacheDir + "/" + key).exists();
    }
}

class CacheEntry {
    String value;
    long expirationTime;

    public CacheEntry(String value, long expirationTime) {
        this.value = value;
        this.expirationTime = System.currentTimeMillis() + expirationTime;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > expirationTime;
    }
}

class Cache {
    private final CacheBackend backend;
    private long hitCount = 0;
    private long missCount = 0;

    public Cache(CacheBackend backend) {
        this.backend = backend;
    }

    public void put(String key, String value, long expirationTime) {
        backend.put(key, value, expirationTime);
    }

    public String get(String key) {
        String value = backend.get(key);
        if (value != null) {
            hitCount++;
        } else {
            missCount++;
        }
        return value;
    }

    public void remove(String key) {
        backend.remove(key);
    }

    public boolean contains(String key) {
        return backend.contains(key);
    }

    public double hitRatio() {
        return (double) hitCount / (hitCount + missCount);
    }

    public double missRatio() {
        return (double) missCount / (hitCount + missCount);
    }
}

public class CacheLibrary {
    public static void main(String[] args) {
        Cache inMemoryCache = new Cache(new InMemoryCache());
        inMemoryCache.put("key1", "value1", 10000);
        System.out.println(inMemoryCache.get("key1"));
        System.out.println("Hit Ratio: " + inMemoryCache.hitRatio());
        System.out.println("Miss Ratio: " + inMemoryCache.missRatio());

        Cache redisCache = new Cache(new RedisCache("localhost", 6379));
        redisCache.put("key2", "value2", 10000);
        System.out.println(redisCache.get("key2"));
        System.out.println("Hit Ratio: " + redisCache.hitRatio());
        System.out.println("Miss Ratio: " + redisCache.missRatio());

        Cache fileCache = new Cache(new FileCache("/path/to/cache"));
        fileCache.put("key3", "value3", 10000);
        System.out.println(fileCache.get("key3"));
        System.out.println("Hit Ratio: " + fileCache.hitRatio());
        System.out.println("Miss Ratio: " + fileCache.missRatio());
    }
}