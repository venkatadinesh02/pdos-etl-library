## Purpose
A TBS skeleton project that can be used as base for a new project or to learn the fundamentals of the project. 

Project structure: Parent project that contains Service and IT modules.
1. Service - gets deployed to production
2. IT (Integration Test) - independent project that tests the service (component level)

## References/Usage
This project is built into a Java library, hosted in Nexus, and leveraged by the Orchestration Service for evaluating Transformations in the CRR DSL. If you change the logic of a function here, update the library version the build.properties, deploye, and reference the new library version in the build.gradle of the Orchestration Service (variable called etlLibraryVersion).  

## Getting Started
These instructions will set you up with the project running on your local machine for development and testing purposes.

### Build Docker Images
1. Navigate to the OracleDB Folder
2. Run ./buildDockerImage.sh -s

### Run Docker Containers
1. Navigate to project directory
2. Run ```docker-compose up -d```
3. Run ```docker exec oracle_database ./setPassword.sh oraclepassword12345```
3. Run ```docker ps``` to confirm containers are running 

### Set up the Oracle DB
1. Use docker ps to get the container ID
2. Copy the sql script into the /home/oracle directory for Docker
```docker cp /path/to/the/sql/file/Schema_Create_V2.sql <container_id>:/home/oracle/Schema_Create_V2.sql```
4. Log into the docker container
```docker exec -it <container_id> /bin/bash```
5. Launch sqlplus
```sqlplus sys/oraclepassword12345@//localhost:1521/ORCLCDB as sysdba```
6. Change session to be a pluggable DB instead of a container DB
```alter session set container=orclpdb1;```
7. Run the ddl script
```@/home/oracle/Schema_Create_V2.sql```
8. To view the tables to validate creation of schema
```set lines 200
set pages 5000
column table_name format a30
column column_name format a30
select owner, table_name from dba_tables where owner='PDOS_ADMIN';
select table_name, column_name, column_id from dba_tab_columns where owner='PDOS_ADMIN' order by table_name, column_id;
```
###Troubleshooting and Considerations
1. If you are unable to view the schema or table, make sure:
    1. Your service is running
    2. You may need to re-run the following command: ```alter session set container=orclpdb1;```

2. With this DB configuration, any data saved in the DB will get wiped on each restart of the service.
3. This README currently supports Linux based systems.

### Clone
1. Clone tbs-project-template
2. Create new project directory
3. Copy tbs-project-template structure to the new project directory
4. Find/Replace �tbs-project-template� with new project name in ALL files.
5. Update groupId
6. Commit & push to new repo

