# Builds libkakasi.so and libkakasi_jni.so for Linux and exports only those. The
# build context is the repository root, which provides kakasi_wrap.c. From there:
#
#   docker build --platform linux/amd64 --file docker/linux/Dockerfile \
#       --output src/main/resources/native/linux_amd64 .
#
# For ARM, use linux/arm64 and linux_arm64 instead.
FROM ubuntu:22.04 AS kakasi

ARG KAKASI_VERSION=2.3.6

# set -e stops each block at the first command that fails.
RUN <<EOF
set -e
apt-get update
apt-get install --yes --no-install-recommends build-essential gcc-12 wget xz-utils
rm -rf /var/lib/apt/lists/*
EOF

WORKDIR /build

RUN <<EOF
set -e
wget "http://kakasi.namazu.org/stable/kakasi-${KAKASI_VERSION}.tar.xz"
wget "http://kakasi.namazu.org/stable/kakasi-${KAKASI_VERSION}.tar.xz.md5"
md5sum --check "kakasi-${KAKASI_VERSION}.tar.xz.md5"
tar -xf "kakasi-${KAKASI_VERSION}.tar.xz" --strip-components=1
EOF

# Kakasi reads a byte it never sets when handling half-width characters, which can
# turn them into the wrong output. Zeroing local variables avoids that, and needs
# GCC 12 or newer.
RUN <<EOF
set -e
./configure \
    CC=gcc-12 \
    CFLAGS="-fPIC -fsigned-char -ftrivial-auto-var-init=zero" \
    --enable-shared \
    --enable-utf8 \
    --prefix=/tmp/kakasi-linux
make
make install
EOF

FROM ubuntu:22.04 AS jni

# Set by Docker to the architecture being built for, such as amd64 or arm64.
ARG TARGETARCH

RUN <<EOF
set -e
apt-get update
apt-get install --yes --no-install-recommends gcc libc6-dev openjdk-11-jdk-headless
rm -rf /var/lib/apt/lists/*
EOF

WORKDIR /build

COPY src/main/resources/kakasi_wrap.c .

RUN <<EOF
set -e
JAVA_HOME="/usr/lib/jvm/java-11-openjdk-${TARGETARCH}"
gcc -fPIC -shared kakasi_wrap.c \
    -I"${JAVA_HOME}/include" \
    -I"${JAVA_HOME}/include/linux" \
    -o libkakasi_jni.so
EOF

# Only the libraries, so that --output writes nothing else.
FROM scratch
COPY --from=kakasi /tmp/kakasi-linux/lib/libkakasi.so /libkakasi.so
COPY --from=jni /build/libkakasi_jni.so /libkakasi_jni.so
