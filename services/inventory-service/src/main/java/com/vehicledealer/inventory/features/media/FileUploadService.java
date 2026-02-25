package com.vehicledealer.inventory.features.media;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
@Slf4j
public class FileUploadService {

    private final Tika tika = new Tika();
    private final S3Client s3Client;
    private final String bucket;

    public FileUploadService(S3Client s3Client, @Qualifier("s3Bucket") String bucket) {
        this.s3Client = s3Client;
        this.bucket = bucket;
    }

    public String uploadFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        try {
            String detectedType = detectMimeType(file.getInputStream());
            if (!isValidImage(detectedType)) {
                throw new SecurityException("Invalid file type: " + detectedType);
            }

            String extension = getExtension(detectedType);
            String key = "vehicles/" + UUID.randomUUID() + "." + extension;

            PutObjectRequest putRequest = PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(key)
                    .contentType(detectedType)
                    .contentLength(file.getSize())
                    .build();

            s3Client.putObject(putRequest, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));

            log.info("File uploaded to S3: bucket={}, key={}", bucket, key);
            return key;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to upload file", e);
        }
    }

    private String detectMimeType(InputStream stream) throws IOException {
        return tika.detect(stream);
    }

    private boolean isValidImage(String mimeType) {
        return mimeType.equals("image/jpeg") ||
                mimeType.equals("image/png") ||
                mimeType.equals("image/webp");
    }

    private String getExtension(String mimeType) {
        return switch (mimeType) {
            case "image/jpeg" -> "jpg";
            case "image/png" -> "png";
            case "image/webp" -> "webp";
            default -> "bin";
        };
    }
}
