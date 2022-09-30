FROM hqdm_example_image:latest as example_release
COPY . /home/hqdm
WORKDIR /home/hqdm
RUN mvn -B package --file pom.xml

FROM hqdm_example_image
COPY --from=example_release /home/hqdm/target/HQDM-example-*shaded.jar /home/hqdm/
RUN apt-get remove git -y

WORKDIR /home/hqdm
RUN rm -rf .m2 projects release
USER hqdm
CMD  java -jar /home/hqdm/HQDM-example-*shaded.jar