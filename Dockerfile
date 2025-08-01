FROM openjdk:21
EXPOSE 8095

ADD /files/jwt_private_key.der /files/jwt_private_key.der
ADD /files/jwt_public_key.der /files/jwt_public_key.der

ADD /target/quick-sight-backend-0.0.1-SNAPSHOT.jar quick-sight-backend-0.0.1-SNAPSHOT.jar
ENTRYPOINT ["java", "-Duser.timezone=EAT", "-Dspring.profiles.active=stage", "-jar", "quick-sight-backend-0.0.1-SNAPSHOT.jar"]