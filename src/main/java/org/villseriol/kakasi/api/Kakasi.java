// This software is released into the Public Domain.  See copying.txt for details.
package org.villseriol.kakasi.api;

import java.io.Closeable;
import java.io.File;
import java.lang.ref.Cleaner;
import java.lang.ref.Cleaner.Cleanable;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.CoderResult;
import java.nio.charset.CodingErrorAction;

import org.villseriol.kakasi.internal.KakasiState;
import org.villseriol.kakasi.internal.NativeLoader;
import org.villseriol.kakasi.jni.SWIGTYPE_p_void;
import org.villseriol.kakasi.jni.kakasi;


/**
 * Create an instance of this class to access functions inside the kakasi C
 * library.
 */
public class Kakasi implements Closeable {
    private static final Charset EUC_JP = Charset.forName("EUC-JP");

    private static final ThreadLocal<CharsetEncoder> ENCODER = ThreadLocal.withInitial(() -> {
        return EUC_JP.newEncoder().onUnmappableCharacter(CodingErrorAction.REPLACE)
                .onMalformedInput(CodingErrorAction.REPLACE);
    });

    // The maximum number of bytes of an euc-jp encoded character
    private static final int MAX_BYTES_PER_CHARACTER = (int) Math.ceil(ENCODER.get().maxBytesPerChar());

    private static final Cleaner CLEANER = Cleaner.create();

    // Cleaner registration
    private final Cleanable cleanable;
    private final KakasiState state;

    static {
        NativeLoader.bootstrapLoaderLibrary();
        NativeLoader.bootstrapDataFiles();
    }

    /**
     * Create an instance and configure it with an empty config.
     */
    public Kakasi() {
        this(KakasiConstants.EMPTY_CONFIG);
    }


    /**
     * Create an instance and immediately configure it.
     *
     * @param config the config
     */
    public Kakasi(final KakasiConfig config) {
        super();

        File libraryFile = NativeLoader.loadNewKakasiLibrary();
        SWIGTYPE_p_void libraryHandle = kakasi.load_library(libraryFile.getAbsolutePath());

        this.state = new KakasiState(libraryHandle, libraryFile);

        this.cleanable = CLEANER.register(this, this.state);

        this.configure(config);
    }


    /**
     * Configure that kakasi shared library globally using the specified config.
     *
     * @param config the config
     * @return true if successful, false otherwise
     */
    public boolean configure(final KakasiConfig config) {
        if (state.isClosed()) {
            throw new KakasiRuntimeException("Kakasi instance has already been closed.");
        }

        // The first argument is skipped by kakasi, which expects the program
        // name there
        String[] arguments = config.getArguments();
        String[] argv = new String[arguments.length + 1];
        argv[0] = "kakasi";
        System.arraycopy(arguments, 0, argv, 1, arguments.length);

        SWIGTYPE_p_void handle = this.state.getHandle();

        int success = kakasi.kakasi_getopt_argv(handle, argv);

        return success == 0;
    }


    /**
     * Run kakasi on the provided string and return a converted string.
     *
     * @param input the string
     * @return the converted string
     */
    public String run(final CharSequence input) {
        if (state.isClosed()) {
            throw new KakasiRuntimeException("Kakasi instance has already been closed.");
        }

        // Worse case scenario buffer for input + null termination byte
        ByteBuffer bb = ByteBuffer.allocateDirect((input.length() + 1) * MAX_BYTES_PER_CHARACTER);
        encodeToEucJpFromUtf(input, bb);

        SWIGTYPE_p_void handle = this.state.getHandle();

        byte[] encodedOut = kakasi.kakasi_do_nio(handle, bb);

        return new String(encodedOut);
    }


    /**
     * Encode the provided string into a byte array using the EUC-JP encoding.
     *
     * @param input the string
     * @param buffer the buffer
     */
    private static void encodeToEucJpFromUtf(CharSequence input, ByteBuffer buffer) {
        CharsetEncoder encoder = ENCODER.get();
        encoder.reset();

        CharBuffer inBuffer = CharBuffer.wrap(input);

        CoderResult result = encoder.encode(inBuffer, buffer, true);

        if (result.isError()) {
            throw new KakasiRuntimeException("Kakasi failed to encode input.");
        }

        encoder.flush(buffer);
    }


    @Override
    public void close() {
        cleanable.clean();
    }
}
