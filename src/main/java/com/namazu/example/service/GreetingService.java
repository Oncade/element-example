package com.namazu.example.service;

import dev.getelements.elements.sdk.annotation.ElementServiceExport;
import java.util.Optional;

@ElementServiceExport
public interface GreetingService {

    /**
     * Attempts to fetch the current user for the session header and return an appropriate greeting
     * @return The greeting based on if a logged-in user is found
     */
    String getGreeting();

    /**
     * Retrieves the stored metadata value for the provided key.
     *
     * @param key the metadata key to look up
     * @return the stored value if present
     */
    Optional<Object> getMetadataValue(String key);

    /**
     * Stores or updates the metadata value for the provided key.
     *
     * @param key   the metadata key to store
     * @param value the value to associate with the key
     */
    void putMetadataValue(String key, Object value);
}
