package org.hareshkumar.SpringBlog.services;

import java.io.IOException;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
@Profile("prod")
public class StorageService {

    private final S3Client s3Client;

    @Value("${storage.s3.bucket}")
    private String bucket;

    @Value("${storage.s3.public-url}")
    private String publicUrl;

    public StorageService(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    public String uploadAvatar(MultipartFile file, Long accountId) throws IOException {
        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "avatar.png";
        String extension = originalName.contains(".")
                ? originalName.substring(originalName.lastIndexOf("."))
                : ".png";
        String key = "profiles/" + accountId + "_" + UUID.randomUUID() + extension;

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType(file.getContentType())
                .build();

        s3Client.putObject(request, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
        
        // Returns full public URL: https://<ref>.supabase.co/storage/v1/object/public/<bucket>/<key>
        //return publicUrl + "/" + bucket + "/" + key;

        String cleanPublicUrl = publicUrl.replaceAll("/+$", "");
        
        return cleanPublicUrl + "/" + bucket + "/" + key;
        
    }
}