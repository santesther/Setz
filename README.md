![Banner do app](frontend/public/banner_setz.jpeg)

<p align="center">
  <a href="https://setz.sweetdev.site/">Website</a>
</p>
# Setz

- `backend/`: API (Java 21, Spring Boot). Detalhes em `backend/README.md`.
- `frontend/`: aplicativo web (React, Vite).

## Rodar
Terminal 1, em `backend/` (defina `JWT_SECRET` com 32+ caracteres):

    docker compose up -d
    mvn spring-boot:run

Terminal 2, em `frontend/`:

    npm install
    npm run dev
# Setz
