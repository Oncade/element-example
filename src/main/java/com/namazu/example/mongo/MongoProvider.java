package com.namazu.example.mongo;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoIterable;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.inject.Provider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class MongoProvider implements Provider<MongoClient> {

    public static final String METADATA_COLLECTION = "oncade_metadata";

    private final Logger logger = LoggerFactory.getLogger(MongoProvider.class);

    private String mongoDbUri;

    private MongoClient client;
    private ConnectionString connectionString;
    private String databaseName;

    @Override
    public MongoClient get() {
        if (client == null) {
            synchronized (this) {
                if (client == null) {
                    initializeClient();
                }
            }
        }
        return client;
    }

    private void initializeClient() {
        connectionString = new ConnectionString(mongoDbUri);
        databaseName = connectionString.getDatabase();

        final var settings = MongoClientSettings.builder()
                .applyConnectionString(connectionString)
                .build();

        client = MongoClients.create(settings);
        
        ensureMetadataCollectionExists(client, connectionString);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                client.close();
            } catch (Exception e) {
                logger.error(e.getMessage());
            }
        }));

        logger.info("MongoProvider initialized successfully for Example Element");
        logger.info("Connected to MongoDB database: {}", databaseName);
        logger.info("Metadata collection '{}' is ready", METADATA_COLLECTION);
    }

    private void ensureMetadataCollectionExists(final MongoClient client, final ConnectionString connectionString) {
        final String dbName = connectionString.getDatabase();
        if (dbName == null || dbName.isBlank()) {
            throw new IllegalStateException("Mongo connection string must include a database name to create collections.");
        }

        final MongoDatabase database = client.getDatabase(dbName);
        final MongoIterable<String> collectionNames = database.listCollectionNames();
        for (final String existingName : collectionNames) {
            logger.debug("Found collection: {}", existingName);
            if (METADATA_COLLECTION.equals(existingName)) {
                logger.info("Metadata collection '{}' already exists", METADATA_COLLECTION);
                return;
            }
        }

        database.createCollection(METADATA_COLLECTION);
        logger.info("Created metadata collection '{}'", METADATA_COLLECTION);
    }

    @Inject
    public void setMongoDbUri(@Named("dev.getelements.elements.mongo.uri") final String mongoDbUri) {
        this.mongoDbUri = mongoDbUri;
    }

}