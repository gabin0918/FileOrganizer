package org.gabin0918.fileorganizer.core;

import org.gabin0918.fileorganizer.model.Rule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

public class FileSorter {
    private static final Logger logger = LoggerFactory.getLogger(FileSorter.class);
    private static final String DEFAULT_FOLDER = "Others";

    public void sortFile(Path sourcePath, List<Rule> rules, boolean useOthersFolder) {
        // Skip processing if the path is a directory
        if (Files.isDirectory(sourcePath)) {
            return;
        }

        // Get the file name and identify the target folder based on extension
        String fileName = sourcePath.getFileName().toString();
        String extension = getFileExtension(fileName);

        // Find the first matching rule for the file extension
        Optional<String> targetFolder = rules.stream()
                .filter(rule -> rule.getExtension().equalsIgnoreCase(extension))
                .map(Rule::getFolderName)
                .findFirst();

        String targetDirectoryName;
        if (targetFolder.isPresent()) {
            targetDirectoryName = targetFolder.get();
        } else if (useOthersFolder) {
            targetDirectoryName = DEFAULT_FOLDER;
        } else {
            // If no rule found and "Others" is disabled, skip this file
            logger.debug("Skipping file (no rule and 'Others' disabled): {}", fileName);
            return;
        }

        try {
            // Take the parent directory and resolve the new target path
            Path targetDir = sourcePath.getParent().resolve(targetDirectoryName);
            ensureDirectoryExists(targetDir);

            // Handle potential name collisions and move the file
            Path targetPath = resolveUniquePath(targetDir, fileName);
            Files.move(sourcePath, targetPath, StandardCopyOption.ATOMIC_MOVE);

            logger.info("Successfully moved: {} to {}", fileName, targetPath);
        } catch (IOException e) {
            logger.error("Failed to move file {}: {}", fileName, e.getMessage());
        }
    }


    // Generate a new filename with a counter if the file already exists
    private Path resolveUniquePath(Path targetDir, String fileName) {
        Path targetPath = targetDir.resolve(fileName);
        int lastDotIndex = fileName.lastIndexOf('.');

        String baseName = (lastDotIndex == -1) ? fileName : fileName.substring(0, lastDotIndex);
        String extension = (lastDotIndex == -1) ? "" : fileName.substring(lastDotIndex);

        int counter = 1;
        while (Files.exists(targetPath)) {
            String newFileName = baseName + " (" + counter + ")" + extension;
            targetPath = targetDir.resolve(newFileName);
            counter++;
        }
        return targetPath;
    }

    // Check if the directory exists, if not create it
    private void ensureDirectoryExists(Path directory) throws IOException {
        if (Files.notExists(directory)) {
            Files.createDirectories(directory);
        }
    }

    private String getFileExtension(String fileName) {
        // Find the last dot in the string (extension indicator)
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(lastDotIndex + 1).toLowerCase();
    }
}