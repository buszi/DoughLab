# Built from what `./gradlew :server:installDist` makes. Nothing runs while building, so one computer can build it for
# Intel and ARM.
FROM eclipse-temurin:21-jre-alpine
LABEL org.opencontainers.image.source="https://github.com/buszi/KitchenLab"
LABEL org.opencontainers.image.description="Backup and sync server of KitchenLab"
COPY build/install/kitchenlab-server /opt/kitchenlab-server
ENV PATH="/opt/kitchenlab-server/bin:${PATH}" JAVA_OPTS="-Xmx256m -XX:+UseSerialGC"
VOLUME /data
EXPOSE 8080
HEALTHCHECK --start-period=30s --interval=60s CMD wget -qO- "http://127.0.0.1:${KITCHENLAB_PORT:-8080}/health" || exit 1
CMD ["kitchenlab-server"]
