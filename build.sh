#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

JAR=dist/agendamento-laboratorio.jar
OPCOES=(--release 17 -encoding UTF-8 -Xlint:all,-serial,-this-escape)

compilar() {
    rm -rf out
    mkdir -p out/classes
    javac "${OPCOES[@]}" -d out/classes $(find src -name '*.java')
}

case "${1:-jar}" in
    test)
        compilar
        mkdir -p out/test
        javac "${OPCOES[@]}" -cp out/classes -d out/test $(find test -name '*.java')
        java -cp out/classes:out/test ifpb.edu.br.main.TestesAgendamento
        ;;
    run)
        compilar
        java -cp out/classes ifpb.edu.br.main.App
        ;;
    jar)
        compilar
        mkdir -p dist
        jar --create --file "$JAR" --main-class ifpb.edu.br.main.App -C out/classes .
        echo "Gerado: $JAR  (execute com: java -jar $JAR)"
        ;;
    *)
        echo "uso: $0 [jar|test|run]" >&2
        exit 1
        ;;
esac