### Maven Archetype
Alternatively you can use the TBS Maven Archetype to generate a project
See: [TBS Maven Archetype for generating RESTful Web Services](https://southwest.atlassian.net/wiki/spaces/ARCH/pages/88277295/TBS+Maven+Archetype+for+generating+RESTful+Web+Services)

```
mvn archetype:generate \
   -DarchetypeGroupId=com.swacorp.tbs \
   -DarchetypeArtifactId=tbs-rest-archetype \
   -DarchetypeVersion=6.0.1 \
   -DgroupId=com.swacorp.sample \
   -DartifactId=time-machine \
   -Dversion=1.0.0-SNAPSHOT \
   -DinterfaceName=TimeMachineService \
   -DresourceName=TimeMachine
```

## Build
This is a gradle project, use the gradle wrapper along with clean build to run the project on the parent project. This will run the full task lifecycle for both the Service and IT projects.

#### To build the entire project
This command will build the entire lifecycle of the TBS project (service and IT)
```
./gradlew clean build
```

#### To build just the environment jars and war
This command is useful when developing locally and want to deploy a config or java change quickly. This will skip tests and quality checks.
```
./gradlew clean war
```

#### Lifecycle

*Service*
1. clean - removes the build directory
2. generateEnvironments - uses the tbs-gradle-environment-plugin to generate enviroment jars using filter.properties 
3. compile - java compile
4. test - unit tests
5. findbugs - static code analysis
6. pmd - static code analysis


*IT*
1. clean - removes the build directory
2. compile - java compile
3. createCargoHome - setup the cargo directory
4. startMounteBank - mock REST service calls
5. startCargoLocal - tomcat container
6. test - run tests against the service container

## Integration Tests
The IT project is a separate project independent of the service. Its goal is to run a end-to-end test suite against the service providing any mock services as needed. Any port obtained are random unused ports.

For more reference see the [RI - Integration Tests](https://southwest.atlassian.net/wiki/spaces/ARCH/pages/88278226/Integration+Tests)

### Mocking Dependencies
Services or platforms that are required are either replaced or mocked.

Tibco EMS is replaced with an embedded ActiveMQ broker started by the Service. Connection Factories, Topics and Queues are then registered using the jndi.properties (jar). This is passed to tomcat common classpath on startup.
```
// service/src/main/environment/filesets/local/cyberarkEms.xml
<!-- Added Active MQ for Local Integration Tests -->
<amq:broker useJmx="false" persistent="false">
    <amq:transportConnectors>
        <amq:transportConnector uri="${ems.queue.url}" />
    </amq:transportConnectors>
</amq:broker>
```

TBS Security Services is replaced with MounteBank (see below).


### Running the Service Locally 
The IT project will run as part of the parent project but can be run independently. The Cargo plugin deploys a tomcat container and mounts the war and jar produced by the Service project.

### Starting the Tomcat Container
The tomcat container can be ran within an IDE or command line using the gradle wrapper and cargo task. This cargo tasks can be customized to define what port to run the service on. It should be modified to suite your needs.

```
// Random Port 
./gradlew cargoStartLocal
Task :tbs-project-template-it:cargoStartLocal
Cargo Plugin - Environment: 'local' with ActiveMQ
cargoServletPort: '50774'

// Hardcoded Port (8080)
./gradlew clean cargoStartLocaldev
```

Once the service is up on port 8080, you can hit the TBS admin endpoint.
```
http://localhost:8080/tbs-project-template-service/admin
```
### Mocking TBS Security Services
Mountebank deploys a NodeJS Service that intercepts calls to a specific endpoint and returns a mock response in its place. This currently only works for REST responses. 

_Note - To replace Tibco EMS, an embedded version of ActiveMQ is leveraged._

* Imposter Server Port - port for mountebank to run on which contains the mocking logic
* Imposter Service Port - port for your service your trying to mock

To start the Imposter Server and Mock Services
```
./gradlew startMounteBank
Starting the WINDOWS MounteBank Server on port (58246) and Service HTTP Port (58247)
```

Validate the service is up by going to homepage
```
http://localhost:58246/
```
Validate the mocked service
```
http://localhost:58247/v3/SecurityService/security/security/lookupUser
```

### Static Analysis
Both PMD and FindBugs should be used together. The run checks on different levels of the code so using one does not fully replace the other.

#### PMD
PMD performs quality checks on source code and produces reports. 
<br>_Note - no idea what PMD stands for  �\\\__(?)_/�_
```
./gradlew pmdMain pmdTest 
```

#### FindBugs
FindBugs performs quality checks on byte code and produces reports.
<br> _Note - FindBugs is deprecated and replaced by SpotBugs in Gradle 6_

```
./gradlew findbugsMain findbugsTest
```

### References
* [TBS 6](https://southwest.atlassian.net/wiki/spaces/EC/pages/121326660/TBS+6+Developer+s+Handbook) - Confluence TBS Developers Handbook
* [Building TBS Projects](https://southwest.atlassian.net/wiki/spaces/EC/pages/121326682/Environment+Specific+Configuration) - Confluence tbs-gradle-environment-plugin
* [TBS Security](https://southwest.atlassian.net/wiki/spaces/ARCH/pages/88277199/Understanding+the+SWA+Service+Security+Model) - Confluence TBS 6 Security Model
* [Mountebank](http://www.mbtest.org/) - Mocking External REST Services
* [Mocking TBS Security Services](https://southwest.atlassian.net/wiki/spaces/ARCH/pages/88277196/Security+Service+Mock+testing+in+AWS+using+Mountebank) - Mocking TBS Security Services using Mountebank
* [Cargo Plugin](https://github.com/bmuschko/gradle-cargo-plugin) - Gradle Cargo Plugin
* [PMD](https://docs.gradle.org/current/userguide/pmd_plugin.html) - Gradle PMD Plugin
* [FindBugs](https://docs.gradle.org/current/userguide/findbugs_plugin.html) - Gradle FindBugs plugin
