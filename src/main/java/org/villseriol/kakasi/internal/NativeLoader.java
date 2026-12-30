// This software is released into the Public Domain.  See copying.txt for details.
package org.villseriol.kakasi.internal;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.villseriol.kakasi.jni.kakasi;


public final class NativeLoader {
    private static volatile boolean isLoaderLoaded = false;
    private static volatile boolean isDictionaryLoaded = false;

    private NativeLoader() {
        super();
    }


    /**
     * A helper method to return a file from resources. The resource is copied
     * to a temporary file using provided prefix and suffix. It is deleted on
     * exit.
     *
     * @param path the resource path
     * @param prefix the prefix of the temporary file
     * @param suffix the suffix of the temporary file
     * @return the file
     */
    private static File loadFromResources(String path, String prefix, String suffix) {
        try (InputStream in = NativeLoader.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new RuntimeException("Resource not found: " + path);
            }

            Path temp = Files.createTempFile(prefix, suffix);
            temp.toFile().deleteOnExit();

            Files.copy(in, temp, StandardCopyOption.REPLACE_EXISTING);

            return temp.toFile();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load native library", e);
        }
    }


    /**
     * A helper method to return the architecture name used in the native
     * resource directories. The JVM reports 64-bit x86 as either amd64 or
     * x86_64 depending on the platform.
     *
     * @return the architecture name
     */
    private static String getArchitecture() {
        String arch = System.getProperty("os.arch").toLowerCase();

        if (arch.equals("amd64") || arch.equals("x86_64")) {
            return "amd64";
        }

        if (arch.equals("aarch64") || arch.equals("arm64")) {
            return "arm64";
        }

        throw new UnsupportedOperationException("Unsupported architecture: " + arch);
    }


    /**
     * A helper method to return a native library from resources. Libraries are
     * stored in /native/{os}_{arch}/.
     *
     * @param name the library name without a file extension
     * @return the file
     */
    private static File loadNativeLibrary(String name) {
        String os = System.getProperty("os.name").toLowerCase();
        String directory;
        String extension;

        if (os.contains("win")) {
            directory = "windows";
            extension = ".dll";
        } else if (os.contains("linux")) {
            directory = "linux";
            extension = ".so";
        } else {
            throw new UnsupportedOperationException("Unsupported OS: " + os);
        }

        String resourcePath = "/native/" + directory + "_" + getArchitecture() + "/" + name + extension;

        return loadFromResources(resourcePath, name, extension);
    }


    public static File loadNewKakasiLibrary() {
        return loadNativeLibrary("libkakasi");
    }


    public static synchronized void bootstrapDataFiles() {
        if (isDictionaryLoaded) {
            return; // load only once
        }

        File kanwadict = loadFromResources("/data/kanwadict", "kanwadict", ".tmp");
        File itaijidict = loadFromResources("/data/itaijidict", "itaijidict", ".tmp");

        kakasi.set_kanwadict(kanwadict.getAbsolutePath());
        kakasi.set_itaijidict(itaijidict.getAbsolutePath());

        isDictionaryLoaded = true;
    }


    public static synchronized void bootstrapLoaderLibrary() {
        if (isLoaderLoaded) {
            return; // load only once
        }

        File library = loadNativeLibrary("libkakasi_jni");

        System.load(library.getAbsolutePath());

        isLoaderLoaded = true;
    }
}
