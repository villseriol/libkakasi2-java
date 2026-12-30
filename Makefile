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
