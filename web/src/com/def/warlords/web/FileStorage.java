package com.def.warlords.web;

import org.teavm.jso.browser.Storage;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Base64;

final class FileStorage {

    private static final String KEY_PREFIX = "warlords:";

    static InputStream openFileInputStream(String fileName) throws IOException {
        final String encoded = getLocalStorage().getItem(KEY_PREFIX + fileName);
        if (encoded == null) {
            throw new FileNotFoundException(fileName);
        }
        try {
            return new ByteArrayInputStream(Base64.getDecoder().decode(encoded));
        } catch (IllegalArgumentException e) {
            throw new IOException("Corrupted saved file " + fileName, e);
        }
    }

    static OutputStream openFileOutputStream(String fileName) throws IOException {
        final Storage storage = getLocalStorage();
        return new ByteArrayOutputStream() {
            @Override
            public void close() throws IOException {
                try {
                    storage.setItem(KEY_PREFIX + fileName, Base64.getEncoder().encodeToString(toByteArray()));
                } catch (RuntimeException e) {
                    throw new IOException("Failed to write " + fileName, e);
                }
            }
        };
    }

    private static Storage getLocalStorage() throws IOException {
        final Storage storage;
        try {
            storage = Storage.getLocalStorage();
        } catch (RuntimeException e) {
            throw new IOException("localStorage is not available", e);
        }
        if (storage == null) {
            throw new IOException("localStorage is not available");
        }
        return storage;
    }

    private FileStorage() {
    }
}
