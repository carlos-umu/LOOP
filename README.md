# Loop - Gestión de Proyectos y Tareas

## Descripción del Proyecto
Loop es una aplicación para la gestión de proyectos y tareas basada en tableroso. El sistema permite a los usuarios organizar su trabajo mediante tableros, listas y tareas, fomentando la productividad y el trabajo en equipo.

El proyecto está diseñado e implementado siguiendo **Domain-Driven Design (DDD)** y **Arquitectura Hexagonal**, asegurando una alta mantenibilidad, escalabilidad y un código limpio. Consta de un backend robusto en Java con Spring Boot y una interfaz gráfica de escritorio en JavaFX.

## Características Principales
- **Gestión de Tableros:** Creación, edición y eliminación de tableros privados o compartidos a través de URLs únicas.

- **Listas de Tareas (Columnas):** Organización del flujo de trabajo con reglas configurables (ej. límite de tareas por lista, flujo secuencial obligatorio para tarjetas).

- **Tarjetas Dinámicas:** 
  - Tarjetas simples para anotaciones y tareas.
  - Tarjetas con *Checklists* para tareas compuestas.
  - Asignación de etiquetas personalizadas (con colores) para clasificación y rápido filtrado.

- **Trazabilidad:** Historial completo de acciones en cada tablero (trazas de movimientos y cambios realizados por los usuarios).

- **Control de Acceso y Bloqueo:** Posibilidad de bloquear temporalmente un tablero, restringiendo la adición de nuevas tarjetas pero permitiendo el movimiento de las existentes.

- **Plantillas (Templates):** Creación rápida de tableros a partir de plantillas predefinidas mediante ficheros YAML.

- **Autenticación:** Sistema de login seguro basado en el envío de un código de acceso temporal por correo electrónico (OTP con validez de 5 minutos).

## Arquitectura y Tecnologías
La aplicación se divide en dos módulos principales gestionados con **Maven**:
1. **`trello-api` (Backend):** Desarrollado con **Java** y **Spring Boot**. Expone una API REST, manejando la persistencia mediante **JPA**.

2. **`trello-gui-javafx` (Frontend):** Cliente nativo de escritorio desarrollado con **JavaFX**, encargado de consumir la API REST.

### Patrones y Diseño (DDD + Arquitectura Hexagonal)
El núcleo de la aplicación (`domain`) garantiza que la lógica de negocio resida de forma pura en el centro del hexágono:

- **Dominio y Reglas de Negocio:** Encapsuladas en agregados, entidades y *Value Objects*. 

- **Puertos de Entrada (Input Ports):** Casos de uso implementados en la capa `application` (Ej: `TableroService`, `UsuarioService`).

- **Puertos de Salida (Output Ports):** Contratos e interfaces para la persistencia y servicios externos.

- **Adaptadores (Adapters):** 
  - *Primarios (Entrada):* Controladores REST (`TableroEndpoint`, `UsuarioEndpoint`).

  - *Secundarios (Salida):* Implementaciones de JPA (Repositorios y Entidades JPA), envíos de email y lector YAML de plantillas.

## Estructura de Clases Relevantes

### 1. Capa de Dominio (`pds.loop.domain`)
El corazón de la aplicación contiene la lógica de negocio, validaciones y modelos.

#### Modelo Principal (`pds.loop.domain.model`)
- **`Tablero`**: Entidad raíz (Aggregate Root) que contiene listas y tarjetas. Gestiona su propio historial y aplica reglas de negocio .

- **`ColumnaTareas`**: Entidad que representa una lista de tareas dentro del tablero, con reglas de límites y requerimientos de flujo.

- **`Tarea` / `TareaSimple` / `TareaChecklist`**: Representación polimórfica de las tarjetas en el sistema.

- **`ItemChecklist`**: Elementos individuales que conforman una `TareaChecklist`.

- **`Etiqueta`**: Clasificadores para las tarjetas.

- **`Usuario`**, **`Email`**, **`DetallesCodigo`**: Gestión de usuarios y *Value Objects* para autenticación segura.

- **`PlantillaTablero`**, **`ColumnaPlantilla`**, **`TareaPlantilla`**: Modelos estáticos usados para generar tableros mediante archivos YAML.

#### Puertos y Excepciones
- **Excepciones de Dominio:** `TableroBloqueadoException`, `LimiteTareasExcedidoException`, `CodigoExpiradoException`, entre otras.

- **Input Ports:** Contratos de servicio como `TableroService`.

- **Output Ports:** Contratos como `TableroRepository`, `UsuarioRepository`, `EmailSenderPort`, y `PlantillaRepository`.

### 2. Capa de Aplicación (`pds.loop.application`)
Orquesta los casos de uso recibiendo comandos/DTOs y delegando en el dominio.

- **`TableroServiceImpl`**: Lógica de creación de tableros, movimiento de tarjetas, y gestión de columnas.

- **`UsuarioServiceImpl`**: Lógica de generación de OTPs, login de usuarios y verificación de correos.

### 3. Capa de Adaptadores (`pds.loop.adapters`)

