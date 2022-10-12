
# What is Github Actions and How it is used in the project



GitHub Actions is used to automate, customize, and execute your software development workflows right in your repository.
In this project When you push or pull request to main branch it will be triggered.
```
on:
  push:
    branches: [ "main" ]
  pull_request:
    branches: [ "main" ]
```
On which operating system will the code run on?
```
    runs-on: ubuntu-latest
```
In which java version will the code be compiled?

**uses** keyword specifies that this step will run v3 of the actions/checkout action. This is an action that checks out your repository onto the runner, allowing you to run scripts or other actions against your code (such as build and test tools). You should use the checkout action any time your workflow will run against the repository's code.
```
    - uses: actions/checkout@v3
    - name: Set up JDK 17
      uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'temurin'
        cache: maven
```
**actions/cache@v2** allows caching dependencies and build outputs to improve workflow execution time. We use cache for m2 repository.
If pom.xm file changes. Current cache will be invalid.
```
    - name: Cache local Maven repository
      uses: actions/cache@v2
      with:
        path: ~/.m2/repository
        key: ${{ runner.os }}-maven-${{ hashFiles('**/pom.xml') }}
        restore-keys: |
          ${{ runner.os }}-maven-
```
This project require two dependencies not in the maven repoitoyr.
Therefore, these two dependencies must be compiled and put in the local repository to use compiling the project.

After compiling the dependencies. They are cached into m2 repository because actions/cache@v2 is used.The next time.
So it is enough to check if they exits in m2 repository path. If they exist. The compiling the dependencies can be skip.
```
- name: Check file existence for hqdm
      id: check_hqdm_exists
      uses: andstor/file-existence-action@v1
      with:
        files: "/home/runner/.m2/repository/uk/gov/gchq/hqdm/hqdm/1.0/hqdm-1.0.jar"
```
Before compiling hqdm dependency, fist it is checked. If it is exists this step is skipped.
```
 - name: Build hqdm
      if: steps.check_hqdm_exists.outputs.files_exists == 'false'
      run: |
        git clone https://github.com/gchq/HQDM.git
        cd HQDM
        git fetch --tag 
        git checkout -b v1.0-branch tags/v1.0.0
        mvn install
```
The same thing happens for magma-core dependency. If it exists Compiling process is skipped.
Otherwise, The project compiles. It will be chached because of using **actions/cache**
```
    - name: Check file existence for magma-core
      id: check_magma_core_exists
      uses: andstor/file-existence-action@v1
      with:
        files: "/home/runner/.m2/repository/uk/gov/gchq/magma-core/magma-core/1.0/magma-core-1.0.jar"
    - name: Build magma-core
      if: steps.check_magma_core_exists.outputs.files_exists == 'false'
      run: |
        git clone https://github.com/gchq/MagmaCore.git
        cd MagmaCore
        git fetch --tag 
        git checkout -b v1.0-branch tags/v1.0.0
        mvn install
```
The last step is to compile and package exact project. it is very easy to compile without moving any directory
because of using **actions/checkout@v3**
```
    - name: Build example project
      run: mvn -B package --file pom.xml
```
You can refer to the link below to learn more about github actions.

[Understanding GitHub Actions](https://docs.github.com/en/actions/learn-github-actions/understanding-github-actions)
