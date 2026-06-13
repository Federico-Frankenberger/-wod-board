# Informe Técnico — WOD Board
## Desarrollo Ágil Asistido por Inteligencia Artificial

**Proyecto:** WOD Board — Plataforma de gestión de entrenamientos para CrossFit  
**Materia:** Gestión de Software  
**Año:** 2026  
**Integrantes:** Federico Frankenberger · Guadalupe Maricchiolo · Miguel Barrera · Emilia Barros

---

## Índice

1. [Descripción del proyecto](#1-descripción-del-proyecto)
2. [Arsenal: herramientas de IA utilizadas](#2-arsenal-herramientas-de-ia-utilizadas)
3. [Sinergia con la IA: cómo ayudó en cada etapa](#3-sinergia-con-la-ia-cómo-ayudó-en-cada-etapa)
4. [Flujo de trabajo adoptado](#4-flujo-de-trabajo-adoptado)
5. [Lecciones aprendidas](#5-lecciones-aprendidas)
6. [Reflexión final](#6-reflexión-final)

---

## 1. Descripción del proyecto

**WOD Board** es una aplicación web full-stack para la gestión de WODs (Workout of the Day) en un box de CrossFit. El sistema contempla dos roles diferenciados:

- **Coach:** crea y administra los WODs diarios con bloques personalizados, consulta estadísticas del box y visualiza la programación semanal.
- **Atleta:** accede a la Pizarra del día, ejecuta el WOD con un cronómetro integrado, registra su tiempo y escala (RX / SCALED / ROOKIE), consulta su historial personal, su racha de asistencia y compite en el ranking diario y mensual.

### Stack tecnológico

| Capa | Tecnología |
|------|-----------|
| Frontend | React 19 + TypeScript + Vite + Tailwind CSS |
| Backend | Spring Boot 3 + Java 17 + Spring Security + JPA/Hibernate 6 |
| Base de datos | PostgreSQL 15 |
| Autenticación | JWT stateless |
| Infraestructura local | Docker Compose |
| Despliegue | Vercel (frontend) + Render (backend + BD) |

### Funcionalidades implementadas

| Módulo | Descripción |
|--------|-------------|
| Autenticación JWT | Login con redirección por rol, tokens stateless, rutas protegidas |
| Gestión de WODs (Coach) | CRUD completo con bloques, tipos y programación por fecha |
| Pizarra del día (Atleta) | Cronómetro integrado, completar / abandonar / resetear WOD |
| Racha de asistencia | Días consecutivos completados, récord histórico, corte por abandono |
| Mi Historial | Lista paginada con acordeón de detalle por WOD completado |
| Ranking diario | Tiempos del día ordenados con podio y filtro por escala |
| Ranking mensual | Puntos acumulados en el mes con podio y filtros |
| Estadísticas (Coach) | WOD más popular, atleta más activo, promedios de tiempo |
| Vista semanal | Programación de la semana para ambos roles |
| DataSeeder | Carga automática de usuarios y WODs de demo al primer arranque |

---

## 2. Arsenal: herramientas de IA utilizadas

Para el desarrollo del código y la arquitectura del sistema, el equipo utilizó **SDD (Software Design Driver)** de **JR Stack**, una metodología de desarrollo ágil asistido por IA creada por Juan Cruz Robledo y disponible en [github.com/JuanCruzRobledo/jr-stack](https://github.com/JuanCruzRobledo/jr-stack). SDD define un flujo estructurado de trabajo donde el equipo mantiene el control humano sobre cada decisión, usando la IA como ejecutor guiado y no como reemplazo del criterio técnico.

### 2.1 Claude Code CLI (Anthropic)

**Qué es:** Interfaz de línea de comandos para el modelo Claude de Anthropic con acceso directo al sistema de archivos del proyecto. Puede leer, crear y modificar archivos de forma autónoma bajo supervisión del desarrollador, mantener contexto de la conversación a lo largo de toda una sesión de trabajo y ejecutar comandos de terminal. En este proyecto funcionó como el **motor de IA** sobre el que SDD / JR Stack orquesta el trabajo.

**Cómo se usó en WOD Board:**

**Fase de diseño:** a partir de un documento de contexto inicial describiendo los requerimientos del sistema, Claude Code generó la base de conocimiento técnica completa del proyecto:
- Visión, objetivos y alcance del sistema con restricciones explícitas
- 13 historias de usuario con criterios de aceptación y estimación en story points
- Más de 40 reglas de negocio numeradas con descripción, aplicación y estado de implementación
- Diagrama de clases completo con entidades JPA, DTOs, servicios y relaciones
- Flujos extremo a extremo para los escenarios críticos (pizarra, autenticación)
- 11 decisiones de diseño documentadas con justificación

**Fase de implementación:** Claude Code implementó el backend y frontend completos a partir de esa documentación:
- Entidades JPA con anotaciones, constraints y relaciones correctas
- Repositorios Spring Data con queries JPQL personalizadas
- Servicios con lógica de negocio (racha, ranking, estadísticas)
- Controladores REST con manejo de errores y DTOs
- Configuración de Spring Security con filtro JWT y CORS
- Componentes React con tipado TypeScript estricto
- Hooks de autenticación, rutas protegidas por rol y cliente HTTP con interceptores

**Fase de mantenimiento y ajustes:** durante todo el desarrollo, Claude Code resolvió bugs, implementó mejoras de UX y refactorizó lógica:
- Corrección del bug de timezone (UTC vs. Argentina)
- Refactor de la lógica de racha para manejar correctamente el estado ABANDONADO
- Actualización reactiva del widget de racha sin recarga de página
- Corrección de constraints en PostgreSQL que no se actualizaban con `ddl-auto=update`
- Botones "Limpiar filtros" en rankings con cálculo correcto de fecha local
- Acordeón de detalle en el historial personal

### 2.2 SDD / JR Stack

**Qué es:** SDD (Software Design Driver) es una metodología de desarrollo ágil asistido por IA desarrollada por Juan Cruz Robledo, disponible como proyecto de código abierto en [github.com/JuanCruzRobledo/jr-stack](https://github.com/JuanCruzRobledo/jr-stack). Define un flujo de trabajo estructurado en el que la IA actúa como ejecutor guiado mientras el equipo humano revisa y aprueba cada artefacto antes de avanzar a la siguiente fase. Esto garantiza que las decisiones de diseño, arquitectura y lógica de negocio siempre pasen por el criterio del desarrollador.

**El flujo SDD tiene cuatro fases principales:**

| Fase | Comando | Qué produce |
|------|---------|-------------|
| Explorar | `/opsx:explore` | Análisis del problema, preguntas abiertas, opciones de diseño |
| Proponer | `/opsx:propose <nombre>` | Documento de propuesta, diseño técnico y lista de tareas del change |
| Aplicar | `/opsx:apply <nombre>` | Implementación de las tareas con ciclo TDD activo |
| Archivar | `/opsx:archive <nombre>` | Sincronización de specs y cierre del change |

El equipo revisa y aprueba los artefactos de cada fase antes de que se ejecute la siguiente. Si la propuesta o el diseño no convencen, se corrigen antes de escribir una línea de código.

**Aplicación en el proyecto:**

Este flujo se aplicó para cada módulo del sistema: `foundation-setup`, `core-entities-backend`, `auth-backend`, `wod-crud-backend`, `pizarra-backend`, `auth-frontend`, `wod-crud-frontend`, `pizarra-frontend`, entre otros. El resultado es un historial de cambios trazable donde cada feature tiene su propuesta, diseño e implementación documentados y archivados.

---

## 3. Sinergia con la IA: cómo ayudó en cada etapa

### 3.1 Diseño y documentación

La mayor ganancia de productividad ocurrió antes de escribir una sola línea de código. El proceso fue:

1. Se entregó a Claude Code el documento de contexto del proyecto describiendo el problema del box de CrossFit.
2. Claude Code generó todos los documentos técnicos en sesiones sucesivas, manteniendo consistencia interna: las reglas de negocio referenciaban las historias de usuario, los casos de uso referenciaban las reglas, el diagrama de clases era coherente con los DTOs que necesitarían los endpoints.
3. Se solicitaron auditorías de consistencia cruzada: Claude detectó brechas de trazabilidad, por ejemplo historias de usuario que referenciaban funcionalidades sin reglas de negocio documentadas, y aplicó los parches necesarios.

**Impacto:** la implementación arrancó con un contrato de API completamente definido. No hubo decisiones de diseño durante el desarrollo, solo implementación guiada por la documentación.

### 3.2 Generación de código

Claude Code actuó como generador de scaffolding inteligente que entiende el contexto completo del sistema:

- **Entidades JPA:** generó las clases con anotaciones correctas — `@Enumerated(EnumType.STRING)` para enums, `@UniqueConstraint` para claves únicas compuestas, `@OneToMany(cascade = ALL, orphanRemoval = true)` para la relación Wod → WodCompletado — directamente coherentes con el modelo de datos documentado.
- **Spring Security:** configuró el `SecurityFilterChain`, el filtro JWT y el `UserDetailsService` de forma correcta desde el primer intento, explicando cada decisión: por qué `SessionCreationPolicy.STATELESS` en una API REST, por qué deshabilitar CSRF cuando no hay sesiones, cómo configurar CORS con una sola URL de origen permitida.
- **Queries JPQL:** para el `StatsService` y los rankings generó queries de agregación con `GROUP BY`, `ORDER BY COUNT DESC`, y proyecciones a interfaces de Spring Data sin necesidad de iteraciones correctivas.
- **React + TypeScript:** generó las interfaces de tipos, el `AuthContext` con `useReducer`, los hooks personalizados y los componentes con tipado estricto, previniendo clases enteras de errores en tiempo de compilación.

### 3.3 Debugging

Claude Code resolvió bugs complejos que de otra manera habrían requerido horas de investigación:

**Bug de timezone**
- *Problema:* el backend corría en UTC dentro del contenedor Docker. En Argentina (UTC-3), después de las 21hs el ranking mostraba la fecha del día siguiente.
- *Causa raíz identificada por la IA:* `new Date().toISOString()` en el frontend retorna siempre UTC, no la hora local del usuario. El backend también necesitaba la zona horaria configurada explícitamente.
- *Solución:* implementó la función `localDateString()` en el frontend usando `getFullYear()`, `getMonth()`, `getDate()` del objeto Date local; y agregó `TZ=America/Argentina/Buenos_Aires` + `-Duser.timezone=America/Argentina/Buenos_Aires` en el entorno Docker y el ENTRYPOINT del Dockerfile.

**Bug de constraint en PostgreSQL**
- *Problema:* el DataSeeder crasheaba al intentar guardar registros con `Escala.ROOKIE`, devolviendo un error de violación de constraint.
- *Causa raíz identificada por la IA:* `spring.jpa.hibernate.ddl-auto=update` no modifica constraints CHECK existentes, solo agrega columnas y tablas nuevas. El constraint original solo incluía `RX` y `SCALED`.
- *Solución:* generó los comandos `ALTER TABLE` específicos para eliminar el constraint antiguo y agregar uno nuevo que incluía `ROOKIE`.

**Bug de racha con estado ABANDONADO**
- *Problema:* al abandonar el WOD del día, la racha continuaba activa mostrando los días anteriores, porque el cálculo filtraba solo por COMPLETADO e ignoraba si hoy hubo un abandono.
- *Causa raíz identificada por la IA:* el código aplicaba la "tolerancia de un día" (si el último COMPLETADO fue ayer, la racha sigue activa hasta medianoche) sin verificar si hoy ya existía un registro ABANDONADO que invalidara esa tolerancia.
- *Solución:* refactorizó `calcularRacha()` para verificar primero si existe un registro ABANDONADO con fecha de hoy, y en ese caso retornar `rachaActual = 0` de inmediato antes de evaluar la cadena de días consecutivos.

**Bug de actualización reactiva del widget de racha**
- *Problema:* después de completar un WOD, el `RachaWidget` seguía mostrando el valor anterior hasta que el usuario recargaba la página manualmente.
- *Causa raíz identificada por la IA:* el `useEffect` del componente tenía array de dependencias vacío `[]`, lo que hace que React solo ejecute el efecto una vez al montar el componente. Cambiar el `key` prop causaba un desmontaje/remontaje que podía no procesarse correctamente con el batching automático de React 18.
- *Solución:* agregó una prop `refreshTrigger: number` al componente con dependencia en el `useEffect`, y un estado `rachaKey` en `PizarraPage` que se incrementa después de cada operación de completar o resetear.

### 3.4 Ajustes de interfaz y UX

A lo largo del desarrollo surgieron múltiples pedidos de mejora de interfaz que Claude Code implementó directamente sobre el código existente:

- Colapso por defecto del detalle del WOD en la Pizarra, con botón estilizado diferenciado según estado (expandido / colapsado)
- Acordeón en el historial para expandir el detalle de cada WOD: escala, tiempo, estado, nota, descripción y bloques del WOD
- Botones "Limpiar filtros" en ranking diario y mensual con fondo rojo sólido para mayor visibilidad
- Redirección post-login condicionada por rol: atleta → `/pizarra`, coach → `/gestion`
- Formato de hora local en el ranking diario usando fechas calculadas con métodos del objeto Date (no con `toISOString()`)
- Eliminación de íconos emoji en botones de acción para una interfaz más limpia

---

## 4. Flujo de trabajo adoptado

```
1. CONTEXTO
   Entregar requerimientos del sistema a Claude Code
         ↓
2. DOCUMENTAR
   Generar knowledge-base: historias de usuario, reglas de negocio,
   diagrama de clases, flujos extremo a extremo, decisiones de diseño
         ↓
3. AUDITAR
   Pedir revisión de consistencia entre documentos;
   Claude identifica y corrige brechas de trazabilidad
         ↓
4. PROPONER  (/opsx:propose)
   Claude genera propuesta, diseño técnico y lista de tareas del change
         ↓
5. REVISAR
   El equipo revisa y aprueba los artefactos antes de implementar
         ↓
6. IMPLEMENTAR  (/opsx:apply)
   Claude implementa las tareas con ciclo TDD activo:
   test en rojo → implementación mínima → refactor
         ↓
7. VALIDAR
   Prueba manual de los flujos críticos en el entorno local Docker
         ↓
8. ARCHIVAR  (/opsx:archive)
   Sincronizar specs actualizados y cerrar el change
```

Este ciclo se repitió para cada módulo del sistema. Cada funcionalidad nueva siguió el mismo recorrido: documentar primero, implementar después, validar al final.

---

## 5. Lecciones aprendidas

### 5.1 La documentación previa es inversión, no burocracia

El principal aprendizaje del proyecto es que **el tiempo invertido en documentar con IA antes de codificar se recupera multiplicado durante la implementación**. Al tener el diagrama de clases detallado, los DTOs definidos y las reglas de negocio escritas, Claude Code podía generar código correcto sin necesidad de repreguntar ni inventar comportamientos.

En los momentos en que se intentó saltear este paso — implementar directamente un feature sin documentarlo primero — aparecieron inconsistencias que luego requirieron más tiempo para resolverse que si se hubiera documentado desde el inicio.

### 5.2 La IA no reemplaza el criterio técnico, lo amplifica

La IA cometió errores. En un momento sugirió guardar el JWT en una cookie `HttpOnly`, lo cual es correcto desde el punto de vista de seguridad, pero incompatible con la arquitectura CORS del proyecto sin un backend proxy intermedio. Fue necesario entender la restricción técnica para poder evaluar y rechazar la sugerencia.

En otro caso, la IA propuso configurar refresh tokens con rotación automática cuando el alcance académico del proyecto no lo requería.

**Aprendizaje:** tratar las respuestas de la IA como propuestas de un colega experimentado, no como verdades absolutas. Revisar siempre el output antes de aplicarlo al codebase, especialmente en decisiones de seguridad y arquitectura.

### 5.3 El contexto de sesión es un recurso finito

Las conversaciones largas con Claude Code acumulan contexto hasta un límite. Cuando el contexto se comprimía, la IA perdía el hilo de decisiones tomadas anteriormente y en ocasiones proponía soluciones ya descartadas o inconsistentes con el estado actual del código.

**Aprendizaje:** usar el sistema de memoria persistente del orquestador para guardar decisiones importantes al cierre de cada sesión. Hacer commits frecuentes para que `git log` y `git diff` sean fuentes de verdad recuperables en la sesión siguiente.

### 5.4 Las iteraciones de auditoría son tan valiosas como la generación inicial

Las sesiones donde se pidió explícitamente "revisá este archivo y decime qué está mal" resultaron en los refinamientos más importantes del proyecto. La IA detectó:
- Historias de usuario que referenciaban funcionalidades sin reglas de negocio asociadas
- Endpoints en el diagrama de clases sin criterios de aceptación documentados
- Criterios de aceptación desactualizados respecto a los DTOs reales de la implementación

**Aprendizaje:** incorporar una revisión de consistencia como paso explícito del flujo de trabajo, no solo al inicio del proyecto sino al incorporar cada feature nueva.

### 5.5 La IA tiende a proponer soluciones más complejas de lo necesario

En varias ocasiones Claude propuso soluciones con más capas de las necesarias para el alcance del proyecto: sistemas de refresh tokens, caché en memoria, abstracciones de repositorio adicionales. Fue necesario aclarar explícitamente el contexto académico y las restricciones del plan gratuito de despliegue para que las propuestas fueran apropiadas.

**Aprendizaje:** incluir siempre en el prompt el scope del proyecto, las restricciones técnicas y el contexto de uso. Frases como "proyecto académico, plan gratuito, sin paginación, usuario único concurrente" reducen significativamente la complejidad de las propuestas.

### 5.6 Git como red de seguridad al trabajar con IA

Trabajar con una IA que modifica archivos directamente en el sistema de archivos requiere tener git en buen estado permanentemente. En varias iteraciones, la IA modificó secciones incorrectas de un archivo al hacer un refactor; el `git diff` y el `git restore` permitieron detectar y revertir los cambios no deseados sin perder trabajo previo.

**Aprendizaje:** hacer commits antes de iniciar cada sesión de modificaciones con IA, especialmente en refactors que tocan múltiples archivos. El historial de commits es la única fuente de verdad confiable cuando la IA pierde el contexto.

### 5.7 Qué prompts funcionaron mejor

Los prompts más efectivos fueron los que combinaban tres elementos: descripción del problema, comportamiento esperado vs. comportamiento actual, y restricciones conocidas.

| Tipo de prompt | Efectividad | Ejemplo |
|---------------|-------------|---------|
| Problema + comportamiento esperado vs. actual | Alta | "Al abandonar el WOD la racha debería cortarse. Actualmente sigue activa porque el cálculo ignora los ABANDONADO y toma el día anterior como más reciente" |
| Auditoría con criterio específico | Alta | "Revisá la lógica de `calcularRacha()` y decime si hay algún caso borde donde un ABANDONADO no corte la racha correctamente" |
| Implementación referenciando documentación existente | Alta | "Implementá el endpoint `POST /api/wods/{id}/completar` respetando las reglas RN-08.x ya documentadas" |
| Pedido sin contexto ni restricciones | Baja | "Hacé el backend" |
| Múltiples objetivos en un solo mensaje | Media | Mejor dividir en un pedido por objetivo; la IA pierde calidad al intentar resolver varias cosas simultáneamente |

---

## 6. Reflexión final

El desarrollo de WOD Board demostró que la IA es más efectiva como **multiplicador de productividad** que como sustituto del desarrollador. Las decisiones de arquitectura — JWT stateless, `204 No Content` para WOD ausente, cascada `ALL` con `orphanRemoval` en la relación Wod → WodCompletado, tolerancia de un día en la racha activa — requirieron comprensión técnica del equipo para ser evaluadas y aceptadas; la IA aceleró enormemente su documentación e implementación.

La mayor transformación fue metodológica: pasar de "escribir código y documentar después" a "documentar con IA y escribir código sobre esa base". Esta inversión en la fase de diseño evitó retrabajo, mantuvo la consistencia entre todos los artefactos del proyecto y produjo una documentación técnica de calidad en una fracción del tiempo que habría llevado hacerlo manualmente.

El resultado concreto: una aplicación web completa con autenticación por roles, lógica de negocio no trivial (rachas, rankings, estadísticas), despliegue en la nube con CI/CD automático y documentación técnica completa, construida por un equipo pequeño en el tiempo de un trabajo práctico académico.

---

*Informe técnico — WOD Board · Gestión de Software 2026*  
*Federico Frankenberger · Guadalupe Maricchiolo · Miguel Barrera · Emilia Barros*
