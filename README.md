# Sistema Académico

Sistema académico en Java enfocado en Programación Orientada a Objetos, principios SOLID, patrones de diseño, interfaz con JavaFX y persistencia en PostgreSQL.

## Enfoque del proyecto

- Aplicar POO y principios SOLID en un dominio académico real.
- Implementar patrones de diseño para separar responsabilidades y facilitar cambios.
- Mantener la persistencia en PostgreSQL a través de repositorios y conexión centralizada.
- Contar con una interfaz gráfica en JavaFX conectada a los datos del sistema.

## Patrones aplicados

- Singleton (`ConexionSingleton`)
- Builder
- Strategy
- Decorator
- Proxy
- Template Method

## Orden para levantar el proyecto

### 1. Base de datos (Primero)
Crea la base `sistema_academico` en PostgreSQL y carga el archivo o script ubicado en `database/BDsitemaAcademico`.

### 2. Credenciales y conexión (Segundo)
En `src/main/java/universidad/database/`:
- Copia o renombra `CredencialesDBexample.java` (quitando `example` y ajustando el nombre de la clase si corresponde) para crear `CredencialesDB.java`.
- Rellena `USUARIO` y `PASSWORD` con tus datos locales de PostgreSQL.
- No subas `CredencialesDB.java` a Git; ya está ignorado en `.gitignore`.
- `ConexionSingleton.java` toma esas credenciales para abrir la conexión.

### 3. Interfaz gráfica (Tercero)
La parte visual está repartida entre:
- Código JavaFX y controladores: `src/main/java/universidad/ui/` (`Launcher.java`, `MainFX.java`, `DataStore.java` y `controller/`).
- Pantallas y estilos: `src/main/resources/ui/` (`.fxml` y `.css`).
- Recursos gráficos: `src/main/resources/images/`.

Para abrir la interfaz, ejecuta `universidad.ui.Launcher` desde tu IDE o terminal con JavaFX y el driver JDBC de PostgreSQL disponibles.

### 4. Entrada principal / consola (Opcional)
Si necesitas correr pruebas o el flujo desde `main`, el punto de entrada está en `universidad.main.App`.

## Estructura

```text
Sistema-Academico/
├── database/
│   └── BDsitemaAcademico
├── src/
│   └── main/
│       ├── java/
│       │   └── universidad/
│       │       ├── database/
│       │       │   ├── ConexionSingleton.java
│       │       │   ├── CredencialesDB.java
│       │       │   └── CredencialesDBexample.java
│       │       ├── main/
│       │       │   └── App.java
│       │       ├── model/
│       │       │   ├── Builder/
│       │       │   ├── proxy/
│       │       │   ├── repository/
│       │       │   ├── Strategy/
│       │       │   └── TemplateMethod/
│       │       └── ui/
│       │           ├── controller/
│       │           ├── DataStore.java
│       │           ├── Launcher.java
│       │           └── MainFX.java
│       └── resources/
│           ├── images/
│           └── ui/
├── .gitignore
└── pom.xml



