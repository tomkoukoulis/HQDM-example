FROM hqdm_test_image:latest
ARG USER=hqdm
ARG EXECUTABLE_JAR=HQDM-example-*shaded.jar
ARG ROOT_DIRECTORY=/home/hqdm/projects
ARG RELEASE_DIRECTORY=/home/hqdm/release
ARG DIRECTORY=$ROOT_DIRECTORY/hqdm-example
USER $USER
RUN mkdir -p $DIRECTORY
COPY ./* $DIRECTORY/

RUN cd $DIRECTORY && \
    mvn -B package --file pom.xml && \
    mv target/$EXECUTABLE_JAR $RELEASE_DIRECTORY/ && \
    rm -rf /home/hqdm/.m2

USER root
RUN rm -rf $ROOT_DIRECTORY

USER $USER
CMD ["java","-jar","$RELEASE_DIRECTORY/$EXECUTABLE_JAR"]
