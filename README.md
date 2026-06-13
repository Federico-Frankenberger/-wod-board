<div align="center">

# 🏋️ WOD Board

### Plataforma de gestión de entrenamientos para CrossFit

¿Tu box sigue anotando los tiempos en una pizarra física? **WOD Board** digitaliza toda la operación de tu box: el coach programa los WODs del día con bloques y descripciones detalladas, y los atletas los encuentran listos en su pantalla cuando llegan a entrenar. Cronómetro integrado, registro de escalas, racha de asistencia, ranking diario y mensual — todo en un solo lugar, desde cualquier dispositivo.

*El coach programa. El atleta ejecuta. La pizarra lo registra todo.*

![React](https://img.shields.io/badge/React_19-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)
![TypeScript](https://img.shields.io/badge/TypeScript-007ACC?style=for-the-badge&logo=typescript&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_3-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL_15-316192?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)

> Proyecto integrador — Gestión de Software 2026

</div>

---

## 🚀 Demo

> **🔗 Link:** [https://wod-board.vercel.app/](https://wod-board.vercel.app/)
>
> ⚠️ El primer login puede demorar ~50 segundos mientras Render levanta el servidor backend (plan gratuito).

<details>
<summary>Credenciales de prueba</summary>

| Rol | Email | Contraseña |
|-----|-------|------------|
| Coach | `coach@wodboard.com` | `coach1234` |
| Atleta | `ana@wodboard.com` | `atleta1234` |

</details>

---

## 👥 Equipo

- Federico Frankenberger
- Guadalupe Maricchiolo
- Miguel Barrera
- Emilia Barros

---

## ✨ Funcionalidades

<table>
<tr>
<td width="50%">

**🎽 Coach**
- Crear, editar y eliminar WODs con bloques personalizados
- Programar WODs por fecha con tipo y descripción
- Dashboard de estadísticas del box
- Vista semanal de la programación

</td>
<td width="50%">

**⚡ Atleta**
- Pizarra del día con cronómetro integrado
- Registrar resultado: escala (RX / SCALED / ROOKIE), tiempo y nota
- Racha de asistencia con récord personal
- Historial con detalle expandible por WOD
- Ranking diario y mensual con podio

</td>
</tr>
</table>

---

## 🛠️ Stack tecnológico

<table>
<tr>
<th width="33%">Frontend</th>
<th width="33%">Backend</th>
<th width="33%">Despliegue</th>
</tr>
<tr>
<td>

- React 19 + TypeScript
- Vite + Tailwind CSS
- React Router 7
- Axios

</td>
<td>

- Java 17 + Spring Boot 3
- Spring Security + JWT
- JPA / Hibernate 6
- PostgreSQL 15

</td>
<td>

- Vercel (frontend)
- Render (backend)
- Render PostgreSQL (BD)

</td>
</tr>
</table>

---

## 🤖 IA utilizada

Desarrollado con **[SDD / JR Stack](https://github.com/JuanCruzRobledo/jr-stack)** — metodología de desarrollo ágil asistido por IA que estructura el trabajo en fases revisadas y aprobadas por el equipo — y **Claude Code CLI** (Anthropic) como motor de IA para diseño, arquitectura, codificación y debugging.

---

## 💻 Arranque local

**Requisito:** Docker + Docker Compose 24+

```bash
docker-compose up --build
```

| Servicio | URL |
|---------|-----|
| Frontend | http://localhost:5173 |
| Backend | http://localhost:8080 |
| PostgreSQL | localhost:5432 |

> Al primer arranque el seeder carga automáticamente usuarios y WODs de demo.

---

## 📁 Estructura del repositorio

```
WOD_Board/
├── backend/              # Spring Boot — API REST
│   ├── src/
│   └── Dockerfile
├── frontend/             # React + Vite — SPA
│   ├── src/
│   ├── Dockerfile
│   └── vercel.json
├── docker-compose.yml    # Entorno local completo
└── INFORME_TECNICO.md    # Informe técnico del proyecto
```
