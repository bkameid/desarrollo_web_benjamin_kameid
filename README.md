# CC5002 - Desarrollo de Aplicaciones Web: Tarea 4
**Estudiante:** Benjamín Kameid  
**Profesor:** José Urzúa  
**Semestre:** Primavera 2026  

---

## 1. Descripción General del Proyecto

Esta aplicación corresponde a la **Tarea 4** del curso CC5002, en la cual se implementan nuevas funcionalidades sobre la plataforma de la **Unión de Ornitólogos de Chile** utilizando el framework **Spring Boot** (Java 27 / JPA / Hibernate) en el backend y **JavaScript Asíncrono (Fetch API)** en el cliente.

### Nuevas Funcionalidades Principales:
1. **Buscador de Avistamientos en Tiempo Real**:
   - Interfaz con un único `<input type="text">` de búsqueda.
   - Al comenzar a escribir, se realiza automáticamente la búsqueda asíncrona hacia el backend.
   - Filtra avistamientos cuyo **nombre de ave**, **nombre de voluntario** o **nombre de comuna** contenga los caracteres ingresados (búsqueda insensible a mayúsculas y acentos/tildes).
   - En caso de no haber resultados, muestra un mensaje amigable y claro.
   - Muestra para cada resultado: **nombre del voluntario**, **día del avistamiento** (formato `DD-MM-YYYY`), **nombre del ave** y **nombre de comuna**.
   - **Destaca visualmente el texto coincidente** en los campos correspondientes usando el elemento semántico `<mark>`.

2. **Sistema de Evaluación y Notas de Avistamientos**:
   - Cada tarjeta de avistamiento presenta el campo **"Nota"**, el cual muestra `"-"` si no ha sido evaluado aún, o la **nota promedio** calculada si ya posee calificaciones.
   - Opción **"Evaluar"** (botón) que despliega una interfaz modal intuitiva para calificar el avistamiento.
   - El usuario selecciona una nota **entera entre 1 y 7** (ambos inclusive).
   - Al confirmar, se envía la nota asíncronamente mediante `fetch` (POST) al backend y se almacena en la tabla `nota` (según `tabla-nota.sql`).
   - Se asegura la validación estricta de notas válidas (enteros del 1 al 7) tanto en el frontend como en el backend.
   - El backend recalcula el promedio y el frontend actualiza dinámicamente la nota promedio en pantalla sin recargar la página.

---

## 2. Decisiones de Diseño e Implementación (Mini Entrevista)

### Backend (Spring Boot + Java + JPA):
- **Arquitectura N-Tier (Capas)**:
  - **Models / Entities (`models/`)**: Entidades JPA (`Ave`, `Region`, `Comuna`, `Voluntario`, `Avistamiento`, `Registro`, `Nota`). Mapeadas contra la base de datos relacional `tarea2`.
  - **Repositories (`repositories/`)**: Interfaces que extienden `JpaRepository` con consultas personalizadas en JPQL (`buscarPorTermino`, `calcularPromedioPorAvistamientoId`).
  - **DTOs (`dto/`)**: Clases `AvistamientoDTO`, `NotaRequestDTO` y `NotaResponseDTO`. Permiten desacoplar las entidades de la capa web, evitando ciclos de serialización JSON y controlando exactamente la información expuesta.
  - **Services (`services/`)**: `AvistamientoService` encapsula la lógica de negocio, transacciones (`@Transactional`), formateo de fechas y extracción de comunas.
  - **Controllers (`controllers/`)**:
    - `ApiController`: Endpoints REST (`/api/avistamientos/buscar` y `/api/avistamientos/{id}/evaluar`) que consumen y devuelven JSON.
    - `AppController`: Controlador MVC que sirve las vistas Thymeleaf (`/`, `/buscador`, `/avistamientos`, etc.).

- **Validación Backend**:
  - Uso de anotaciones de Jakarta Validation (`@NotNull`, `@Min(1)`, `@Max(7)`) en `NotaRequestDTO` y en la entidad `Nota`.
  - Doble verificación en el servicio lanzando `IllegalArgumentException` si la nota recibida no es un entero entre 1 y 7.

