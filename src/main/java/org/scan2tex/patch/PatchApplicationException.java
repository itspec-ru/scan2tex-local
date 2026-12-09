package org.scan2tex.patch;

/**
 * Thrown when a patch file contains a malformed rule (empty match,
 * invalid regex, unknown flag).
 */
public class PatchApplicationException extends RuntimeException {

    public PatchApplicationException(String message) {
        super(message);
    }

    public PatchApplicationException(String message, Throwable cause) {
        super(message, cause);
    }
}