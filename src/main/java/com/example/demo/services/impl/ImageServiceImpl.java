package com.example.demo.services.impl;

import com.example.demo.services.ImageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

@Service
public class ImageServiceImpl implements ImageService {
    private static final Path CROPPED_DIR = Path.of("public", "images", "cards_cropped");
    private final RestClient client;

    public ImageServiceImpl(RestClient.Builder builder) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(10));
        factory.setReadTimeout(Duration.ofSeconds(10));
        client = builder.requestFactory(factory)
                .baseUrl("https://images.ygoprodeck.com/images/cards_cropped")
                .build();
    }

    @Override
    public void ensureCroppedCardImage(int cardId) {
        Path image = CROPPED_DIR.resolve(cardId + ".jpg");
        if (Files.isRegularFile(image)) {
            return;
        }

        try {
            byte[] data = client.get().uri("/{id}.jpg", cardId).retrieve().body(byte[].class);
            if (data == null || data.length < 3 || data[0] != (byte) 0xff || data[1] != (byte) 0xd8) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid cover image received.");
            }

            Files.createDirectories(CROPPED_DIR);
            Path temp = Files.createTempFile(CROPPED_DIR, "cover-", ".tmp");
            try {
                Files.write(temp, data);
                Files.move(temp, image, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } finally {
                Files.deleteIfExists(temp);
            }
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not download the cover image.", e);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save the cover image.", e);
        }
    }
}
