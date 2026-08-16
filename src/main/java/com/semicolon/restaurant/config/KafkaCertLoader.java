
package com.semicolon.restaurant.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

@Component
public class KafkaCertLoader {

    @Value("${TRUSTSTORE_B64:}")
    private String truststoreB64;

    @Value("${KEYSTORE_B64:}")
    private String keystoreB64;

    @PostConstruct
    public void loadCerts() throws Exception {
        if (truststoreB64.isBlank() || keystoreB64.isBlank()) {
            System.out.println("Kafka cert env vars not set — skipping cert setup (local/dev mode).");
            return;
        }

        Path certDir = Path.of("/tmp/kafka-certs");
        Files.createDirectories(certDir);

        writeDecoded(truststoreB64, certDir.resolve("truststore.jks"));
        writeDecoded(keystoreB64, certDir.resolve("client.p12"));
    }

    private void writeDecoded(String base64Value, Path outputPath) throws Exception {
        byte[] decoded = Base64.getDecoder().decode(base64Value);
        try (FileOutputStream fos = new FileOutputStream(outputPath.toFile())) {
            fos.write(decoded);
        }
    }
}