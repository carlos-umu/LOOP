# Créditos del Proyecto - Participación del Equipo

Este documento detalla la contribución de cada miembro del grupo en el desarrollo del proyecto, sirviendo como referencia para la valoración de la participación individual.

---

## 🟧 Carlos

### ⬛ Backend

* Desarrollo de la funcionalidad de **Tablero, Columnas, Tareas y Etiquetas (CRUD)**:

  * **Adaptador de Entrada:** Implementación de `TableroEndpoint`, `ColumnaTareaEndpoint` y `TareaEndpoint` (API REST) *(Ref: commits [afc4621](https://github.com/AM4RIN/Proyecto-PDS/commit/afc4621), [9403101](https://github.com/AM4RIN/Proyecto-PDS/commit/9403101), [c552299](https://github.com/AM4RIN/Proyecto-PDS/commit/c552299), [2ff3d0e](https://github.com/AM4RIN/Proyecto-PDS/commit/2ff3d0e))*.

  * **Puerto de Entrada y Lógica de Aplicación:** Estructuración e implementación de `TableroService` y `TableroServiceImpl` *(Ref: commits [5b5bead](https://github.com/AM4RIN/Proyecto-PDS/commit/5b5bead), [eed2283](https://github.com/AM4RIN/Proyecto-PDS/commit/eed2283))*.

  * **Capa de Persistencia y Mapeo:** Definición e implementación de repositorios, entidades JPA y refactorización limpia de la arquitectura (paquetes model, ports, adapters) *(Ref: commits [e029119](https://github.com/AM4RIN/Proyecto-PDS/commit/e029119), [1f42c42](https://github.com/AM4RIN/Proyecto-PDS/commit/1f42c42), [65627a2](https://github.com/AM4RIN/Proyecto-PDS/commit/65627a2), [dc60c38](https://github.com/AM4RIN/Proyecto-PDS/commit/dc60c38))*.

### 🟥 Configuración

* **Gestión de Perfiles:** Implementación de un sistema flexible de persistencia para alternar entre base de datos real y ejecución en memoria (`application-bd.properties`, `application-mem.properties`, etc.) *(Ref: commit [8f03175](https://github.com/AM4RIN/Proyecto-PDS/commit/8f03175))*.

### ⬜ Frontend

* **Comunicación:** Desarrollo del `TableroApiClient` y estructuración del paquete de cliente y autenticación para la gestión de la lógica de red *(Ref: commit [67d44cf](https://github.com/AM4RIN/Proyecto-PDS/commit/67d44cf))*.

* **Desarrollo de Interfaz (FXML y Controllers):** Implementación completa de la lógica de control y diseño visual de las siguientes ventanas *(Ref: commits [2af3d78](https://github.com/AM4RIN/Proyecto-PDS/commit/2af3d78), [ac27e26](https://github.com/AM4RIN/Proyecto-PDS/commit/ac27e26), [26d2e83](https://github.com/AM4RIN/Proyecto-PDS/commit/26d2e83))*:

  * Gestión de un Tablero: `VentanaPrincipal` y filtros *(Ref: commit [53a76de](https://github.com/AM4RIN/Proyecto-PDS/commit/53a76de))*.

  * Gestión de Etiquetas: Crear, listar y editar etiquetas *(Ref: commits [0e4718e](https://github.com/AM4RIN/Proyecto-PDS/commit/0e4718e), [cd85c1b](https://github.com/AM4RIN/Proyecto-PDS/commit/cd85c1b))*.

  * Gestión de Tareas y Tableros: Edición de tareas y tableros *(Ref: commits [f903a29](https://github.com/AM4RIN/Proyecto-PDS/commit/f903a29), [26d2e83](https://github.com/AM4RIN/Proyecto-PDS/commit/26d2e83))*.

* **Recursos y UX:**

  * Implementación del tema visual `theme-glass-dark.css` y refactorización de estilos *(Ref: commit [b7918c1](https://github.com/AM4RIN/Proyecto-PDS/commit/b7918c1))*.

  * Integración y gestión de todos los iconos de la aplicación *(Ref: commit [b6fc1ed](https://github.com/AM4RIN/Proyecto-PDS/commit/b6fc1ed))*.

  * Ajustes de experiencia de usuario como pantalla completa dinámica en el `SceneManager` y control de popups *(Ref: commits [5712239](https://github.com/AM4RIN/Proyecto-PDS/commit/5712239), [686f5e3](https://github.com/AM4RIN/Proyecto-PDS/commit/686f5e3))*.

### 🟩 Documentación y Control de Calidad

* **Documentación:** Redacción, estructura y actualización continua del archivo `README.md` del proyecto, incluyendo enlaces a la documentación oficial *(Ref: commits [e529f0e](https://github.com/AM4RIN/Proyecto-PDS/commit/e529f0e), [6334106](https://github.com/AM4RIN/Proyecto-PDS/commit/6334106), [7d3af57](https://github.com/AM4RIN/Proyecto-PDS/commit/7d3af57))*.

* **Control de Calidad:** Testeo manual exhaustivo de todos los endpoints mediante **Postman** en las fases iniciales y de desarrollo *(Ref: commits [afc4621](https://github.com/AM4RIN/Proyecto-PDS/commit/afc4621), [9403101](https://github.com/AM4RIN/Proyecto-PDS/commit/9403101))*.
---

## 🟦 Andrés

### ⬛ Backend y Arquitectura

* **Refactorización DDD:** Reestructuración del dominio para cumplir con los principios de *Domain-Driven Design*, centralizando la lógica en el agregado `Tablero`. *(Ref: commits [51efaca](https://github.com/AM4RIN/Proyecto-PDS/commit/51efaca), [1dafda9](https://github.com/AM4RIN/Proyecto-PDS/commit/1dafda9))*
* **Lógica de Negocio Avanzada:**
  * Implementación y mejora del sistema de **plantillas** y funciones de **compartir e importar** tableros. *(Ref: commits [5ca6feb](https://github.com/AM4RIN/Proyecto-PDS/commit/5ca6feb), [d9f3b09](https://github.com/AM4RIN/Proyecto-PDS/commit/d9f3b09))*
  * Desarrollo de la lógica de gestión de tareas (marcar/desmarcar, reordenamiento de columnas y herencia de tipos de tareas). *(Ref: commits [40caf6a](https://github.com/AM4RIN/Proyecto-PDS/commit/40caf6a), [7ee8906](https://github.com/AM4RIN/Proyecto-PDS/commit/7ee8906), [19fccc9](https://github.com/AM4RIN/Proyecto-PDS/commit/19fccc9))*
  * Refactorización de `TableroServiceImpl` para eliminar duplicidad de código y mejorar la delegación de responsabilidades. *(Ref: commits [4fad7e1](https://github.com/AM4RIN/Proyecto-PDS/commit/4fad7e1), [852efe4](https://github.com/AM4RIN/Proyecto-PDS/commit/852efe4))*
* **DTOs y API:** Rediseño y corrección de la jerarquía de DTOs (`TareaDtoResponse`, `TableroDtoResponse`, etc.) y sus implicaciones en la capa de servicios (Ref: commits [3b531eb](https://github.com/AM4RIN/Proyecto-PDS/commit/3b531eb), [5503a74](https://github.com/AM4RIN/Proyecto-PDS/commit/5503a74), [c6a594f](https://github.com/AM4RIN/Proyecto-PDS/commit/c6a594f))

### ⬜ Frontend

* **Diseño de Interfaz Base:** Creación y prototipado inicial de la arquitectura visual de la aplicación y la pizarra gráfica. *(Ref: commits [fecf2da](https://github.com/AM4RIN/Proyecto-PDS/commit/fecf2da), [412afd5](https://github.com/AM4RIN/Proyecto-PDS/commit/412afd5), [6f1786f](https://github.com/AM4RIN/Proyecto-PDS/commit/6f1786f))*
* **Desarrollo de Componentes:**
  * Implementación del `SceneManager` mediante el patrón **Singleton**. *(Ref: commit [f7ade44](https://github.com/AM4RIN/Proyecto-PDS/commit/f7ade44))*
  * Creación de ventanas dinámicas para compartir/importar tableros *(Ref: commit [0f17e85](https://github.com/AM4RIN/Proyecto-PDS/commit/0f17e85))*
  * Mejora de la experiencia de usuario (UX): gestión de cursores dinámicos, scroll horizontal en listas y corrección de errores visuales (GUI). *(Ref: commits [84a3429](https://github.com/AM4RIN/Proyecto-PDS/commit/84a3429), [f90b4f5](https://github.com/AM4RIN/Proyecto-PDS/commit/f90b4f5))*
* **Robustez:** Implementación de un sistema de manejo de excepciones visuales y logs para feedback del usuario. *(Ref: commits [445f58f](https://github.com/AM4RIN/Proyecto-PDS/commit/445f58f), [ac94236](https://github.com/AM4RIN/Proyecto-PDS/commit/ac94236))*

### 🟨 Calidad y Testing

* **Control de Deuda Técnica:** Limpieza de "code smells" y warnings de **SonarQube**, asegurando un código mantenible. *(Ref: commits [bf127e6](https://github.com/AM4RIN/Proyecto-PDS/commit/bf127e6), [6d4c6f6](https://github.com/AM4RIN/Proyecto-PDS/commit/6d4c6f6), [a2b33f4](https://github.com/AM4RIN/Proyecto-PDS/commit/a2b33f4))*
* **Testing Automatizado:**
  * Implementación exhaustiva de tests unitarios y de integración: `TableroServiceImplTest`, `UsuarioEndPointTest`, `TableroTest` y tests de dominio. *(Ref: commits [117028f](https://github.com/AM4RIN/Proyecto-PDS/commit/117028f), [594e4f5](https://github.com/AM4RIN/Proyecto-PDS/commit/594e4f5), [8696876](https://github.com/AM4RIN/Proyecto-PDS/commit/8696876))*
  * Desarrollo de pruebas específicas para casos límite (tableros duplicados o bloqueados, caducidad de códigos de seguridad, etc.). *(Ref: commits [bb85a8c](https://github.com/AM4RIN/Proyecto-PDS/commit/bb85a8c), [99d0a48](https://github.com/AM4RIN/Proyecto-PDS/commit/99d0a48))*
* **Documentación Técnica:** Apuntes de arquitectura y mantenimiento del archivo de seguimiento de cambios futuros. *(Ref: commits [c94630c](https://github.com/AM4RIN/Proyecto-PDS/commit/c94630c), [5284be9](https://github.com/AM4RIN/Proyecto-PDS/commit/5284be9))*

---

## 🟨 Pablo

### ⬛ Backend y Lógica de Negocio

* **Autenticación y Seguridad:**
  * Implementación completa del **flujo de login** del sistema. *(Ref: commits [3f9b22b](https://github.com/AM4RIN/Proyecto-PDS/commit/3f9b22b), [672749f](https://github.com/AM4RIN/Proyecto-PDS/commit/672749f))*
  * Desarrollo de la lógica de generación y envío de **códigos de acceso por correo electrónico**, incluyendo el manejo del tiempo de caducidad de los mismos. *(Ref: commit [6ddeb70](https://github.com/AM4RIN/Proyecto-PDS/commit/6ddeb70))*
* **Gestión de Tareas y Tableros:**
  * Desarrollo de toda la funcionalidad y lógica de negocio para soportar diferentes tipos de tareas (**Tareas Simples y Checklist**) *(Ref: commit [39ce13b](https://github.com/AM4RIN/Proyecto-PDS/commit/39ce13b))*.
  * Creación de nuevos endpoints, incluyendo la obtención de tableros vinculados a un email y la lógica de creación de nuevos tableros. *(Ref: commit[7318064](https://github.com/AM4RIN/Proyecto-PDS/commit/7318064))*.
  * Ajustes en la lógica de negocio, como el control de movimiento de columnas cuando un tablero se encuentra bloqueado *(Ref: commit [3e2c25a](https://github.com/AM4RIN/Proyecto-PDS/commit/3e2c25a))*.
* **Arquitectura y Plantillas:**
  * Implementación del sistema de **plantillas** en el backend. *(Ref: commit [6ddeb70](https://github.com/AM4RIN/Proyecto-PDS/commit/6ddeb70))*.
  * Refactorización y optimización integral de la arquitectura y la seguridad del sistema. *(Ref: commit [d83f0d3](https://github.com/AM4RIN/Proyecto-PDS/commit/d83f0d3))*.

### ⬜ Frontend

* **Sistema de Vistas y Estilos:**
  * Reestructuración completa del directorio de recursos (`resources`), separando de forma limpia `styles`, `images` y dividiendo las vistas (`view`) en módulos lógicos (`tablero`, `login`, `auxiliares`) *(Ref: commits [4a0a003](https://github.com/AM4RIN/Proyecto-PDS/commit/4a0a003), [da88b07](https://github.com/AM4RIN/Proyecto-PDS/commit/da88b07))*.
  * Refactorización del sistema de CSS: transición de "un CSS por ventana" a un sistema de **temas globales** mediante constantes, permitiendo aplicar el mismo estilo a toda la aplicación. *(Ref: commit [960f051](https://github.com/AM4RIN/Proyecto-PDS/commit/960f051))*.
  * Implementación de la funcionalidad para **cambiar de tema visual** de forma dinámica desde el botón de ajustes (engranaje) *(Ref: commit [960f051](https://github.com/AM4RIN/Proyecto-PDS/commit/960f051))*.
* **Desarrollo de Vistas (FXML y Controllers):**
  * Creación e implementación de las **ventanas de Login** (introducción de correo y validación de código de acceso). *(Ref: commit [3f9b22b](https://github.com/AM4RIN/Proyecto-PDS/commit/3f9b22b))*.
  * Desarrollo y funcionalidad de la `VentanaSelectableTablero` *(Ref: commit [7318064](https://github.com/AM4RIN/Proyecto-PDS/commit/7318064))*.
  * Implementación y estilización de las ventanas de edición (editar columna, editar tareas, etc.) *(Ref: commit [c09838f](https://github.com/AM4RIN/Proyecto-PDS/commit/c09838f))*.
* **Controladores Base:**
  * Adición de nuevos métodos de utilidad y uso en la clase `SceneManager` para optimizar la navegación entre ventanas *(Ref: commit [d83f0d3](https://github.com/AM4RIN/Proyecto-PDS/commit/d83f0d3))*.

### 🟨 Calidad y Testing

* **Control de Deuda Técnica:**
  * Limpieza profunda de código apoyada en herramientas de análisis estático (**SonarQube**), logrando la resolución de bugs y la eliminación de más de 55 *Code Smells* en una sola iteración *(Ref: commit [c630d03](https://github.com/AM4RIN/Proyecto-PDS/commit/c630d03))*.
* **Testing:**
  * Corrección de configuraciones y resolución de problemas de acceso a la base de datos en el entorno de tests *(Ref: commit [58a9b98](https://github.com/AM4RIN/Proyecto-PDS/commit/58a9b98))*.
  * Pruebas de integración del flujo de login y ajustes en tests de SonarQube *(Ref: commit [c630d03](https://github.com/AM4RIN/Proyecto-PDS/commit/c630d03))*.

---
