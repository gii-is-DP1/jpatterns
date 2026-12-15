# Changes in this fork / Cambios en este fork

Fork of [jexp/jpatterns](https://github.com/jexp/jpatterns) (last upstream commit `f6537c1`, June 2016).

## 0.1.0 (DP1, Universidad de Sevilla)

### Documentation / Documentación
- Exhaustive Javadoc (English) for every pattern annotation, role annotation, attribute and enum constant, with
  intent, applicability, participants, how to annotate, a complete example and links to the student guide.
  / Javadoc exhaustivo (en inglés) de todas las anotaciones, atributos y constantes.
- Student documentation in English (`docs/en`) and Spanish (`docs/es`): user guide, installation, quick reference
  and one page per pattern (27). / Documentación en inglés y español.
- One complete, compiled and tested example per pattern in `src/test/java/org/jpatterns/examples`, plus
  `PatternReport`, a reflection-based report of the annotations of a project.
- The UML structure diagrams (previously referenced from the defunct jpatterns.org site) are now included in the
  Javadoc through `doc-files/` directories. The broken reference to a non-existent Mediator diagram was removed.
- New `package-info.java` for every package.

### Metadata fixes / Correcciones de metadatos (`@DesignPattern`)
- `MementoPattern.related` was `{FacadePattern, ObserverPattern}` (copied from Mediator); it is now
  `{CommandPattern, IteratorPattern}`, as in GoF.
- `BusinessDelegatePattern.related` referenced the *role* `AdapterPattern.Adapter`; it now references the patterns
  `{AdapterPattern, FacadePattern, ProxyPattern}`.
- `CommandPattern.urls`: the dead link to home.earthlink.net was replaced by refactoring.guru; links use https.

No annotation, attribute, default value or target was added, removed or changed: code written for upstream compiles
unchanged. / No se ha añadido, eliminado ni cambiado ninguna anotación, atributo, valor por defecto ni `@Target`.

### Build / Compilación
- Builds with current JDKs (tested with JDK 21); bytecode targets Java 8 (`maven.compiler.release=8`).
- Updated Maven plugins; removed the `oss-parent` parent POM.
- Tests use JUnit 4.13.2 only; the EasyMock/cglib jars in `lib/` (which fail on JDK 17+) were removed and the only
  test that used them now uses JDK dynamic proxies.
- `jitpack.yml`: build configuration prepared for a future release (not used by the documentation yet).
- Removed IntelliJ workspace files (`jpatterns.iml`, `jpatterns.iws`) and the plain-text `README`.
