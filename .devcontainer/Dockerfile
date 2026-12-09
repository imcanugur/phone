FROM mcr.microsoft.com/devcontainers/java:21-bookworm

ENV ANDROID_HOME=/usr/local/android-sdk
ENV ANDROID_SDK_ROOT=${ANDROID_HOME}
ENV JADX_HOME=/usr/local/jadx
ENV PATH=${PATH}:${ANDROID_HOME}/cmdline-tools/latest/bin:${ANDROID_HOME}/platform-tools:${JADX_HOME}/bin

# Essential packages, AAPT2 native libs, and USB debugging utilities
RUN apt-get update && \
    apt-get install -y --no-install-recommends \
        wget unzip curl git usbutils libc6-i386 lib32z1 && \
    rm -rf /var/lib/apt/lists/*

# Bootstrap Android Command Line Tools and install the latest cmdline-tools + SDK components
RUN mkdir -p /tmp/cmdline-tools-bootstrap ${ANDROID_HOME} && \
    wget -q https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip -O /tmp/cmdline-tools.zip && \
    unzip -q /tmp/cmdline-tools.zip -d /tmp/cmdline-tools-bootstrap && \
    yes | /tmp/cmdline-tools-bootstrap/cmdline-tools/bin/sdkmanager --sdk_root=${ANDROID_HOME} --licenses && \
    /tmp/cmdline-tools-bootstrap/cmdline-tools/bin/sdkmanager --sdk_root=${ANDROID_HOME} \
        "cmdline-tools;latest" \
        "platform-tools" \
        "platforms;android-37.1" \
        "build-tools;37.0.0" && \
    rm -rf /tmp/cmdline-tools.zip /tmp/cmdline-tools-bootstrap && \
    chmod -R a+rX ${ANDROID_HOME}

# JADX (APK decompiler for static reference analysis inside container)
ARG JADX_VERSION=1.5.7
RUN mkdir -p ${JADX_HOME} && \
    wget -q https://github.com/skylot/jadx/releases/download/v${JADX_VERSION}/jadx-${JADX_VERSION}.zip -O /tmp/jadx.zip && \
    unzip -q /tmp/jadx.zip -d ${JADX_HOME} && \
    chmod +x ${JADX_HOME}/bin/jadx ${JADX_HOME}/bin/jadx-gui && \
    rm -f /tmp/jadx.zip

USER root
