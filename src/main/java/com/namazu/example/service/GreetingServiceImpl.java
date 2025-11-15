package com.namazu.example.service;

import com.mongodb.ConnectionString;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import dev.getelements.elements.sdk.model.user.User;
import dev.getelements.elements.sdk.service.user.UserService;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import static com.namazu.example.mongo.MongoProvider.METADATA_COLLECTION;

import java.util.Objects;
import java.util.Optional;
import org.bson.Document;

public class GreetingServiceImpl implements GreetingService {

    private static final ReplaceOptions UPSERT_OPTIONS = new ReplaceOptions().upsert(true);
    private static final String KEY_FIELD = "key";
    private static final String VALUE_FIELD = "value";

    private UserService userService;
    // private MongoCollection<Document> metadataCollection;

    public UserService getUserService() {
        return userService;
    }

    @Inject
    public void setUserService(final UserService userService) {
        this.userService = userService;
    }

    // @Inject
    // public void setMongoDependencies(final MongoClient mongoClient,
    //                                  @Named("dev.getelements.elements.mongo.uri") final String mongoUri) {
    //     Objects.requireNonNull(mongoClient, "Mongo client must not be null");
    //     Objects.requireNonNull(mongoUri, "Mongo URI must not be null");

    //     final ConnectionString connectionString = new ConnectionString(mongoUri);
    //     final String databaseName = connectionString.getDatabase();
    //     if (databaseName == null || databaseName.isBlank()) {
    //         throw new IllegalStateException("Mongo URI must include a database name.");
    //     }

    //     this.metadataCollection = mongoClient
    //             .getDatabase(databaseName)
    //             .getCollection(METADATA_COLLECTION);
    // }

    @Override
    public String getGreeting() {
        // Because we set the dev.getelements.elements.auth.enabled attribute to "true" in the HelloWorldApplication,
        // the UserService will be automatically injected with the current user. This will apply an authentication
        // filter to every request and every service that is used in this application.
        final User currentUser = userService.getCurrentUser();
        final boolean isLoggedIn = !User.Level.UNPRIVILEGED.equals(currentUser.getLevel());
        final String name = isLoggedIn ? currentUser.getName() : "Guest";

        return "Hello, " + name + "!";
    }

    @Override
    public Optional<Object> getMetadataValue(final String key) {
        return Optional.empty();
    }

    @Override
    public void putMetadataValue(final String key, final Object value) {
        
    }

    // @Override
    // public Optional<Object> getMetadataValue(final String key) {
    //     Objects.requireNonNull(key, "Metadata key must not be null");
    //     final Document result = metadataCollection.find(Filters.eq(KEY_FIELD, key)).first();
    //     return Optional.ofNullable(result).map(document -> document.get(VALUE_FIELD));
    // }

    // @Override
    // public void putMetadataValue(final String key, final Object value) {
    //     Objects.requireNonNull(key, "Metadata key must not be null");
    //     Objects.requireNonNull(value, "Metadata value must not be null");

    //     final Document document = new Document(KEY_FIELD, key).append(VALUE_FIELD, value);
    //     metadataCollection.replaceOne(Filters.eq(KEY_FIELD, key), document, UPSERT_OPTIONS);
    // }
}
