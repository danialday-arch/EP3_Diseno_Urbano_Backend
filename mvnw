#!/bin/sh
MAVEN_VERSION=3.9.9
MAVEN_DIR="$HOME/.m2/wrapper/apache-maven-$MAVEN_VERSION"
if [ ! -x "$MAVEN_DIR/bin/mvn" ]; then
  echo "Descargando Maven $MAVEN_VERSION..."
  mkdir -p "$HOME/.m2/wrapper"
  curl -fsSL "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MAVEN_VERSION/apache-maven-$MAVEN_VERSION-bin.tar.gz" | tar xz -C "$HOME/.m2/wrapper"
fi
exec "$MAVEN_DIR/bin/mvn" "$@"
