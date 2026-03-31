ARG JDK_BUILD_VERSION=17-jdk

# ── Étape 1 : Compilation ─────────────────────────────────
FROM eclipse-temurin:${JDK_BUILD_VERSION} AS build

WORKDIR /app
COPY server/ ./server/

ENV SRC=server/src
ENV LIB=server/lib
ENV OUT=server/bin

RUN find $SRC -name "*.java" > sources.txt && \
    javac -cp "$LIB/*" \
          -d $OUT \
          @sources.txt

# ── Étape 2 : Image finale ────────────────────────────────
FROM eclipse-temurin:${JDK_BUILD_VERSION}

WORKDIR /app

COPY --from=build /app/server/bin ./bin
COPY server/lib ./lib
COPY server/layouts ./layouts
COPY server/icons ./icons
COPY server/src/log4j2.xml ./log4j2.xml
COPY .env .env

RUN mkdir -p logs

EXPOSE 8081

CMD ["sh", "-c", "java -cp 'bin:lib/*' -Dlog4j2.configurationFile=log4j2.xml ServerMain"]