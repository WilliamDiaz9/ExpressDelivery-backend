@echo off
REM Ejecutar en cmd dentro de la carpeta del backend (donde estan a7f3, c91e, e5b8 y deploy).
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.18.8-hotspot"
set "PATH=%JAVA_HOME%\bin;%PATH%"
set IP_EC2=34.202.82.66
set KEY=C:\Users\axelw\Downloads\ensayo.pem

cd a7f3 && call mvnw clean package -DskipTests && cd ..
cd c91e && call mvnw clean package -DskipTests && cd ..
cd e5b8 && call mvnw clean package -DskipTests && cd ..

scp -i %KEY% a7f3\target\a7f3.jar c91e\target\c91e.jar e5b8\target\e5b8.jar deploy\setup-ec2.sh deploy\a7f3.service deploy\c91e.service deploy\e5b8.service deploy\ed.nginx ubuntu@%IP_EC2%:/home/ubuntu/
echo Listo. Ahora: ssh -i %KEY% ubuntu@%IP_EC2%  y ejecuta: sudo bash setup-ec2.sh TU_CLAVE --quitar-anteriores
