FROM eclipse-temurin:27-jre-alpine

WORKDIR /app

RUN apk add --no-cache curl

COPY target/jsf-myfaces-*.war app.war

EXPOSE 9091

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:9091/jsf-myfaces/actuator/health || exit 1

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.war"]