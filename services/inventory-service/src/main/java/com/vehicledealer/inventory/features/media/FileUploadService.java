package com.vehicledealer.inventory.features.media;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileUploadService {

    private final Tika tika = new Tika();

    public String uploadFile(MultipartFile file) {
        try {
            if (file.isEmpty()) {
                throw new IllegalArgumentException("File is empty");
            }

            String detectedType = detectMimeType(file.getInputStream());
            if (!isValidImage(detectedType)) {
                throw new SecurityException("Invalid file type: " + detectedType);
            }

            String extension = getExtension(detectedType);
            String secureName = UUID.randomUUID().toString() + "." + extension;

            return "https://s3.novamotors.com/uploads/" + secureName;

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file", e);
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
        switch (mimeType) {
            case "image/jpeg":
                return "jpg";
            case "image/png":
                return "png";
            case "image/webp":
                return "webp";
            default:
                return "bin";
        }
    }
}
