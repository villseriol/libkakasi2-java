# Architecture to compile for, as Docker names it: amd64 or arm64. Building for one
# other than your own needs QEMU emulation set up in Docker.
ARCH ?= amd64

NATIVE_DIR ?= $(CURDIR)/src/main/resources/native

.PHONY: compile-linux
compile-linux:
	docker build --platform linux/$(ARCH) \
		--file $(CURDIR)/docker/linux/Dockerfile \
		--output $(NATIVE_DIR)/linux_$(ARCH) \
		$(CURDIR)
