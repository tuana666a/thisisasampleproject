package vn.parkngo.cloud.backend.configs;

import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.io.IOException;

@Configuration
@Profile("!mock-firebase")
public class FirebaseConfiguration {
    @Bean
    public FirebaseApp firebaseApp() throws IOException {
        return FirebaseApp.initializeApp(); // default load from file specified in the env GOOGLE_APPLICATION_CREDENTIALS
    }

    @Bean
    public FirebaseMessaging firebaseMessaging(FirebaseApp firebaseApp) { // wait for firebase app initialized
        return FirebaseMessaging.getInstance();
    }
}
