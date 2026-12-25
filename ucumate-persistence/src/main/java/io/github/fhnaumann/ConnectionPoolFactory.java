package io.github.fhnaumann;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionPoolFactory {

    private static final Map<String, HikariDataSource> pools = new ConcurrentHashMap<>();

    private ConnectionPoolFactory() {
    }

    /**
     * @return The pool for this URL and user. It is shared by all callers until it is closed, i.e. with {@link #shutdownAll()}.
     */
    public static synchronized HikariDataSource getOrCreate(String jdbcUrl, String username, String password) {
        String key = jdbcUrl + "|" + username;
        HikariDataSource existing = pools.get(key);

        if (existing != null) {
            if (existing.isClosed()) {
                pools.remove(key);
                existing.close();
            } else {
                return existing;
            }
        }

        HikariDataSource newDs = create(jdbcUrl, username, password);
        pools.put(key, newDs);
        return newDs;
    }

    /**
     * @return A new pool that is not shared. The caller has to close it.
     */
    public static HikariDataSource create(String jdbcUrl, String username, String password) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(username);
        config.setPassword(password);

        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setIdleTimeout(30000);
        config.setConnectionTimeout(10000);
        config.setPoolName("UCUMatePool-" + (jdbcUrl + "|" + username).hashCode());

        return new HikariDataSource(config);
    }

    /**
     * Closes all pools from {@link #getOrCreate(String, String, String)}.
     */
    public static void shutdownAll() {
        pools.values().forEach(HikariDataSource::close);
    }
}
