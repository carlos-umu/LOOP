# Créditos del Proyecto - Participación del Equipo

Este documento detalla la contribución de cada miembro del equipo: Carlos Pérez Pérez ([@carlos-umu](https://github.com/carlos-umu)), Andrés Marín Pérez ([@AM4RIN](https://github.com/AM4RIN)) y Pablo Meroño Herranz ([@Pablomh05](https://github.com/Pablomh05)).

---

## 🟧 Carlos

### ⬛ Backend

* Desarrollo de la funcionalidad de **Tablero, Columnas, Tareas y Etiquetas (CRUD)**:

  * **Adaptador de Entrada:** Implementación de `TableroEndpoint`, `ColumnaTareaEndpoint` y `TareaEndpoint` (API REST).

  * **Puerto de Entrada y Lógica de Aplicación:** Estructuración e implementación de `TableroService` y `TableroServiceImpl`.

  * **Capa de Persistencia y Mapeo:** Definición e implementación de repositorios, entidades JPA y refactorización limpia de la arquitectura (paquetes model, ports, adapters).

### 🟥 Configuración

* **Gestión de Perfiles:** Implementación de un sistema flexible de persistencia para alternar entre base de datos real y ejecución en memoria (`application-bd.properties`, `application-mem.properties`, etc.).

### ⬜ Frontend

* **Comunicación:** Desarrollo del `TableroApiClient` y estructuración del paquete de cliente y autenticación para la gestión de la lógica de red.

* **Desarrollo de Interfaz (FXML y Controllers):** Implementación completa de la lógica de control y diseño visual de las siguientes ventanas:

  * Gestión de un Tablero: `VentanaPrincipal` y filtros.

  * Gestión de Etiquetas: Crear, listar y editar etiquetas.

  * Gestión de Tareas y Tableros: Edición de tareas y tableros.

* **Recursos y UX:**

  * Implementación del tema visual `theme-glass-dark.css` y refactorización de estilos.

  * Integración y gestión de todos los iconos de la aplicación.

  * Ajustes de experiencia de usuario como pantalla completa dinámica en el `SceneManager` y control de popups.

### 🟩 Documentación y Control de Calidad

* **Documentación:** Redacción, estructura y actualización continua del archivo `README.md` del proyecto, incluyendo enlaces a la documentación oficial.

* **Control de Calidad:** Testeo manual exhaustivo de todos los endpoints mediante **Postman** en las fases iniciales y de desarrollo.
---

## 🟦 Andrés

### ⬛ Backend y Arquitectura

* **Refactorización DDD:** Reestructuración del dominio para cumplir con los principios de *Domain-Driven Design*, centralizando la lógica en el agregado `Tablero`.
* **Lógica de Negocio Avanzada:**
  * Implementación y mejora del sistema de **plantillas** y funciones de **compartir e importar** tableros.
  * Desarrollo de la lógica de gestión de tareas (marcar/desmarcar, reordenamiento de columnas y herencia de tipos de tareas).
  * Refactorización de `TableroServiceImpl` para eliminar duplicidad de código y mejorar la delegación de responsabilidades.
* **DTOs y API:** Rediseño y corrección de la jerarquía de DTOs (`TareaDtoResponse`, `TableroDtoResponse`, etc.) y sus implicaciones en la capa de servicios

### ⬜ Frontend

* **Diseño de Interfaz Base:** Creación y prototipado inicial de la arquitectura visual de la aplicación y la pizarra gráfica.
* **Desarrollo de Componentes:**
  * Implementación del `SceneManager` mediante el patrón **Singleton**.
  * Creación de ventanas dinámicas para compartir/importar tableros
  * Mejora de la experiencia de usuario (UX): gestión de cursores dinámicos, scroll horizontal en listas y corrección de errores visuales (GUI).
* **Robustez:** Implementación de un sistema de manejo de excepciones visuales y logs para feedback del usuario.

### 🟨 Calidad y Testing

* **Control de Deuda Técnica:** Limpieza de "code smells" y warnings de **SonarQube**, asegurando un código mantenible.
* **Testing Automatizado:**
  * Implementación exhaustiva de tests unitarios y de integración: `TableroServiceImplTest`, `UsuarioEndPointTest`, `TableroTest` y tests de dominio.
  * Desarrollo de pruebas específicas para casos límite (tableros duplicados o bloqueados, caducidad de códigos de seguridad, etc.).
* **Documentación Técnica:** Apuntes de arquitectura y mantenimiento del archivo de seguimiento de cambios futuros.

---

## 🟨 Pablo

### ⬛ Backend y Lógica de Negocio

* **Autenticación y Seguridad:**
  * Implementación completa del **flujo de login** del sistema.
  * Desarrollo de la lógica de generación y envío de **códigos de acceso por correo electrónico**, incluyendo el manejo del tiempo de caducidad de los mismos.
* **Gestión de Tareas y Tableros:**
  * Desarrollo de toda la funcionalidad y lógica de negocio para soportar diferentes tipos de tareas (**Tareas Simples y Checklist**).
  * Creación de nuevos endpoints, incluyendo la obtención de tableros vinculados a un email y la lógica de creación de nuevos tableros.
  * Ajustes en la lógica de negocio, como el control de movimiento de columnas cuando un tablero se encuentra bloqueado.
* **Arquitectura y Plantillas:**
  * Implementación del sistema de **plantillas** en el backend.
  * Refactorización y optimización integral de la arquitectura y la seguridad del sistema.

### ⬜ Frontend

* **Sistema de Vistas y Estilos:**
  * Reestructuración completa del directorio de recursos (`resources`), separando de forma limpia `styles`, `images` y dividiendo las vistas (`view`) en módulos lógicos (`tablero`, `login`, `auxiliares`).
  * Refactorización del sistema de CSS: transición de "un CSS por ventana" a un sistema de **temas globales** mediante constantes, permitiendo aplicar el mismo estilo a toda la aplicación.
  * Implementación de la funcionalidad para **cambiar de tema visual** de forma dinámica desde el botón de ajustes (engranaje).
* **Desarrollo de Vistas (FXML y Controllers):**
  * Creación e implementación de las **ventanas de Login** (introducción de correo y validación de código de acceso).
  * Desarrollo y funcionalidad de la `VentanaSelectableTablero`.
  * Implementación y estilización de las ventanas de edición (editar columna, editar tareas, etc.).
* **Controladores Base:**
  * Adición de nuevos métodos de utilidad y uso en la clase `SceneManager` para optimizar la navegación entre ventanas.

### 🟨 Calidad y Testing

* **Control de Deuda Técnica:**
  * Limpieza profunda de código apoyada en herramientas de análisis estático (**SonarQube**), logrando la resolución de bugs y la eliminación de más de 55 *Code Smells* en una sola iteración.
* **Testing:**
  * Corrección de configuraciones y resolución de problemas de acceso a la base de datos en el entorno de tests.
  * Pruebas de integración del flujo de login y ajustes en tests de SonarQube.

---
