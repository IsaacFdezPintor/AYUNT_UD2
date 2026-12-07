# Gestión de instancias de un ayuntamiento

## 1. Introducción y definición del problema

### 1.1. Descripción del problema

Un ayuntamiento recibe solicitudes de los ciudadanos que debe registrar y derivar a los departamentos responsables. La aplicación centraliza esta información para saber quién presentó cada solicitud, qué departamentos la tienen asignada y en qué estado se encuentra en cada uno.

### 1.2. Objetivo de la aplicación

La aplicación de escritorio, desarrollada en JavaFX, permite gestionar instancias municipales. El ciudadano puede registrarse, iniciar sesión, actualizar su perfil, presentar instancias y consultar sus solicitudes. Durante el alta de una instancia, el formulario permite seleccionar los departamentos destinatarios.

Cada departamento puede consultar las instancias que tiene asignadas y actualizar el estado y la observación de cada trámite. Cuando se aprueba una asignación, también se registra la fecha de aprobación.

## 2. Estructura de la base de datos

### 2.1. Definición de la estructura de la base de datos

La aplicación accede a la base de datos mediante JDBC. La conexión puede configurarse en modo embebido o a través de un servidor externo. El esquema contiene cuatro tablas: `Usuario`, `Instancia`, `Departamento` y `Gestiona`.

Un usuario puede presentar varias instancias y cada instancia pertenece a un único usuario. La relación entre `Usuario` e `Instancia` es de uno a muchos.

Una instancia puede tener varias asignaciones y un departamento puede tramitar varias instancias. Esta relación de muchos a muchos se representa mediante la tabla `Gestiona`. Su clave primaria compuesta, formada por `id_departamento` y `numero_registro`, impide duplicar la asignación de una instancia al mismo departamento.

![dL9VQzim47_NfpZwr8m4ia5UGYdL4dKpMvtCY_jgBlQj5hDFGP87fTrtdvmwYPQD5VOYxaw_Wz-Vkt4UhU_QHeXQLmIbjcL3mdtNl4EBBJIQoJ_k28prjH62s6l_21Uvwz1gSm7eOAZXIG2yWOerpE5UPekFChjyEnl1rTNwq_Lr-9nCmiEctLgA8TFfACofHTtyjZdjL_Cq-PAh_Nffs5jqn5ZKwEe8-sus6ucV9tO91rrSQjppEtO….png](../../../../Downloads/dL9VQzim47_NfpZwr8m4ia5UGYdL4dKpMvtCY_jgBlQj5hDFGP87fTrtdvmwYPQD5VOYxaw_Wz-Vkt4UhU_QHeXQLmIbjcL3mdtNl4EBBJIQoJ_k28prjH62s6l_21Uvwz1gSm7eOAZXIG2yWOerpE5UPekFChjyEnl1rTNwq_Lr-9nCmiEctLgA8TFfACofHTtyjZdjL_Cq-PAh_Nffs5jqn5ZKwEe8-sus6ucV9tO91rrSQjppEtO%E2%80%A6.png)
### Script SQL de la base de datos

```sql
CREATE DATABASE IF NOT EXISTS ayuntamiento
    CHARACTER SET utf8mb4;

USE ayuntamiento;

CREATE TABLE Usuario (
    dni VARCHAR(100) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    contrasena_hash VARCHAR(255) NOT NULL
);

CREATE TABLE Instancia (
    numero_registro INT AUTO_INCREMENT PRIMARY KEY,
    fecha_presentacion DATE NOT NULL,
    asunto VARCHAR(255) NOT NULL UNIQUE,
    contenido VARCHAR(255),
    dni_usuario VARCHAR(100) NOT NULL,
    FOREIGN KEY (dni_usuario) REFERENCES Usuario(dni)
);

CREATE TABLE Departamento (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    contrasena_hash VARCHAR(255) NOT NULL
);

CREATE TABLE Gestiona (
    id_departamento INT NOT NULL,
    numero_registro INT NOT NULL,
    estado ENUM('APROBADO', 'REVISANDO', 'PENDIENTE', 'CANCELADA')
        NOT NULL DEFAULT 'PENDIENTE',
    observacion VARCHAR(255),
    fecha_aprobacion DATE,
    PRIMARY KEY (id_departamento, numero_registro),
    FOREIGN KEY (id_departamento) REFERENCES Departamento(id),
    FOREIGN KEY (numero_registro) REFERENCES Instancia(numero_registro)
);
```
## 3. Diseño de la aplicación — Arquitectura MVC

### 3.1. Explicación del uso de MVC

La aplicación organiza el código mediante el patrón Modelo–Vista–Controlador.

