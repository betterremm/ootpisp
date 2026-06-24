#!/bin/bash
# Builds transport plugin JARs into ./plugins (no Gradle required).
set -e
cd "$(dirname "$0")"
ROOT="$PWD"
DEPS="$ROOT/build/deps"
OUT="$ROOT/build/out"
PLUGINS="$ROOT/plugins"
BSON="$DEPS/bson-4.11.1.jar"
API_JAR="$DEPS/plugin-api.jar"

mkdir -p "$DEPS" "$PLUGINS" "$OUT/plugin-api" "$OUT/bicycle" "$OUT/submarine"

if [ ! -f "$BSON" ]; then
  curl -sL -o "$BSON" https://repo1.maven.org/maven2/org/mongodb/bson/4.11.1/bson-4.11.1.jar
fi

echo "Building plugin-api..."
find plugin-api/src/main/java -name '*.java' > /tmp/sources-api.txt
javac -d "$OUT/plugin-api" -cp "$BSON" @/tmp/sources-api.txt
jar cf "$API_JAR" -C "$OUT/plugin-api" .

build_plugin() {
  local name=$1
  local module=$2
  echo "Building $name..."
  rm -rf "$OUT/$name"
  mkdir -p "$OUT/$name"
  find "$module/src/main/java" -name '*.java' > "/tmp/sources-$name.txt"
  javac -d "$OUT/$name" -cp "$BSON:$API_JAR" @"/tmp/sources-$name.txt"
  mkdir -p "$OUT/$name/META-INF/services"
  cp "$module/src/main/resources/META-INF/services/plugin.TransportPlugin" \
    "$OUT/$name/META-INF/services/"
  jar cf "$PLUGINS/$name.jar" -C "$OUT/$name" .
}

build_plugin bicycle-plugin bicycle-plugin
build_plugin submarine-plugin submarine-plugin

echo "Done. Plugins:"
ls -la "$PLUGINS"/*.jar
