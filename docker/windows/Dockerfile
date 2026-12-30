# Cross-compiles libkakasi.dll and libkakasi_jni.dll for 64-bit Windows and exports
# only those. The build context is the repository root, which provides
# kakasi_wrap.c. From there:
#
#   docker build --platform linux/amd64 --file docker/windows/Dockerfile \
#       --build-arg WINDOWS_ARCH=amd64 \
#       --output src/main/resources/native/windows_amd64 .
#
# For ARM, use arm64 and windows_arm64 instead. The platform stays linux/amd64: it is
# where the compiler runs, not what it builds for.
ARG WINDOWS_ARCH=amd64

# Ubuntu 24.04 rather than 22.04, because kakasi needs GCC 12 or newer (see below)
# and 22.04 only has a MinGW build of GCC 10.
FROM ubuntu:24.04 AS base

# set -e stops each block at the first command that fails.
RUN <<EOF
set -e
apt-get update
apt-get install --yes --no-install-recommends ca-certificates gcc libc6-dev make wget xz-utils
rm -rf /var/lib/apt/lists/*
EOF

WORKDIR /build

FROM base AS mingw-amd64

ENV TARGET=x86_64-w64-mingw32

RUN <<EOF
set -e
apt-get update
apt-get install --yes --no-install-recommends gcc-mingw-w64-x86-64-win32
rm -rf /var/lib/apt/lists/*
EOF

# Ubuntu has no MinGW GCC for ARM, so this uses llvm-mingw. It is Clang behind the
# usual MinGW command names.
FROM base AS mingw-arm64

ENV TARGET=aarch64-w64-mingw32
ENV PATH="/opt/llvm-mingw/bin:${PATH}"

ARG LLVM_MINGW_VERSION=20261215
ARG LLVM_MINGW_SHA256=7f4e94c4c3a22644d55d161c15c3c0cb4aae2373a83af87e460bb8c0af7058be

RUN <<EOF
set -e
NAME="llvm-mingw-${LLVM_MINGW_VERSION}-ucrt-ubuntu-22.04-x86_64"
wget "https://github.com/mstorsjo/llvm-mingw/releases/download/${LLVM_MINGW_VERSION}/${NAME}.tar.xz"
echo "${LLVM_MINGW_SHA256}  ${NAME}.tar.xz" | sha256sum --check
mkdir /opt/llvm-mingw
tar -xf "${NAME}.tar.xz" --strip-components=1 --directory /opt/llvm-mingw
rm "${NAME}.tar.xz"
EOF

FROM mingw-${WINDOWS_ARCH} AS mingw

# Windows has no iconv of its own. Only the static library is built, so that it ends
# up inside libkakasi.dll instead of being a separate libiconv-2.dll.
FROM mingw AS iconv

ARG LIBICONV_VERSION=1.19

RUN <<EOF
set -e
wget "https://ftp.gnu.org/gnu/libiconv/libiconv-${LIBICONV_VERSION}.tar.gz"
tar -xf "libiconv-${LIBICONV_VERSION}.tar.gz" --strip-components=1
EOF

RUN <<EOF
set -e
./configure \
    --host="${TARGET}" \
    --enable-static \
    --disable-shared \
    --prefix=/tmp/iconv-win
make
make install
EOF

FROM mingw AS kakasi

ARG KAKASI_VERSION=2.3.6

COPY --from=iconv /tmp/iconv-win /tmp/iconv-win

RUN <<EOF
set -e
wget "http://kakasi.namazu.org/stable/kakasi-${KAKASI_VERSION}.tar.xz"
wget "http://kakasi.namazu.org/stable/kakasi-${KAKASI_VERSION}.tar.xz.md5"
md5sum --check "kakasi-${KAKASI_VERSION}.tar.xz.md5"
tar -xf "kakasi-${KAKASI_VERSION}.tar.xz" --strip-components=1
EOF

# With --enable-utf8, configure runs a Windows program to test iconv, which fails
# here. UTF-8 support is turned off in configure and defined by hand instead.
#
# Kakasi's libtool is too old to recognise ARM libraries and is wary of putting static
# ones in a DLL, so lt_cv_deplibs_check_method turns off its check.
#
# Kakasi reads a byte it never sets when handling half-width characters, which can
# turn them into the wrong output. Zeroing local variables avoids that, and needs
# GCC 12 or newer.
RUN <<EOF
set -e
./configure \
    CPPFLAGS="-I/tmp/iconv-win/include -DKAKASI_SUPPORT_UTF8=1" \
    CFLAGS="-fPIC -fsigned-char -ftrivial-auto-var-init=zero" \
    LDFLAGS="-L/tmp/iconv-win/lib" \
    LIBS="-liconv" \
    --host="${TARGET}" \
    --enable-shared \
    --disable-utf8 \
    --prefix=/tmp/kakasi-win \
    lt_cv_deplibs_check_method=pass_all
EOF

# Only the library is needed, not the command line tools. Libtool refuses to make a
# DLL without -no-undefined, which is passed here because configure rejects it.
RUN <<EOF
set -e
make -C lib LDFLAGS="-L/tmp/iconv-win/lib -no-undefined"
make -C lib install LDFLAGS="-L/tmp/iconv-win/lib -no-undefined"
EOF

FROM mingw AS jni

RUN <<EOF
set -e
apt-get update
apt-get install --yes --no-install-recommends openjdk-11-jdk-headless
rm -rf /var/lib/apt/lists/*
EOF

COPY src/main/resources/kakasi_wrap.c .

# Uses the Linux JNI headers, as scripts/compile-windows.sh does.
RUN <<EOF
set -e
JAVA_HOME="/usr/lib/jvm/java-11-openjdk-amd64"
"${TARGET}-gcc" -fPIC -shared kakasi_wrap.c \
    -I"${JAVA_HOME}/include" \
    -I"${JAVA_HOME}/include/linux" \
    -o libkakasi_jni.dll
EOF

# Only the libraries, so that --output writes nothing else. Libtool adds a version
# to the DLL's name and installs it in bin.
FROM scratch
COPY --from=kakasi /tmp/kakasi-win/bin/libkakasi-2.dll /libkakasi.dll
COPY --from=jni /build/libkakasi_jni.dll /libkakasi_jni.dll
