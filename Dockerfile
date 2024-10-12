FROM amazoncorretto:17-alpine
WORKDIR /opt/parkngo-cloud-backend
COPY ./target/libs ./libs
COPY ./target/backend-1.0.0-SNAPSHOT.jar .
EXPOSE 8080
CMD ["/usr/bin/java", "-jar", "backend-1.0.0-SNAPSHOT.jar"]