- **REST (`adapters.rest`):** Controladores de entrada como `TableroEndpoint` y `UsuarioEndpoint`.

- **JPA (`adapters.jpa`):** Entidades de base de datos (`TableroEntity`, `TareaEntity`, etc.) y adaptadores de repositorio (ej. `TableroRepositoryImpl`).

- **Infraestructura Externa:** `EmailSenderAdapter` para comunicaciones SMTP y `PlantillaRepositoryImpl` para la lectura YAML.

### 4. Interfaz Gráfica (Cliente JavaFX)
Ubicada en `codigo/trello-gui-javafx`, gestiona la interacción.

- **Cliente API (`pds.loop.view.client`):** `TableroApiClient` para interactuar con el backend usando DTOs (`TableroDtoResponse`, etc.).

- **Controladores de Vista (`pds.loop.view.*`):** Clases que manejan las ventanas de la UI (`VentanaPrincipalController`, etc.).

- **Gestión de Componentes:** `SceneManager` para navegar entre pantallas de manera fluida.

## Requisitos e Instalación

- **Java Development Kit (JDK):** Versión 17 o superior.

- **Maven:** Para compilar, testear y construir el proyecto.

- **Base de Datos:** Preparado por defecto para funcionar y ser persistido según la configuración de los perfiles (`application.properties` o `application-bd.properties`).

## Ejecución del Proyecto

El sistema está compuesto por dos módulos principales que deben iniciarse de forma secuencial para garantizar la correcta conexión del cliente con el servidor. Sigue estos pasos en orden:

1. **Iniciar el Backend (`loop-core`):** Dirígete al módulo del backend, busca la clase `LoopApplication` y ejecuta su método `main`. Esto levantará el servidor de Spring Boot y dejará la API REST lista para recibir peticiones.
2. **Iniciar el Frontend (`loop-gui`):** Una vez que el backend esté completamente arrancado, ve al módulo de la interfaz gráfica, busca la clase `UILoop` y ejecuta su método `main`. Esto desplegará la ventana inicial de JavaFX de la aplicación.

## Flujo de Uso de la Aplicación

El acceso e interacción con el sistema sigue un flujo intuitivo y enfocado en la seguridad:

1. **Acceso al Sistema (Login):** Al iniciar la interfaz gráfica, la aplicación muestra la pantalla de acceso. El usuario debe introducir su correo electrónico institucional (el sistema valida que pertenezca exclusivamente al dominio `@um.es`) y solicitar el código de acceso.
2. **Verificación de Identidad:** El sistema envía un código de 6 dígitos al correo proporcionado. El usuario debe introducirlo en la pantalla de verificación para validar su identidad. *Nota: Por motivos de seguridad, este código caduca automáticamente a los 5 minutos.*
3. **Selección de Tableros (Dashboard):** Una vez autenticado, el usuario accede a su panel personal. En esta vista se muestran todos los tableros vinculados a su cuenta, permitiendo abrir uno existente o crear un nuevo tablero mediante plantillas o desde cero.
4. **Pantalla Principal (Workspace):** Al entrar a un tablero, se despliega el espacio de trabajo completo. Desde aquí, el usuario puede gestionar columnas, crear y mover tarjetas, aplicar etiquetas personalizadas, interactuar con el panel de control lateral y visualizar el registro (log) de acciones en tiempo real.

## Pruebas y Calidad de Código

El proyecto cuenta con una batería de pruebas de software:

- **Test de Arquitectura Hexagonal:** Validaciones para asegurar que el dominio no conoce la infraestructura (`ArquitecturaHexagonalTest`).

- **Pruebas Unitarias y de Integración:** Verificación exhaustiva de entidades (`TableroTest`), casos de uso (`TableroServiceImplTest`), y repositorios  (`TableroRepositoryIntegrationTest`).


## Equipo y Créditos
*Este proyecto ha sido desarrollado como trabajo práctico.*
- **[Carlos Pérez Pérez]** - *[carlos.p.p@um.es]*
- **[Andrés Muñoz Pérez]** - *[andres.m.p@um.es]*
- **[Pablo Meroño Herranz]** - *[pablo.meronoh@um.es]*

[Haz clic aquí para ver el detalle de la participación de cada miembro del equipo (CREDITOS.md)](CREDITOS.md)

*Profesor Responsable:*
- **[Jesús Sánchez Cuadrado]** - *[jesusc@um.es]*
  

## Documentación:
El proyecto ha sido abordado en distintas asignaturas, tiene distintos documentos con ejemplos de especificación de requisitos y una planificación:

- [Diagrama de Gantt](Documentacion/Documento_Microsoft_Project_Diagrama_De_Gantt.pdf)

- [Requisitos Azure DevOps](Documentacion/Documento_Requisitos_Extendido_AzureDevOps.pdf)

- [Requisitos DOORS](Documentacion/Documento_Requisitos_Extendido_DOORS.pdf)

- [Metodología Scrum](Documentacion/Metodologia_Scrum_Utilizada.pdf)
