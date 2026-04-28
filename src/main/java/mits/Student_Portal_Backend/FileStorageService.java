package mits.Student_Portal_Backend;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${file.upload.dir:uploads}")
    private String uploadDir;

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    private static final String[] ALLOWED_EXTENSIONS = {"pdf", "doc", "docx", "xls", "xlsx", "txt", "pptx", "jpg", "png", "jpeg"};

    /**
     * Store file and return the file path
     */
    public String storeFile(MultipartFile file, Long projectId) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        // Validate file size
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds maximum allowed size of 10MB");
        }

        // Validate file type
        String fileName = file.getOriginalFilename();
        String fileExtension = getFileExtension(fileName);
        if (!isAllowedFileType(fileExtension)) {
            throw new IllegalArgumentException("File type '" + fileExtension + "' is not allowed");
        }

        // Create directory structure
        Path uploadPath = Paths.get(uploadDir, "project-" + projectId);
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new IOException("Could not create upload directory", e);
        }

        // Generate unique filename
        String uniqueFileName = generateUniqueFileName(fileName);
        Path filePath = uploadPath.resolve(uniqueFileName);

        try {
            // Store the file
            Files.write(filePath, file.getBytes());
            // Return relative path for storage in database
            return "project-" + projectId + "/" + uniqueFileName;
        } catch (IOException e) {
            throw new IOException("Failed to store file: " + fileName, e);
        }
    }

    /**
     * Delete a file
     */
    public void deleteFile(String filePath) throws IOException {
        if (filePath == null || filePath.isEmpty()) {
            return;
        }

        Path path = Paths.get(uploadDir, filePath);
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            throw new IOException("Failed to delete file: " + filePath, e);
        }
    }

    /**
     * Get file extension
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(lastDot + 1).toLowerCase() : "";
    }

    /**
     * Check if file type is allowed
     */
    private boolean isAllowedFileType(String extension) {
        for (String allowed : ALLOWED_EXTENSIONS) {
            if (allowed.equalsIgnoreCase(extension)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Generate unique filename with timestamp
     */
    private String generateUniqueFileName(String originalFileName) {
        String fileNameWithoutExtension = originalFileName.substring(0, originalFileName.lastIndexOf('.'));
        String extension = getFileExtension(originalFileName);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        return fileNameWithoutExtension + "_" + timestamp + "_" + uuid + "." + extension;
    }

    /**
     * Get human-readable file size
     */
    public String getFormattedFileSize(Long sizeInBytes) {
        if (sizeInBytes <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB"};
        int unitIndex = (int) (Math.log10(sizeInBytes) / Math.log10(1024));
        double displaySize = sizeInBytes / Math.pow(1024, unitIndex);
        return String.format("%.2f %s", displaySize, units[unitIndex]);
    }
}
