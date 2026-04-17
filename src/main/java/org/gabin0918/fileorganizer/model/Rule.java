package org.gabin0918.fileorganizer.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Rule {
    private String extension;
    private String folderName;

    // Default constructor for Jackson deserialization
    public Rule() {}

    public Rule(String extension, String folderName) {
        this.extension = extension;
        this.folderName = folderName;
    }

    public String getExtension() {
        return extension;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public String getFolderName() {
        return folderName;
    }

    public void setFolderName(String folderName) {
        this.folderName = folderName;
    }
}