# ExpressDelivery - Backend

Microservicios con Spring Boot 4, Java 17 y MySQL. Cada servicio tiene su propia base de datos.
Los servicios llevan nombres en clave para no mostrar su funcion en las rutas ni en los despliegues.

| Carpeta | Puerto | Base de datos | Que hace |
|---|---|---|---|
| `a7f3` | 8081 | db_a7f3 | Registro, login, JWT, renovacion de token y usuarios |
| `c91e` | 8082 | db_c91e | Productos, cupones y pedidos |
| `e5b8` | 8080 | no usa | Gateway: unico punto de entrada, valida el token |

Rutas publicas (todas entran por el gateway, puerto 8080):

| Prefijo | Servicio |
|---|---|
| `/api/a7f3/**` | a7f3 |
| `/api/c91e/**` | c91e |

## Autenticacion con JWT

- `POST /api/a7f3/auth/login` entrega un token de acceso (15 minutos) y uno de renovacion (7 dias).
- `POST /api/a7f3/auth/refresh` recibe el token de renovacion y entrega tokens nuevos.
- El token lleva el RUN, el nombre, el correo y el rol. Se firma con HS256 y la clave `JWT_SECRET`.
- El gateway rechaza con 401 un token invalido o vencido. Cada servicio vuelve a validar el token y aplica los roles.

## Roles

| Recurso | Publico | Cliente | Vendedor | Administrador |
|---|---|---|---|---|
| GET productos | si | si | si | si |
| POST, PUT, DELETE productos | no | no | si | si |
| Cupones (validar) | no | si | si | si |
| Cupones (crear, borrar) | no | no | no | si |
| Crear pedido y ver los propios | no | si | si | si |
| Ver todos los pedidos y cambiar estado | no | no | si | si |
| Usuarios (CRUD) | no | no | no | si |

## Swagger

Con todo corriendo:

- http://localhost:8080/api/a7f3/swagger-ui/index.html
- http://localhost:8080/api/c91e/swagger-ui/index.html

Para probar rutas protegidas: hacer login en `/auth/login`, copiar el token, pulsar Authorize y pegarlo.

## Como ejecutarlo

1. Tener MySQL en el puerto 3306 con usuario `root` sin clave (o definir `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD`). Las bases se crean solas.
2. En tres terminales, una por carpeta: `mvnw spring-boot:run` (en `a7f3`, `c91e` y `e5b8`).
3. Para publicar `JWT_SECRET` distinto del de desarrollo: definir la variable de entorno antes de iniciar.

Datos iniciales: 5 usuarios, 12 productos y 3 cupones, que se cargan solos la primera vez.

## Reglas de negocio

- El RUN se valida con el digito verificador y no se repite, igual que el correo.
- Siempre debe quedar al menos un administrador y nadie puede borrarse a si mismo.
- Un pedido descuenta el stock y falla si no alcanza. Al cancelarlo se devuelve el stock.
- El cupon se valida en el servidor y el descuento se calcula ahi.
- Un pedido Entregado o Cancelado ya no puede cambiar de estado. El cliente solo cancela pedidos Solicitado.

## Despliegue en AWS

Ver la carpeta `deploy`: `deploy-backend.bat` compila y sube los jar, `setup-ec2.sh` instala MySQL y nginx y deja los tres servicios como servicios del sistema.
