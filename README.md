# ExpressDelivery - Backend

Backend de la tienda ExpressDelivery hecho con Spring Boot, Java 17 y MySQL.
Esta dividido en 3 microservicios con nombres en clave:

| Carpeta | Puerto | Que hace |
|---|---|---|
| `a7f3` | 8081 | Usuarios, login y JWT |
| `c91e` | 8082 | Productos, cupones y pedidos |
| `e5b8` | 8080 | Gateway (punto de entrada, revisa el token) |

Cada servicio tiene su propia base de datos (`db_a7f3` y `db_c91e`). El gateway no usa base de datos.

## Como funciona

El frontend solo habla con el gateway (puerto 8080). El gateway revisa el token y manda la peticion al servicio que corresponde:

- `/api/a7f3/...` va a usuarios
- `/api/c91e/...` va a productos, cupones y pedidos

## Login con JWT

- `POST /api/a7f3/auth/login` recibe `correo` y `password` y devuelve un token de acceso (dura 15 minutos) y un token de renovacion (dura 7 dias).
- `POST /api/a7f3/auth/refresh` recibe el token de renovacion y devuelve tokens nuevos.
- Si el token no sirve o esta vencido, el gateway responde 401. Si el rol no alcanza, el servicio responde 403.

## Roles

- **Administrador**: puede hacer todo (usuarios, productos, cupones y pedidos).
- **Vendedor**: puede administrar productos y ver y cambiar el estado de los pedidos.
- **Cliente**: puede ver productos, usar cupones y hacer sus pedidos.

## Swagger

Con los servicios corriendo se puede ver la documentacion en:

- http://localhost:8080/api/a7f3/swagger-ui/index.html
- http://localhost:8080/api/c91e/swagger-ui/index.html

Para probar los endpoints protegidos hay que hacer login, copiar el token, apretar el boton Authorize y pegarlo.

## Como ejecutarlo

1. Tener MySQL en el puerto 3306 con usuario `root` (las bases se crean solas).
2. Abrir una terminal por carpeta (`a7f3`, `c91e` y `e5b8`) y ejecutar `mvnw spring-boot:run`.
3. Entrar a Swagger y probar.

Al iniciar por primera vez se cargan datos de prueba: 5 usuarios, 12 productos y 3 cupones.

## Reglas importantes

- El RUN y el correo no se pueden repetir.
- Un pedido descuenta el stock y falla si no alcanza. Si se cancela, el stock se devuelve.
- El descuento del cupon se calcula en el servidor.
- Un pedido Entregado o Cancelado ya no cambia de estado.

## Despliegue

La carpeta `deploy` tiene los scripts para subirlo a una instancia EC2 de AWS.
