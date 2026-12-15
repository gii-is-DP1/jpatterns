# Instalación

[English](../en/installation.md) · **Español** · [Índice](README.md) · [Guía de uso](guia-de-uso.md)

JPatterns es un jar pequeño y **sin dependencias**. Su bytecode es de Java 8, así que funciona en cualquier proyecto
con Java 8 o posterior (incluido Spring Boot 3 con Java 17/21). Hay tres formas de añadirlo a tu proyecto.

## Opción A: JitPack (recomendada)

[JitPack](https://jitpack.io) compila la biblioteca directamente desde este repositorio de GitHub, así que no hace
falta instalar nada.

### Maven (`pom.xml`)

Añade el repositorio de JitPack (dentro de `<project>`) y la dependencia (dentro de `<dependencies>`):

```xml
<repositories>
  <repository>
    <id>jitpack.io</id>
    <url>https://jitpack.io</url>
  </repository>
</repositories>
```

```xml
<dependency>
  <groupId>com.github.gii-is-DP1</groupId>
  <artifactId>jpatterns</artifactId>
  <version>v0.1.0</version>
</dependency>
```

### Gradle (`build.gradle`)

```groovy
repositories {
    mavenCentral()
    maven { url 'https://jitpack.io' }
}

dependencies {
    implementation 'com.github.gii-is-DP1:jpatterns:v0.1.0'
}
```

La versión es el nombre de una etiqueta (*tag*) de versión de este repositorio (`v0.1.0`). La primera vez que alguien
pide una versión a JitPack, este la compila, así que la primera descarga puede tardar un minuto.

## Opción B: compilarla e instalarla en tu repositorio Maven local

```bash
git clone https://github.com/gii-is-DP1/jpatterns.git
cd jpatterns
mvn install
```

Después añade la dependencia sin ningún repositorio adicional:

```xml
<dependency>
  <groupId>org.jpatterns</groupId>
  <artifactId>jpatterns</artifactId>
  <version>0.1.0</version>
</dependency>
```

Funciona sin conexión, pero cada miembro del equipo (y el servidor de integración continua, si lo hay) tiene que
hacerlo.

## Opción C: la versión original en Maven Central

La versión original JPatterns 0.0.1 se publicó en Maven Central en 2011. Sirve como último recurso, pero es
**anterior a este repositorio**: le faltan añadidos posteriores como `@MementoPattern.MementoImpl`, el Javadoc
ampliado y las correcciones de metadatos de este fork (ver [CHANGES.md](../../CHANGES.md)). Úsala solo si las
opciones A y B no son posibles:

```xml
<dependency>
  <groupId>org.jpatterns</groupId>
  <artifactId>jpatterns</artifactId>
  <version>0.0.1</version>
</dependency>
```

## Comprobar que funciona

Anota cualquier clase y compila:

```java
import org.jpatterns.gof.FacadePattern;

@FacadePattern(comment = "Punto de entrada para iniciar una partida")
public class MatchSetupFacade { }
```

`mvn compile` (o `./mvnw compile`) debe terminar sin errores. En el IDE, al pasar el ratón por encima de
`@FacadePattern` se muestra su documentación; si no aparece, pide al IDE que descargue el código fuente de las
dependencias (en IntelliJ: ventana de Maven → *Download Sources and Documentation*; en VS Code / Eclipse suele ser
automático).

## Ámbito (*scope*) de la dependencia

Deja el ámbito por defecto (`compile` en Maven, `implementation` en Gradle). Las anotaciones se conservan en tiempo
de ejecución para que las herramientas puedan leerlas, y el jar es diminuto.
