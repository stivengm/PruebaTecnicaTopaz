# Prueba técnica Fullstack Senior

Prueba técnica de órdenes de soporte desde aplicación móvil.

## 1. Cómo ejecutar

### Requisitos
- JDK 17 o superior. **No hace falta Maven instalado**: se usa el wrapper `mvnw`.
- Node.js 18+.

### Backend (puerto 8080)
```sh
cd backend
.mvnw.cmd spring-boot:run
```
- API: `http://localhost:8080/api/support-orders`
- Health: `http://localhost:8080/actuator/health`


### Frontend (puerto 5173)
```sh
cd frontend
npm install
npm run dev
```
- Cliente `http://localhost:5173`.