- **Manejo de la Comuna**:
  - En el modelo original de la base de datos de Tarea 2, el campo `lugar` de `avistamiento` contiene cadenas con formato `"Comuna, Región"` (ej. `"Vitacura, metropolitana"`, `"Temuco, La Araucanía"`).
  - El sistema extrae la comuna del avistamiento a partir de `lugar` (segmento previo a la coma), con fallback a la comuna del voluntario si estuviese vacío. La consulta JPQL busca coincidencias tanto en `lugar` como en la comuna asociada.

### Frontend (JavaScript + CSS3 + HTML5):
- **Llamadas Asíncronas (Fetch API)**:
  - Se utilizó la **Fetch API nativa** con sintaxis moderna `async/await`, promesas y manejo de excepciones con `try/catch`.
  - Ventajas frente a `XMLHttpRequest`: código más legible, estructurado y moderno, sin necesidad de librerías externas pesadas.
- **Búsqueda Automática con Debouncing**:
  - Para no saturar el servidor con una petición por cada pulsación de tecla, se implementó un mecanismo de *debounce* de 250 ms.
- **Destacado de Texto (Highlighting)**:
  - Función `highlightMatch`: normaliza tildes y diacríticos (ej. si el usuario busca `"bailarin"`, destaca `"Bailarín"`).
  - Para evitar ataques XSS, primero se escapan los caracteres HTML y luego se envuelve la coincidencia en la etiqueta semántica `<mark>`.
- **Validación Frontend**:
  - Validación de selección obligatoria y verificación de número entero en el rango `[1, 7]` antes de disparar la petición HTTP.
- **Estándares W3C**:
  - Todo el HTML5 (`buscador.html`) y CSS (`buscador.css`) ha sido construido respetando estrictamente los estándares W3C (etiquetas semánticas, metadatos, textos alternativos en imágenes, jerarquía de encabezados y atributos de accesibilidad ARIA).

---

## 3. Estructura de la Base de Datos

La aplicación utiliza la base de datos MySQL `tarea2`. La tabla para almacenar las evaluaciones fue creada a partir de `tabla-nota.sql`:

```sql
CREATE TABLE IF NOT EXISTS `tarea2`.`nota` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `avistamiento_id` INT NOT NULL,
  `nota` INT NOT NULL,
  PRIMARY KEY (`id`),
  INDEX `fk_nota_avistamiento1_idx` (`avistamiento_id` ASC),
  CONSTRAINT `fk_nota_avistamiento1`
    FOREIGN KEY (`avistamiento_id`)
    REFERENCES `tarea2`.`avistamiento` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;
```

---

## 4. Endpoints de la API REST

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/avistamientos/buscar?q={termino}` | Retorna lista en formato JSON de avistamientos que coinciden con el término en ave, voluntario o comuna. |
| `POST` | `/api/avistamientos/{id}/evaluar` | Agrega una nota (1-7) al avistamiento con ID `{id}` y retorna el nuevo promedio recalculado. Cuerpo: `{"nota": 6}`. |

---

## 5. Instrucciones de Compilación y Ejecución

### Prerrequisitos:
- Java JDK 17 o superior (desarrollado y probado con Java 27).
- Servidor MySQL ejecutándose en `localhost:3306` con la base de datos `tarea2`.
- Usuario: `cc5002` | Contraseña: `programacionweb`.

### Pasos para Ejecutar:
1. Navegar a la carpeta del proyecto Spring Boot:
   ```bash
   cd UnionOrnitologo
   ```
2. Ejecutar los tests unitarios e integrados:
   ```bash
   ./mvnw test
   ```
3. Iniciar la aplicación web:
   ```bash
   ./mvnw spring-boot:run
   ```
4. Abrir el navegador en:
   ```
   http://localhost:8080/buscador
   ```
   (o directamente `http://localhost:8080/`).
