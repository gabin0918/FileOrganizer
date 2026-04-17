package org.gabin0918.fileorganizer.core;

import javafx.scene.control.CheckBox;
import org.gabin0918.fileorganizer.model.Rule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;

public class FolderWatcher implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(FolderWatcher.class);

    private final Path folderToWatch;
    private final List<Rule> rules;
    private final FileSorter fileSorter;
    private final CheckBox othersCheckBox;

    // Initialize watcher with a target path, ruleset, and the sorter logic
    public FolderWatcher(Path folderToWatch, List<Rule> rules, FileSorter fileSorter, CheckBox othersCheckBox) {
        this.folderToWatch = folderToWatch;
        this.rules = rules;
        this.fileSorter = fileSorter;
        this.othersCheckBox = othersCheckBox;
    }

    @Override
    public void run() {
        // Create a watch service to monitor system file events
        try (WatchService watchService = FileSystems.getDefault().newWatchService()) {

            // Register target folder for file creation events
            folderToWatch.register(watchService, StandardWatchEventKinds.ENTRY_CREATE);
            logger.info("Monitoring active for: {}", folderToWatch);

            while (!Thread.currentThread().isInterrupted()) {
                WatchKey key;
                try {
                    // Wait for the next system event signal
                    key = watchService.take();
                } catch (InterruptedException e) {
                    logger.info("Watcher thread interrupted, shutting down gracefully.");
                    Thread.currentThread().interrupt();
                    return;
                }

                for (WatchEvent<?> event : key.pollEvents()) {
                    // Extract file name and resolve the full path
                    Path fileName = (Path) event.context();
                    Path filePath = folderToWatch.resolve(fileName);

                    // Small delay to ensure the OS has finished writing the file
                    Thread.sleep(300);

                    if (Files.exists(filePath)) {
                        logger.info("New file detected: {}", filePath);
                        fileSorter.sortFile(filePath, rules, othersCheckBox.isSelected());
                    }
                }

                // Reset key to continue receiving notifications
                boolean valid = key.reset();
                if (!valid) {
                    logger.warn("WatchKey is invalid, terminating watcher.");
                    break;
                }
            }
        } catch (IOException e) {
            logger.error("Critical I/O error in folder watcher: {}", e.getMessage());
        } catch (InterruptedException e) {
            logger.error("Watcher interrupted unexpectedly: {}", e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
}