FROM node:20-bookworm-slim

ENV DEBIAN_FRONTEND=noninteractive
ENV HOME=/root
ENV PORT=8080
ENV HOST=0.0.0.0
ENV PATH="/root/.local/bin:/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin"

RUN apt-get update && apt-get install -y --no-install-recommends \
    ca-certificates \
    curl \
    git \
    python3 \
    python3-pip \
    bash \
    procps \
    ripgrep \
    jq \
    tar \
    gzip \
    openssh-client \
    && mkdir -p /app /root/.local/bin /root/.config /root/.local/state /root/.antigravity /root/.agy /workspace \
    && (curl -fsSL https://antigravity.google/cli/install.sh | bash || true) \
    && if [ -x /root/.local/bin/agy ]; then ln -sf /root/.local/bin/agy /usr/local/bin/agy; fi \
    && apt-get clean \
    && rm -rf /var/lib/apt/lists/* /tmp/* /var/tmp/*

WORKDIR /app
COPY avencode_cloud_bridge.mjs /app/avencode_cloud_bridge.mjs

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=15s --retries=3 \
  CMD curl -fsS http://127.0.0.1:8080/v1/health || exit 1

CMD ["node", "/app/avencode_cloud_bridge.mjs"]
