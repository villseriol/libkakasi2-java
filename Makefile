NATIVE_DIR ?= $(CURDIR)/src/main/resources/native

# Building for an architecture other than your own needs QEMU emulation set up in
# Docker.
.PHONY: compile-linux-amd64
compile-linux-amd64:
	docker build --platform linux/amd64 \
		--file $(CURDIR)/docker/linux/Dockerfile \
		--output $(NATIVE_DIR)/linux_amd64 \
		$(CURDIR)

.PHONY: compile-linux-arm64
compile-linux-arm64:
	docker build --platform linux/arm64 \
		--file $(CURDIR)/docker/linux/Dockerfile \
		--output $(NATIVE_DIR)/linux_arm64 \
		$(CURDIR)

# Cross-compiled with MinGW in a Linux container, so the platform is always
# linux/amd64 and no emulation is needed.
.PHONY: compile-windows-amd64
compile-windows-amd64:
	docker build --platform linux/amd64 \
		--file $(CURDIR)/docker/windows/Dockerfile \
		--build-arg WINDOWS_ARCH=amd64 \
		--output $(NATIVE_DIR)/windows_amd64 \
		$(CURDIR)

.PHONY: compile-windows-arm64
compile-windows-arm64:
	docker build --platform linux/amd64 \
		--file $(CURDIR)/docker/windows/Dockerfile \
		--build-arg WINDOWS_ARCH=arm64 \
		--output $(NATIVE_DIR)/windows_arm64 \
		$(CURDIR)
