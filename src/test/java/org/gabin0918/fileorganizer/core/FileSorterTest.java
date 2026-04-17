package org.gabin0918.fileorganizer.core;

import org.gabin0918.fileorganizer.model.Rule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileSorterTest {

    private FileSorter sorter;
    private List<Rule> rules;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        sorter = new FileSorter();
        rules = List.of(
                new Rule("jpg", "Images"),
                new Rule("txt", "Documents"),
                new Rule("gz", "Archives")
        );
    }

    @Test
    void shouldMoveFileToCorrectFolderBasedOnRules() throws IOException {
        Path testFile = tempDir.resolve("photo.jpg");
        Files.createFile(testFile);

        sorter.sortFile(testFile, rules, false);

        assertTrue(Files.exists(tempDir.resolve("Images/photo.jpg")), "File should be moved to 'Images' folder");
        assertFalse(Files.exists(testFile), "Original file should no longer exist in root");
        assertTrue(Files.isDirectory(tempDir.resolve("Images")), "Target directory should be created automatically");
    }

    @Test
    void shouldMatchExtensionCaseInsensitively() throws IOException {
        Path testFile = tempDir.resolve("PHOTO.JPG");
        Files.createFile(testFile);

        sorter.sortFile(testFile, rules, false);

        assertTrue(Files.exists(tempDir.resolve("Images/PHOTO.JPG")));
        assertFalse(Files.exists(testFile));
    }

    @Test
    void shouldUseFirstMatchingRuleWhenMultipleRulesShareExtension() throws IOException {
        List<Rule> duplicateRules = List.of(
                new Rule("txt", "TextA"),
                new Rule("txt", "TextB")
        );

        Path testFile = tempDir.resolve("notes.txt");
        Files.createFile(testFile);

        sorter.sortFile(testFile, duplicateRules, false);

        assertTrue(Files.exists(tempDir.resolve("TextA/notes.txt")), "First matching rule should win");
        assertFalse(Files.exists(tempDir.resolve("TextB/notes.txt")), "Later rules should not be used once a match is found");
    }

    @Test
    void shouldMoveToOthersWhenNoRuleMatchesAndOthersIsEnabled() throws IOException {
        Path testFile = tempDir.resolve("unknown.xyz");
        Files.createFile(testFile);

        sorter.sortFile(testFile, rules, true);

        assertTrue(Files.exists(tempDir.resolve("Others/unknown.xyz")));
        assertFalse(Files.exists(testFile));
        assertTrue(Files.isDirectory(tempDir.resolve("Others")));
    }

    @Test
    void shouldNotMoveFileWhenNoRuleMatchesAndOthersIsDisabled() throws IOException {
        Path testFile = tempDir.resolve("unknown.xyz");
        Files.createFile(testFile);

        sorter.sortFile(testFile, rules, false);

        assertTrue(Files.exists(testFile), "File should remain in original location");
        assertFalse(Files.exists(tempDir.resolve("Others/unknown.xyz")));
        assertFalse(Files.exists(tempDir.resolve("Others")), "Others folder should not be created when sorting is skipped");
    }

    @Test
    void shouldSkipDirectories() throws IOException {
        Path directory = tempDir.resolve("input-folder");
        Files.createDirectory(directory);

        sorter.sortFile(directory, rules, true);

        assertTrue(Files.exists(directory), "Directory should not be moved");
        assertFalse(Files.exists(tempDir.resolve("Others/input-folder")));
        assertFalse(Files.exists(tempDir.resolve("Images/input-folder")));
    }

    @Test
    void shouldHandleFilesWithMultipleDotsUsingLastExtension() throws IOException {
        Path testFile = tempDir.resolve("archive.tar.gz");
        Files.createFile(testFile);

        sorter.sortFile(testFile, rules, false);

        assertTrue(Files.exists(tempDir.resolve("Archives/archive.tar.gz")));
        assertFalse(Files.exists(testFile));
    }

    @Test
    void shouldMoveFilesWithoutExtensionToOthersWhenEnabled() throws IOException {
        Path testFile = tempDir.resolve("README");
        Files.createFile(testFile);

        sorter.sortFile(testFile, rules, true);

        assertTrue(Files.exists(tempDir.resolve("Others/README")));
        assertFalse(Files.exists(testFile));
    }

    @Test
    void shouldTreatTrailingDotAsNoExtension() throws IOException {
        Path testFile = tempDir.resolve("README.");
        Files.createFile(testFile);

        sorter.sortFile(testFile, rules, true);

        assertTrue(Files.exists(tempDir.resolve("Others/README.")));
        assertFalse(Files.exists(testFile));
    }

    @Test
    void shouldResolveNameCollisionByAddingCounter() throws IOException {
        Path targetDir = tempDir.resolve("Images");
        Files.createDirectories(targetDir);
        Files.createFile(targetDir.resolve("photo.jpg"));

        Path sourceFile = tempDir.resolve("photo.jpg");
        Files.createFile(sourceFile);

        sorter.sortFile(sourceFile, rules, false);

        assertTrue(Files.exists(targetDir.resolve("photo (1).jpg")), "File should be renamed to avoid collision");
        assertFalse(Files.exists(sourceFile));
    }
}