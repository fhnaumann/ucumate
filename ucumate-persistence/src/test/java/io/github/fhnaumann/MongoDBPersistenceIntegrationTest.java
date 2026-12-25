package io.github.fhnaumann;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import io.github.fhnaumann.model.UcumVersion;
import io.github.fhnaumann.persistence.PersistenceRegistry;
import io.github.fhnaumann.providers.MongoDBPersistenceProvider;
import org.bson.Document;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.function.Consumer;

/**
 * @author Felix Naumann
 */
@Testcontainers
public class MongoDBPersistenceIntegrationTest extends DBPersistenceIntegrationTestBase {

    @Container
    static MongoDBContainer mongo = new MongoDBContainer("mongo:6.0");

    @Override
    protected void registerPersistenceProvider() {
        MongoClient client = MongoClients.create(mongo.getReplicaSetUrl());
        PersistenceRegistry.register("mongo", new MongoDBPersistenceProvider(client, "ucumate"));
    }

    @Override
    protected void clearDatabaseState() {
        withDatabase(db -> {
            db.getCollection("ucumate_canonical").drop();
            db.getCollection("ucumate_validate").drop();
        });
    }

    @Override
    protected void corruptStoredRows() {
        withDatabase(db -> {
            db.getCollection("ucumate_canonical").updateMany(new Document(), Updates.set("magnitude", "42"));
            db.getCollection("ucumate_validate").updateMany(new Document(), Updates.set("valid", false));
        });
    }

    @Override
    protected void removeStorageFormat() {
        withDatabase(db -> {
            db.getCollection("ucumate_canonical").deleteMany(Filters.regex("unit_key", "^::format="));
            db.getCollection("ucumate_validate").deleteMany(Filters.regex("key", "^::format="));
        });
    }

    private static void withDatabase(Consumer<MongoDatabase> consumer) {
        // the client of the provider is closed together with the provider
        try (MongoClient client = MongoClients.create(mongo.getReplicaSetUrl())) {
            consumer.accept(client.getDatabase("ucumate"));
        }
    }
}
