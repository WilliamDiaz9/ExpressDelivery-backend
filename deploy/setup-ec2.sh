#!/bin/bash
# Uso (en la EC2, con los jar y los .service en /home/ubuntu):
#   sudo bash setup-ec2.sh CLAVE_MYSQL [--quitar-anteriores]
set -e
CLAVE="$1"
if [ -z "$CLAVE" ]; then echo "Falta la clave de MySQL: sudo bash setup-ec2.sh MI_CLAVE"; exit 1; fi

if [ "$2" == "--quitar-anteriores" ]; then
  for s in videojuegos resenas gateway; do
    systemctl disable --now $s 2>/dev/null || true
  done
fi

apt update
apt install -y mysql-server nginx openjdk-17-jre-headless
systemctl enable --now mysql

mysql -e "CREATE DATABASE IF NOT EXISTS db_a7f3;"
mysql -e "CREATE DATABASE IF NOT EXISTS db_c91e;"
mysql -e "CREATE USER IF NOT EXISTS 'eduser'@'localhost' IDENTIFIED BY '$CLAVE';"
mysql -e "ALTER USER 'eduser'@'localhost' IDENTIFIED BY '$CLAVE';"
mysql -e "GRANT ALL PRIVILEGES ON db_a7f3.* TO 'eduser'@'localhost';"
mysql -e "GRANT ALL PRIVILEGES ON db_c91e.* TO 'eduser'@'localhost';"
mysql -e "FLUSH PRIVILEGES;"

if [ ! -f /etc/ed.env ]; then
  SECRETO=$(openssl rand -hex 32)
  cat > /etc/ed.env <<ENV
SPRING_DATASOURCE_USERNAME=eduser
SPRING_DATASOURCE_PASSWORD=$CLAVE
JWT_SECRET=$SECRETO
ENV
  chmod 600 /etc/ed.env
fi

for s in a7f3 c91e e5b8; do
  cp /home/ubuntu/$s.service /etc/systemd/system/$s.service
done
systemctl daemon-reload
systemctl enable a7f3 c91e e5b8
systemctl restart a7f3 c91e e5b8

if [ -d /var/www/html ] && [ ! -d /var/www/respaldo-front ]; then
  cp -r /var/www/html /var/www/respaldo-front
fi
mkdir -p /var/www/html
cp /home/ubuntu/ed.nginx /etc/nginx/sites-available/ed
ln -sf /etc/nginx/sites-available/ed /etc/nginx/sites-enabled/ed
rm -f /etc/nginx/sites-enabled/default
nginx -t
systemctl enable --now nginx
systemctl reload nginx

sleep 40
systemctl --no-pager status a7f3 c91e e5b8 | grep -E "Active|●"
curl -s -o /dev/null -w "a7f3 swagger: %{http_code}\n" http://localhost:8081/api/a7f3/swagger-ui/index.html
curl -s -o /dev/null -w "c91e swagger: %{http_code}\n" http://localhost:8082/api/c91e/swagger-ui/index.html
curl -s -o /dev/null -w "gateway productos: %{http_code}\n" http://localhost:8080/api/c91e/productos
curl -s -o /dev/null -w "nginx productos: %{http_code}\n" http://localhost/api/c91e/productos
