package com.namazu.example.guice;

import com.google.inject.PrivateModule;
import com.mongodb.client.MongoClient;
import com.namazu.example.mongo.MongoProvider;
import com.namazu.example.service.GreetingService;
import com.namazu.example.service.GreetingServiceImpl;

public class MyGameModule extends PrivateModule {

    @Override
    protected void configure() {

        bind(GreetingService.class).to(GreetingServiceImpl.class);
        bind(MongoClient.class).toProvider(MongoProvider.class).asEagerSingleton();

        expose(GreetingService.class);
    }
}