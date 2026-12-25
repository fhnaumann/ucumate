package io.github.fhnaumann.providers;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.ReplaceOptions;
import io.github.fhnaumann.configuration.CanonKey;
import io.github.fhnaumann.configuration.ValKey;
import io.github.fhnaumann.funcs.Canonicalizer;
import io.github.fhnaumann.funcs.PrinterService;
import io.github.fhnaumann.funcs.Validator;
import io.github.fhnaumann.funcs.ValidatorService;
import io.github.fhnaumann.funcs.printer.UCUMSyntaxPrinter;
import io.github.fhnaumann.model.UCUMDefinition;
import io.github.fhnaumann.model.UCUMExpression;
import io.github.fhnaumann.persistence.PersistenceProvider;
import io.github.fhnaumann.util.PreciseDecimal;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.ne;

/**
 * @author Felix Naumann
 */
public class MongoDBPersistenceProvider implements PersistenceProvider {

    private static final Logger logger = LoggerFactory.getLogger(MongoDBPersistenceProvider.class);

    private final MongoClient client;
    private final MongoCollection<Document> canonicalColl;
    private final MongoCollection<Document> validationColl;

    private static final PrinterService printer = new UCUMSyntaxPrinter();

    public MongoDBPersistenceProvider(MongoClient client, String dbName) {
        this.client = client;
        MongoDatabase db = client.getDatabase(dbName);
        this.canonicalColl = db.getCollection("ucumate_canonical");
        this.validationColl = db.getCollection("ucumate_validate");
        prepareCollection(canonicalColl, "unit_key");
        prepareCollection(validationColl, "key");
    }

    private static void prepareCollection(MongoCollection<Document> collection, String keyField) {
        if(collection.find(eq(keyField, StorageFormat.MARKER_KEY)).first() != null) {
            return;
        }
        if(collection.deleteMany(new Document()).getDeletedCount() > 0) {
            logger.warn("Deleted all documents in {} because they were stored by another ucumate version. They are calculated again when they are needed.", collection.getNamespace());
        }
        collection.insertOne(new Document(keyField, StorageFormat.MARKER_KEY));
    }

    @Override
    public void saveCanonical(CanonKey key, Canonicalizer.CanonicalStepResult value) {
        String keyString = key.toStorageKey();
        Document doc = new Document("unit_key", keyString)
                .append("magnitude", value.magnitude().toString())
                .append("cfPrefix", value.cfPrefix().toString())
                .append("term", printer.print(value.term()))
                .append("special", value.specialHandlingActive());

        if (value.specialHandlingActive()) {
            var func = value.specialFunction();
            doc.append("specialName", func.name())
                    .append("specialUnit", func.unit())
                    .append("specialValue", func.value().toString());
        }

        canonicalColl.replaceOne(eq("unit_key", keyString), doc, new ReplaceOptions().upsert(true));
    }


    @Override
    public Canonicalizer.CanonicalStepResult getCanonical(CanonKey key) {
        String keyString = key.toStorageKey();
        Document doc = canonicalColl.find(eq("unit_key", keyString)).first();
        if (doc == null) {
            return null;
        }
        PreciseDecimal magnitude = new PreciseDecimal(doc.getString("magnitude"));
        PreciseDecimal cfPrefix = new PreciseDecimal(doc.getString("cfPrefix"));
        UCUMExpression.Term term = Validator.parseCanonical(doc.getString("term"), key.version());
        boolean special = doc.getBoolean("special", false);
        UCUMDefinition.UCUMFunction func = null;

        if (special) {
            func = new UCUMDefinition.UCUMFunction(
                    doc.getString("specialName"),
                    new PreciseDecimal(doc.getString("specialValue")),
                    doc.getString("specialUnit")
            );
        }

        return new Canonicalizer.CanonicalStepResult(term, magnitude, cfPrefix, special, func);
    }

    @Override
    public Map<CanonKey, Canonicalizer.CanonicalStepResult> getAllCanonical() {
        Map<CanonKey, Canonicalizer.CanonicalStepResult> resultMap = new HashMap<>();

        for (Document doc : canonicalColl.find(ne("unit_key", StorageFormat.MARKER_KEY))) {
            String unitKey = doc.getString("unit_key");
            try {
                CanonKey canonKey = CanonKey.fromStorageKey(unitKey);
                String termStr = doc.getString("term");
                UCUMExpression.Term term = Validator.parseCanonical(termStr, canonKey.version());
                PreciseDecimal magnitude = new PreciseDecimal(doc.getString("magnitude"));
                PreciseDecimal cfPrefix = new PreciseDecimal(doc.getString("cfPrefix"));

                boolean special = doc.getBoolean("special", false);
                UCUMDefinition.UCUMFunction func = null;

                if(special) {
                    String name = doc.getString("specialName");
                    String unit = doc.getString("specialUnit");
                    String value = doc.getString("specialValue");
                    func = new UCUMDefinition.UCUMFunction(name, new PreciseDecimal(value), unit);
                }

                Canonicalizer.CanonicalStepResult result = new Canonicalizer.CanonicalStepResult(
                        term, magnitude, cfPrefix, special, func
                );

                resultMap.put(canonKey, result);
            } catch (RuntimeException e) {
                logger.warn("Skipping row with key={} because it can't be read: {}", unitKey, e.toString());
            }
        }

        return resultMap;
    }

    @Override
    public void saveValidated(ValKey key, ValidatorService.ValidationResult value) {
        Document doc = new Document("key", key.toStorageKey())
                .append("valid", value instanceof Validator.Success);
        validationColl.replaceOne(eq("key", key.toStorageKey()), doc, new ReplaceOptions().upsert(true));
    }

    @Override
    public ValidatorService.ValidationResult getValidated(ValKey key) {
        Document doc = validationColl.find(eq("key", key.toStorageKey())).first();
        if(doc == null) {
            return null;
        }

        boolean valid = doc.getBoolean("valid", false);
        if(valid) {
            return new ValidatorService.ComplexSuccess(Validator.parseByPassChecks(key.expression(), key.version()));
        } else {
            return new Validator.Failure();
        }
    }

    @Override
    public Map<ValKey, ValidatorService.ValidationResult> getAllValidated() {
        Map<ValKey, ValidatorService.ValidationResult> resultMap = new HashMap<>();

        for(Document doc : validationColl.find(ne("key", StorageFormat.MARKER_KEY))) {
            String key = doc.getString("key");
            try {
                ValKey valKey = ValKey.fromStorageKey(key);
                boolean valid = doc.getBoolean("valid", false);

                ValidatorService.ValidationResult result = valid
                        ? new ValidatorService.ComplexSuccess(Validator.parseByPassChecks(valKey.expression(), valKey.version()))
                        : new Validator.Failure();

                resultMap.put(valKey, result);
            } catch (RuntimeException e) {
                logger.warn("Skipping row with key={} because it can't be read: {}", key, e.toString());
            }
        }

        return resultMap;
    }

    @Override
    public Stream<Map.Entry<ValKey, ValidatorService.ValidationResult>> getAllValidatedLazy() {
        throw new UnsupportedOperationException("Lazy loading from MongoDB not yet supported.");
    }

    @Override
    public void close() {
        client.close();
    }
}
