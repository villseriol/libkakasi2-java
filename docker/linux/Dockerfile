# Builds libkakasi.so for Linux and exports it on its own. From the repository
# root:
#
#   docker build --platform linux/amd64 docker/linux \
#       --output src/main/resources/native/linux_amd64
FROM ubuntu:22.04 AS build

ARG KAKASI_VERSION=2.3.6

# set -e stops each block at the first command that fails.
RUN <<EOF
set -e
apt-get update
apt-get install --yes --no-install-recommends build-essential wget xz-utils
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

RUN <<EOF
set -e
./configure \
    CFLAGS="-fPIC -fsigned-char" \
    --enable-shared \
    --enable-utf8 \
    --prefix=/tmp/kakasi-linux
make
make install
EOF

# Only the library, so that --output writes nothing else.
FROM scratch
COPY --from=build /tmp/kakasi-linux/lib/libkakasi.so /libkakasi.so
