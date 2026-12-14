@echo off
setlocal
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out\classes
dir /s /b src\*.java > out\fontes.txt
javac --release 17 -encoding UTF-8 -d out\classes @out\fontes.txt || exit /b 1

if "%1"=="test" (
    mkdir out\test
    dir /s /b test\*.java > out\testes.txt
    javac --release 17 -encoding UTF-8 -cp out\classes -d out\test @out\testes.txt || exit /b 1
    java -cp out\classes;out\test ifpb.edu.br.main.TestesAgendamento
    exit /b %errorlevel%
)

if not exist dist mkdir dist
jar --create --file dist\agendamento-laboratorio.jar --main-class ifpb.edu.br.main.App -C out\classes .
echo Gerado: dist\agendamento-laboratorio.jar
