# Stage 1: Build WAR with Maven & JDK 21
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY ["Source Packages", "Source Packages"]
COPY ["Web Pages", "Web Pages"]
RUN mvn -B clean package -DskipTests

# Stage 2: Run on Tomcat 11 (supports Jakarta Servlet 6.1 / JSP 4.0)
FROM tomcat:11.0-jdk21-temurin

# Remove default webapps and deploy as ROOT.war so the app serves at "/"
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/Baitap.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080

# Render injects $PORT (default 10000); update Tomcat's HTTP connector port before starting
CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/\" /usr/local/tomcat/conf/server.xml && exec catalina.sh run"]
