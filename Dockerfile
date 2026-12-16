FROM eclipse-temurin:25-jre-alpine
RUN addgroup -S app && adduser -S -G app app
WORKDIR /app
RUN mkdir -p /app/logs && chown app:app /app/logs
COPY --chown=app:app build/libs/*SNAPSHOT.jar app.jar
EXPOSE 8080
USER app
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0"
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -Dspring.profiles.active=${SPRING_PROFILES_ACTIVE:-prod} -jar app.jar"]
