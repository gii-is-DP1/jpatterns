package org.jpatterns.examples.report;

import org.jpatterns.core.DesignPattern;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Lists the JPatterns annotations found in a directory of compiled classes.
 * <p>
 * Copy this class into your own project (for example under {@code src/test/java})
 * and run its {@code main} method passing the directory of compiled classes
 * ({@code target/classes} in Maven, {@code build/classes/java/main} in Gradle).
 */
public final class PatternReport {

  public static void main(String[] args) throws IOException {
    for (String line : scan(Paths.get(args.length > 0 ? args[0] : "target/classes"))) {
      System.out.println(line);
    }
  }

  /** Scans every .class file under the directory (classes are loaded but not initialised). */
  public static List<String> scan(Path classesDir) throws IOException {
    List<String> classNames;
    try (Stream<Path> files = Files.walk(classesDir)) {
      classNames = files
          .filter(p -> p.toString().endsWith(".class") && !p.endsWith("package-info.class"))
          .map(p -> classesDir.relativize(p).toString())
          .map(s -> s.substring(0, s.length() - ".class".length()).replace('/', '.').replace('\\', '.'))
          .sorted()
          .collect(Collectors.toList());
    }
    List<String> lines = new ArrayList<>();
    for (String name : classNames) {
      try {
        lines.addAll(describe(Class.forName(name, false, PatternReport.class.getClassLoader())));
      } catch (ClassNotFoundException | LinkageError e) {
        lines.add(name + " -> could not be loaded: " + e);
      }
    }
    return lines;
  }

  /** Pattern annotations of a class, its fields and its methods. */
  public static List<String> describe(Class<?> type) {
    List<String> lines = new ArrayList<>();
    add(lines, type.getName(), type);
    for (Field f : type.getDeclaredFields()) {
      add(lines, type.getName() + "#" + f.getName(), f);
    }
    for (Method m : type.getDeclaredMethods()) {
      add(lines, type.getName() + "#" + m.getName() + "()", m);
    }
    Collections.sort(lines);
    return lines;
  }

  private static void add(List<String> lines, String where, AnnotatedElement element) {
    for (Annotation a : element.getDeclaredAnnotations()) {
      Class<? extends Annotation> annotationType = a.annotationType();
      // A pattern annotation carries @DesignPattern; a role annotation is nested inside one.
      Class<?> pattern = annotationType.isAnnotationPresent(DesignPattern.class)
          ? annotationType : annotationType.getEnclosingClass();
      if (pattern == null || !pattern.isAnnotationPresent(DesignPattern.class)) {
        continue; // not a JPatterns annotation (e.g. @Override, @Service...)
      }
      String role = pattern == annotationType ? "(whole pattern)" : annotationType.getSimpleName();
      String comment = comment(a);
      lines.add(where + " -> " + pattern.getSimpleName() + " / " + role
          + (comment.isEmpty() ? "" : "  // " + comment));
    }
  }

  private static String comment(Annotation a) {
    try {
      return (String) a.annotationType().getMethod("comment").invoke(a);
    } catch (ReflectiveOperationException e) {
      return ""; // the deprecated annotations have no comment() attribute
    }
  }
}