- **Modelo.** Incluye las entidades `Usuario`, `Instancia`, `Departamento` y `Gestiona`, así como los DAO que guardan y recuperan los datos. `ConnectionBD` abre la conexión JDBC a partir de la configuración del archivo `connection.xml`.
- **Vista.** Los archivos FXML, ubicados en `resources`, definen los formularios, botones y tablas que utiliza cada perfil. La hoja `style.css` establece su presentación visual.
- **Controlador.** Los controladores JavaFX responden a las acciones de las pantallas, validan los datos introducidos, llaman a los DAO y actualizan la interfaz con los resultados.

### 3.2. Diagrama de clases

El diagrama muestra las clases principales y cómo se conectan con las vistas FXML.

![fLRRRXit47tVho3qfBIEaRuAXP6rfIGgV17i9aXH5C68EvQcsILLaglc0dzLFw4_LcgrMSrwbZA2-aNUcSCpmpCaPrxw02xKLPa52YMgAS7AGGMgGALByEZZVwNAFzScG4LeWityHp8RYAW6uVCG72thW7DjpHrzGVKYMrDSZzKcV5OLLajqFiise3_22jKetvIaGTE__vYH-feffVP4wX9gezVeMkFkxyUlFa0W_Q0g83C6j_8JTHS….png](../../../../Downloads/fLRRRXit47tVho3qfBIEaRuAXP6rfIGgV17i9aXH5C68EvQcsILLaglc0dzLFw4_LcgrMSrwbZA2-aNUcSCpmpCaPrxw02xKLPa52YMgAS7AGGMgGALByEZZVwNAFzScG4LeWityHp8RYAW6uVCG72thW7DjpHrzGVKYMrDSZzKcV5OLLajqFiise3_22jKetvIaGTE__vYH-feffVP4wX9gezVeMkFkxyUlFa0W_Q0g83C6j_8JTHS%E2%80%A6.png)


## 5. Enlace al código fuente

### 5.1. Repositorio GitHub

[AYUNT_UD2 en GitHub](https://github.com/IsaacFdezPintor/AYUNT_UD2)

## 6. Conclusiones y aprendizajes

### 6.1. Reflexión sobre el desarrollo

Durante el desarrollo aprendimos a conectar una aplicación JavaFX con una base de datos relacional mediante JDBC, a utilizar sentencias preparadas y a recuperar datos de la base de datos.

La arquitectura MVC también facilitó el desarrollo de las dos interfaces. Cada perfil tiene su propio controlador y ambos pueden utilizar las mismas entidades y operaciones de acceso a datos.

### 6.2. Posibles mejoras

Incorporar un historial de estados permitiría consultar cuándo cambió el estado de una asignación, cuál era el estado anterior y qué departamento realizó el cambio.


## 7. División del trabajo

| Integrante | Porcentaje de participación |
| --- | ---: |
| Isaac Fernández Pintor | 50 % |
| Ana Belén Montilla López | 50 % |

### 7.1. Isaac Fernández Pintor

- Configuró el repositorio Git y preparó la rama de trabajo del proyecto.
- Creó los modelos y las entidades de la aplicación.
- Diseñó el esquema de la base de datos y escribió el script SQL para crear las tablas y sus relaciones.
- Desarrolló la pantalla de bienvenida y su controlador, `InicioController`.
- Creó la pantalla de registro de usuarios y su controlador, incluido el método `save()` para guardar los nuevos usuarios.
- Implementó el uso de hashes para almacenar las contraseñas.
- Desarrolló la consulta para recuperar las instancias asociadas a un usuario.
- Creó `DAOInstancia` e implementó el método `getAll()` para recuperar las instancias almacenadas.
- Implementó la lógica para crear instancias y mostrar, desde el controlador, los datos recuperados mediante el DAO.
- Implementó la asignación de instancias a departamentos en la tabla `Gestiona`, mediante el identificador del departamento y el número de registro de la instancia.
- Configuró la base de datos en modo embebido.
- Elaboró los diagramas de entidades y de clases.
- Redactó la memoria del proyecto.

### 7.2. Ana Belén Montilla López

- Elaboró los bocetos de las vistas.
- Implementó la conexión a la base de datos y añadió las dependencias del proyecto.
- Creó la pantalla de inicio de sesión y su controlador, e implementó el método `getAll()` utilizado en ese flujo.
- Desarrolló la pantalla de registro e inicio de sesión para departamentos y su controlador.
- Creó la pantalla principal del usuario y su controlador.
- Diseñó el formulario para crear instancias.
- Implementó la actualización del perfil de usuario.
- Desarrolló el controlador de la pantalla principal del departamento.
- Implementó `getPorDepartamento()` en `GestionaDAO` para recuperar las instancias asignadas a un departamento.
- Creó la pantalla de consulta de instancias asignadas a un departamento y su controlador.
- Reorganizó la estructura del proyecto, refactorizó el código y añadió comentarios para facilitar su comprensión.
- Defensa del proyecto



