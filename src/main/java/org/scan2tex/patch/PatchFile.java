package org.scan2tex.patch;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.ArrayList;
import java.util.List;

/**
 * Root of {@code patches.yaml} / {@code patches.json}: an ordered list of
 * rules applied to the IR by {@link PatchEngine} on every run, so recurring
 * OCR errors are fixed automatically at regeneration time.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PatchFile {

    private int patchVersion = 1;
    private List<PatchRule> rules = new ArrayList<>();

    public PatchFile() {
    }

    public PatchFile(List<PatchRule> rules) {
        this.rules = rules;
    }

    public int getPatchVersion() { return patchVersion; }
    public void setPatchVersion(int patchVersion) { this.patchVersion = patchVersion; }

    public List<PatchRule> getRules() { return rules; }
    public void setRules(List<PatchRule> rules) { this.rules = rules; }
}