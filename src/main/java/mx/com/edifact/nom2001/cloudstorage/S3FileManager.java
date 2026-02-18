package mx.com.edifact.nom2001.cloudstorage;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.Properties;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import mx.com.edifact.nom2001.xml.util.StringUtils;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

/**
 *
 * @author rgarcia
 */
public class S3FileManager {

    private final S3Client s3Client;
    private final String bucketName;
    
    private S3FileManager() {
        Properties props = loadProperties();
        String endpoint = props.getProperty("aws.s3.endpoint");
        boolean pathStyle = Boolean.parseBoolean(props.getProperty("aws.s3.pathStyle", "false"));
        
        this.bucketName = props.getProperty("aws.s3.bucket");
        
        AwsBasicCredentials credentials = AwsBasicCredentials.create(
                props.getProperty("aws.access.key"),
                props.getProperty("aws.secret.key")
        );
        
        S3ClientBuilder builder = S3Client.builder()
                                          .region(Region.of(props.getProperty("aws.s3.region")))
                                          .credentialsProvider(StaticCredentialsProvider.create(credentials));
        
        if (StringUtils.isNotEmpty(endpoint)) {
            builder.endpointOverride(URI.create(endpoint))
                   .serviceConfiguration(S3Configuration.builder()
                                                        .pathStyleAccessEnabled(pathStyle) 
                                                        .chunkedEncodingEnabled(false) // S3 Ninja suele preferir esto en false
                                                        .build());
        }
        s3Client = builder.build();
    }
    
    private static class Holder {
        private static final S3FileManager INSTANCE = new S3FileManager();
    } 
    
    public static S3FileManager getInstance() {
        return Holder.INSTANCE;
    }
    
    // --- Operaciones ---
    public boolean fileExists(String remotePath) {
        try {
            s3Client.headObject(h -> h.bucket(bucketName).key(remotePath));
            return true;
        } catch (S3Exception e) {
            return false;
        }
    }
    
    public String downloadFileFromGZ(String remotePath) throws IOException {
        ResponseBytes<GetObjectResponse> response = s3Client.getObjectAsBytes(r -> 
            r.bucket(bucketName).key(remotePath)
        );

        byte[] data = response.asByteArray();
        if (remotePath.endsWith(".gz")) {
            data = decompressGzip(data);
        }

        return new String(data);
    }
    
    public byte[] downloadFile(String sRemotePath) throws IOException {
        ResponseBytes<GetObjectResponse> response = s3Client.getObjectAsBytes(r -> r.bucket(bucketName).key(sRemotePath));
        return response.asByteArray();
    }
    
    public void delete (String sPathS3) {
        DeleteObjectRequest objectToDelete = DeleteObjectRequest.builder()
                                                                .bucket(bucketName)
                                                                .key(sPathS3)
                                                                .build();
        
        s3Client.deleteObject(objectToDelete);
        
    }
    
    public void uploadFile(String remotePath, byte[] data) {
        InputStream is = new ByteArrayInputStream(data);
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(remotePath)
                .build();

        s3Client.putObject(request, RequestBody.fromInputStream(is, data.length));
    }

    public void uploadFile(String remotePath, String content, boolean compress) throws IOException {
        byte[] data = content.getBytes();
        if (compress) {
            data = compressGzip(data);
        }

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(remotePath)
                .build();

        s3Client.putObject(request, RequestBody.fromBytes(data));
    }
    
    // --- Utilidades internas ---
    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("aws_config.properties")) {
            if (is == null) throw new RuntimeException("No se encontró config.properties");
            props.load(is);
            return props;
        } catch (IOException ex) {
            throw new RuntimeException("Error cargando configuración", ex);
        }
    }
    
    private byte[] decompressGzip(byte[] data) throws IOException {
        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(data))) {
            return gis.readAllBytes();
        }
    }

    private byte[] compressGzip(byte[] data) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(bos)) {
            gos.write(data);
        }
        return bos.toByteArray();
    }
}
