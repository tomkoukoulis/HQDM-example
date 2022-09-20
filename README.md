# HQDM Example


HQDM offers the concept of Sign, something that is to be read and understood. For this project we will use Sign to store individual pieces of data.
Sign can not exist on its own. It requires a number of other entities and relationships (also known as predicates) to them. This example uses all the
necessary entities for a Sign to exist. We refer to this as the minimum map for Sign. Other entities can have relationships (predicates) with any of the
entities in this example. For example we may need to add PointInTime (a date-time object) in some of the entities to signify when they came into existence.
But for now we will concentrate on this minimum mapping to keep things simple.



## Run Docker from CLI

To run Docker from CLI, run the scripts in the bellow.
Before run the script, you have to change working directory to root directory of the project. After then you run *the docker_run.sh*.

```bash
  cd $PROJECT_DIR
  sh src/main/resources/docker_run.sh <yes|no>
```

By default hqdm_image image does not compile every time. If no parameters are given, it is first checked whether the image exists in docker. No compilation if present. If it is desired to be rebuild, *yes* should be given as a parameter. This image is base image to make the build faster. To build manualy, run the script in the bellow.

```bash
   docker build -t hqdm_image --file DockerfileImage .
```

Next step: run build runnable image

```bash
   docker build -t hqdm_image_runnable --file Dockerfile .
```

Next step: run image

```bash
    docker run --user hqdm --rm --name hqdm_image_run  \
    -v ~/.m2:/var/maven/.m2:rw \
    -e MAVEN_CONFIG=/var/maven/.m2 \
    -v $PWD:$PWD:rw \
    -w $PWD \
    hqdm_image_runnable.
```