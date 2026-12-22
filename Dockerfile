# Runtime only: Maven builds the JAR first (Jenkins or GitHub Actions).
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/shopcalc.jar shopcalc.jar
# Run as a normal user. A numeric ID needs no RUN step, so the arm64 build is quick.
USER 1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "shopcalc.jar"]
