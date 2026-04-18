#!/bin/bash

cd "$(dirname "$0")"

echo "Descargando SQLite JDBC..."
mkdir -p lib

if [ ! -f "lib/sqlite-jdbc-3.45.1.0.jar" ]; then
    curl -L -o lib/sqlite-jdbc-3.45.1.0.jar \
        "https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.1.0/sqlite-jdbc-3.45.1.0.jar"
fi

echo "Compilando..."
mkdir -p out
javac -d out -sourcepath src -cp "lib/*" src/Main.java src/modelo/*.java src/dao/*.java src/util/*.java src/vista/*.java

echo ""
echo "Dependencias necesarias: lib/sqlite-jdbc-3.45.1.0.jar, lib/slf4j-api.jar, lib/slf4j-simple.jar"

if [ $? -eq 0 ]; then
    echo "Compilación exitosa!"
    echo ""
    echo "Para ejecutar la aplicación:"
    echo "  java -cp out:lib/* Main"
fi
