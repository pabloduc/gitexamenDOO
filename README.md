# AulaLab

## Integrantes
- Pablo Duarte
- Francisco Salvatierra

## Descripción del proyecto

AulaLab es un software de escritorio creado en Java para administrar la agenda de talleres
científicos de Química y Robótica en diversas instituciones.

La plataforma facilita el ingreso, la consulta, la búsqueda, la actualización y el borrado de
reservas, calculando de forma automática el costo de cada taller de acuerdo con sus
particularidades. Asimismo, integra controles para validar la información, filtros de búsqueda y
topes de reservas vigentes según la categoría del taller.

En cuanto a su construcción, emplea JavaFX para el diseño visual, MySQL como base de datos y
Maven para administrar las librerías. Todo el proyecto sigue el paradigma de programación
orientada a objetos, apoyándose en la arquitectura MVC y el patrón DAO/Repository.

## Tecnologías utilizadas

- Java
- JavaFX
- MySQL
- Maven
- Scene Builder
- Git y GitHub
- IntelliJ IDEA

## Instrucciones de ejecución

1. Clonar el repositorio de GitHub.
2. Abrir el proyecto en IntelliJ IDEA.
3. Cargar las dependencias mediante Maven.
4. Ejecutar el script aulalab.sql en MySQL Workbench.
5. Configurar la URL, usuario y contraseña de MySQL
   en la clase ConexionBD.java.
6. Ejecutar la clase Launcher para iniciar la aplicación.
