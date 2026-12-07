# RositaFerreApp

Aplicación móvil Android desarrollada en Kotlin para la gestión integral de una ferretería (autenticación de usuarios, catálogo de productos, control de inventario y registro de pedidos), conectada a una arquitectura serverless en AWS (Lambda, API Gateway y DynamoDB).

## 📂 Estructura del Repositorio
* `app/` — Código fuente de la aplicación móvil en Android Studio (Kotlin).
* `lambda_inventario.py` — Función AWS Lambda para la gestión y consulta de inventario.
* `lambda_rosita-auth.py` — Función AWS Lambda para el registro e inicio de sesión de usuarios.
* `lambda_rosita-pedidos.py` — Función AWS Lambda para la creación y seguimiento de pedidos.
* `lambda_rosita-productos.py` — Función AWS Lambda para la administración del catálogo de productos.
* `Esquema_tablas_campos_y_endpoints_rosita_plus.txt` — Documentación con los nombres de las tablas en DynamoDB, sus atributos/campos y los endpoints configurados en API Gateway.
