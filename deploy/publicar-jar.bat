@echo off
REM Para actualizar un servicio despues de cambiar codigo. Uso: publicar-jar.bat a7f3   (o c91e / e5b8)
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.18.8-hotspot"
set "PATH=%JAVA_HOME%\bin;%PATH%"
set IP_EC2=34.202.82.66
set KEY=C:\Users\axelw\Downloads\ensayo.pem
set SERVICIO=%1

cd %SERVICIO% && call mvnw clean package -DskipTests && cd ..
scp -i %KEY% %SERVICIO%\target\%SERVICIO%.jar ubuntu@%IP_EC2%:/home/ubuntu/
ssh -i %KEY% ubuntu@%IP_EC2% "sudo systemctl restart %SERVICIO%"
