FROM hqdm_example_image:latest as example_release
COPY . /
RUN mvn -B package --file pom.xml

FROM openjdk:17.0.1-jdk-slim
RUN adduser hqdm
COPY --from=example_release /target/HQDM-example-*shaded.jar /home/hqdm/HQDM-example.jar

WORKDIR /home/hqdm
USER hqdm
ENTRYPOINT ["java", "-jar", "/home/hqdm/HQDM-example.jar"]