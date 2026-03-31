ARG JDK_BUILD_VERSION=17-jdk
ARG TOMCAT_IMAGE_VERSION=8.5-jdk17

# ── Étape 0 : Récupère le servlet-api.jar depuis Tomcat ───
FROM tomcat:${TOMCAT_IMAGE_VERSION} AS tomcat_base

# ── Étape 1 : Compilation ─────────────────────────────────
FROM eclipse-temurin:${JDK_BUILD_VERSION} AS build

# Copie le servlet-api.jar depuis l'image Tomcat
COPY --from=tomcat_base /usr/local/tomcat/lib/servlet-api.jar /tmp/servlet-api.jar

WORKDIR /app
COPY WebPacman/ ./WebPacman/

ENV JAVA_SRC=WebPacman/src/main/java
ENV WEBAPP=WebPacman/src/main/webapp
ENV WEBINF=WebPacman/src/main/webapp/WEB-INF
ENV RESOURCES=WebPacman/src/main/ressources

# Compile avec le servlet-api.jar en plus des JARs du projet
RUN find $JAVA_SRC -name "*.java" > sources.txt && \
    javac -cp "$WEBINF/lib/*:/tmp/servlet-api.jar" \
          -d $WEBINF/classes \
          @sources.txt

# Copie log4j2.xml et dao.properties
RUN cp $RESOURCES/log4j2.xml $WEBINF/classes/
RUN cp $JAVA_SRC/com/dao/dao.properties $WEBINF/classes/com/dao/

# Construit le WAR
RUN mkdir -p /build && cd $WEBAPP && jar -cvf /build/WebPacman.war .

# ── Étape 2 : Image finale ────────────────────────────────
FROM tomcat:${TOMCAT_IMAGE_VERSION}

RUN rm -rf /usr/local/tomcat/webapps/ROOT
COPY --from=build /build/WebPacman.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080