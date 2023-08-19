FROM amazoncorretto:8u352-alpine3.16-jre
WORKDIR /opt/parkngo-cloud-backend
COPY ./target/libs ./libs
COPY ./target/backend-1.0.0-SNAPSHOT.jar .
EXPOSE 8080
CMD java -jar backend-1.0.0-SNAPSHOT.jar