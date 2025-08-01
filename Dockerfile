FROM openjdk:21
EXPOSE 8095

#jar file
ADD target/quick-sight-backend-0.0.1-SNAPSHOT.jar app.jar

ENTRYPOINT ["java", "-Duser.timezone=EAT", "-Dspring.profiles.active=stage", "-jar", "app.jar"]

