# Gestión municipal de instancias

## Contexto y problema

Un ayuntamiento necesita registrar las instancias que presentan los usuarios y ponerlas a disposición de los departamentos responsables. Si el registro y las asignaciones se mantienen por separado, resulta difícil localizar una solicitud, saber a quién pertenece y consultar qué departamentos la tramitan. Además, una misma instancia puede corresponder a varios departamentos, por lo que guardar un solo departamento en la solicitud dejaría fuera parte de esa información.

## Objetivos y operaciones de la aplicación

- Identificar a quien presenta cada instancia mediante el registro y el inicio de sesión de usuarios, y permitir al usuario actualizar los datos de su perfil.
- Registrar cada instancia con un número de registro, una fecha de presentación, un asunto y un contenido, vinculándola con el usuario que la presentó.
- Asignar una instancia a uno o más departamentos y almacenar en cada asignación su estado, observación y fecha de aprobación cuando corresponda.
- Facilitar el seguimiento mediante consultas que muestren al usuario sus propias instancias y al departamento las que tiene asignadas. La aplicación puede filtrar por DNI y departamento, y recuperar los datos de una instancia junto con sus asignaciones.

## Valoración del conector JDBC

El proyecto utiliza MySQL Connector/J, declarado en Maven. JDBC proporciona la API que utilizan los DAO para comunicarse con el gestor, y Connector/J implementa esa API para MySQL. La configuración de la conexión se lee desde un XML.

| Aspecto | Ventaja | Inconveniente |
| --- | --- | --- |
| Acceso a los datos | JDBC ofrece una API común para ejecutar SQL, leer resultados y gestionar transacciones. El SQL explícito permite controlar qué datos se recuperan y cómo se combinan. | Los DAO tienen que escribir y mantener las sentencias y el código que convierte las filas en objetos. Si cambia el esquema, pueden tener que cambiar ambos. |
| Consultas con filtros | Las sentencias preparadas vinculan valores como el DNI o el identificador de un departamento como parámetros. Así se evita concatenar esos valores en el SQL. | Hay que mantener el orden y los tipos de los parámetros y tratar los errores que devuelve el gestor. |
| Dependencia del gestor | Maven centraliza la dependencia del conector y el XML permite ajustar los datos de conexión sin recompilar. | Cambiar de gestor puede requerir otro conector y adaptar el esquema o las consultas. Por ejemplo, este esquema usa `AUTO_INCREMENT` y `ENUM` de MySQL. |
| Recursos y operaciones dependientes | Java puede cerrar los recursos JDBC con `try-with-resources`. JDBC permite confirmar o revertir conjuntamente varias operaciones SQL. | La aplicación debe garantizar el cierre en todos los métodos y coordinar las operaciones dependientes con una misma conexión. En el flujo actual, guardar una instancia y asignarla a departamentos son pasos separados, por lo que un fallo al asignar puede dejar la instancia guardada. |

JDBC encaja en este proyecto porque el esquema es pequeño y las consultas principales se pueden expresar directamente con filtros y uniones entre tablas. A cambio, el proyecto asume el trabajo de mapear resultados, cerrar recursos y coordinar las escrituras dependientes.

## Impedancia objeto-relación en el proyecto

La impedancia objeto-relación aparece porque Java representa los datos mediante objetos y referencias, mientras que MySQL los organiza en filas, columnas y claves. Los DAO hacen la conversión al leer los resultados y al preparar los parámetros de escritura.

| Diferencia | Cómo aparece en el proyecto |
| --- | --- |
| Objeto e identidad persistente | En Java, una instancia se maneja como un objeto. En MySQL, su identidad es `numero_registro`, generado al insertar. `InstanciaDAO.save()` recupera esa clave y la asigna al objeto para poder identificar la misma instancia en operaciones posteriores. |
| Relación 1:N | Una instancia está asociada a un usuario. En la tabla `Instancia`, el vínculo se guarda como el DNI del usuario en la columna `dni_usuario`. Consultar las instancias de un usuario implica filtrar por esa clave foránea. |
| Relación N:M con datos propios | Una instancia puede asignarse a varios departamentos y cada departamento puede gestionar varias instancias. La tabla intermedia `Gestiona` usa las claves de ambos y guarda datos de la asignación, como el estado. En Java, `Gestiona` representa esa relación. Su DAO usa `JOIN` para recuperar información de la instancia y del departamento. |
| Tipos y resultados | El estado se representa mediante el enum `Estado` en Java y una columna `ENUM` en MySQL. Los DAO leen columnas del `ResultSet` y construyen los objetos del modelo que utilizan los controladores. |

Puntos Realizados por Isaac 
- Configurar el repositorio con la rama
- Creación de Modelos
- Creación de codigo SQL 
- Creación de la pantalla de bienvenida y controlador InicioController
- Creación de pantalla de registro y su controlador  y metodo save()
- Ver las instancia de un usuario
- Hasehar
- Creacion de DAOInstacia metodoe getall 
- Creacion d emeotpodo crear intancia  y getall instancia e imprentarlo al controlador, 
- Asignar n1 deparemno y nregistor a getsiona 
- Base de datos embebida
- Diagrama de entoidad y clses

Puntos Realizados por Ana Belén:
- Creación del boceto de las vistas.
- Creación de la conexión de a la base de datos.
- Añadir las dependencias al proyecto.
- Creación de la pantalla de inicio de sesión.
- Controlador de la pantalla de inicio y método GetAll();
- Creación de la pantalla de registro e inicio de sesión para departamentos.
- Creación del controlador de la pantalla de registro e inicio de sesión para departamentos.
- Creación de la pantalla principal del usuario y su controlador.
- Reorganización de la estructura del proyecto.
- Creación del formulario de creación de instancias.
- Actualizar Usuario
- Creación del controlador de la pantalla principal del departamento.
- Creación del método getPorDepartamento() en el GestionaDAO para obtener las instancias asignadas a un departamento.
- Comentarios en el código para mejorar la comprensión del proyecto.
- Creación de la pantalla de visualización de instancias asignadas a un departamento y su controlador.
- Refactorización del proyecto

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


![Diagrama entidad-relacion de ayuntamiento](docs/diagrama-entidad-relacion.png)![fLRRRXit47tVho3qfBIEaRuAXP6rfIGgV17i9aXH5C68EvQcsILLaglc0dzLFw4_LcgrMSrwbZA2-aNUcSCpmpCaPrxw02xKLPa52YMgAS7AGGMgGALByEZZVwNAFzScG4LeWityHp8RYAW6uVCG72thW7DjpHrzGVKYMrDSZzKcV5OLLajqFiise3_22jKetvIaGTE__vYH-feffVP4wX9gezVeMkFkxyUlFa0W_Q0g83C6j_8JTHS….png](../../../../Downloads/fLRRRXit47tVho3qfBIEaRuAXP6rfIGgV17i9aXH5C68EvQcsILLaglc0dzLFw4_LcgrMSrwbZA2-aNUcSCpmpCaPrxw02xKLPa52YMgAS7AGGMgGALByEZZVwNAFzScG4LeWityHp8RYAW6uVCG72thW7DjpHrzGVKYMrDSZzKcV5OLLajqFiise3_22jKetvIaGTE__vYH-feffVP4wX9gezVeMkFkxyUlFa0W_Q0g83C6j_8JTHS%E2%80%A6.png)