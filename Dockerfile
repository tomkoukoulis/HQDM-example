FROM hqdm_example_image:latest
ARG EXECUTABLE_JAR=HQDM-example-*shaded.jar
ARG ROOT_DIRECTORY=/home/hqdm/projects
ARG RELEASE_DIRECTORY=/home/hqdm/release
ARG DIRECTORY=$ROOT_DIRECTORY/hqdm-example
ENV RELEASE_JAR "$RELEASE_DIRECTORY/$EXECUTABLE_JAR"

RUN mkdir -p $DIRECTORY

COPY . $DIRECTORY

WORKDIR $DIRECTORY

RUN mvn -B package --file pom.xml && \
    mv target/$EXECUTABLE_JAR $RELEASE_DIRECTORY/ && \
    rm -rf /home/hqdm/.m2 && \
    rm -rf $ROOT_DIRECTORY

RUN apt-get remove git -y

WORKDIR $RELEASE_DIRECTORY
USER hqdm
CMD  java -jar $RELEASE_JAR