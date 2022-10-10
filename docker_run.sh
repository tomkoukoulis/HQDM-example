#!/bin/bash
REFRESH_IMAGE=`echo $1 | tr '[:upper:]' '[:lower:]'`
if [ "$(docker images -q hqdm_example_image:latest 2> /dev/null)" == "" ] ||  [ $REFRESH_IMAGE == "yes" ]  ||  [ $REFRESH_IMAGE == "y"  ]
then
   echo "hqdm_image:latest does not exists or ask new one. Running create process";
   echo "Building Base Image from DockerfileImage"
   docker build -t hqdm_example_image --file DockerfileImage .
   echo "hqdm_image:latest creating process is finished.";
fi

echo "Building Runnable Image from Dockerfile"
docker build -t hqdm_image_runnable --file Dockerfile .
docker run --user hqdm --rm --name hqdm_image_run  \
 -v ~/.m2:/var/maven/.m2:rw \
 -e MAVEN_CONFIG=/var/maven/.m2 \
 -v $PWD:$PWD:rw \
 -w $PWD \
 hqdm_image_runnable