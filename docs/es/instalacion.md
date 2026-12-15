# Instalación

[English](../en/installation.md) · **Español** · [Índice](README.md) · [Guía de uso](guia-de-uso.md)

Usa la versión original de JPatterns, **`org.jpatterns:jpatterns:0.0.1`**, publicada en Maven Central. Es un jar
pequeño y **sin dependencias** que funciona en cualquier proyecto Java, incluido Spring Boot 3 con Java 17/21. Como
está en Maven Central, no hace falta añadir ningún repositorio.

## Maven (`pom.xml`)

Añade la dependencia dentro de `<dependencies>`:

```xml
<dependency>
  <groupId>org.jpatterns</groupId>
  <artifactId>jpatterns</artifactId>
  <version>0.0.1</version>
</dependency>
```

## Gradle (`build.gradle`)

```groovy
dependencies {
    implementation 'org.jpatterns:jpatterns:0.0.1'
}
```

## Comprobar que funciona

Anota cualquier clase y compila:

```java
import org.jpatterns.gof.FacadePattern;

@FacadePattern(comment = "Punto de entrada para iniciar una partida")
public class MatchSetupFacade { }
```

`mvn compile` (o `./mvnw compile`) debe terminar sin errores.

## Documentación en el IDE

La versión 0.0.1 incluye su Javadoc original, que es breve (sobre todo la intención de cada patrón). El IDE lo
muestra al pasar el ratón por encima de una anotación; si no aparece, pide al IDE que descargue el código fuente de
las dependencias (en IntelliJ: ventana de Maven → *Download Sources and Documentation*; en VS Code / Eclipse suele
ser automático). La documentación completa (roles, dónde se puede poner cada anotación, ejemplos...) está en este
sitio.

## Diferencias con el código de este repositorio

Todo lo que se documenta en este sitio funciona con la versión 0.0.1 (todos los ejemplos compilan y se ejecutan con
ella), con estas excepciones:

- `@MementoPattern.MementoImpl` no existe en la 0.0.1. Anota también la implementación del memento con
  `@MementoPattern.Memento` y explícalo en `comment` (ver [Memento](patrones/memento.md)).
- Los patrones relacionados (`related`) de `@MementoPattern` y `@BusinessDelegatePattern`, y los enlaces de
  `@CommandPattern`, son los originales. Solo importa si lees la meta-anotación `@DesignPattern` por reflexión.

## Ámbito (*scope*) de la dependencia

Deja el ámbito por defecto (`compile` en Maven, `implementation` en Gradle). Las anotaciones se conservan en tiempo
de ejecución para que las herramientas puedan leerlas, y el jar es diminuto.
