package com.namazu.example.mongo;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoIterable;
import jakarta.annotation.PostConstruct;
import jakarta.inject.Inject;
import jakarta.inject.Provider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.getelements.elements.sdk.mongo.MongoConfigurationService;
import dev.getelements.elements.sdk.annotation.ElementPublic;

@ElementPublic
public class MongoProvider implements Provider<MongoClient> {

    public static final String METADATA_COLLECTION = "oncade_metadata";

    private final Logger logger = LoggerFactory.getLogger(MongoProvider.class);

    private MongoConfigurationService mongoConfigurationService;

    private MongoClient client;
    private ConnectionString connectionString;
    private String databaseName;

    @PostConstruct
    public void init() {
        connectionString = new ConnectionString(mongoConfigurationService.getMongoConfiguration().connectionString());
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

    @Override
    public MongoClient get() {
        return client;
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
    public void setMongoConfigurationService(final MongoConfigurationService mongoConfigurationService) {
        this.mongoConfigurationService = mongoConfigurationService;
    }

}