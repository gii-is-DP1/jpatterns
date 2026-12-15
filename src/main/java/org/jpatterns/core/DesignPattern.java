package org.jpatterns.core;

import java.lang.annotation.*;

/**
 * Meta-annotation that describes a design pattern annotation.
 * <p>
 * It is placed on every pattern annotation of this library (for example
 * {@link org.jpatterns.gof.CompositePattern}) and records where the pattern
 * comes from, its category, links with more information, related refactorings
 * and related patterns. You do <b>not</b> use it in your own code: you use the
 * pattern and role annotations. It is retained at runtime, so tools can read it
 * with reflection:
 * <pre>
 * DesignPattern meta = CompositePattern.class.getAnnotation(DesignPattern.class);
 * meta.type();      // Type.STRUCTURAL
 * meta.related();   // {ChainOfResponsibilityPattern.class, DecoratorPattern.class, ...}
 * </pre>
 * <p>Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/user-guide.md">English</a> |
 * <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/guia-de-uso.md">Espa&ntilde;ol</a>
 *
 * @author Michael Hunger
 * @since 2010-07-14
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.ANNOTATION_TYPE)
@Documented
@Inherited
public @interface DesignPattern {
  /**
   * Book or catalogue where the pattern is described. Default: {@link Source#GoF}.
   * @return the source of the pattern
   */
  Source source() default Source.GoF;

  /**
   * Category of the pattern (creational, structural, behavioral...). Mandatory.
   * @return the category of the pattern
   */
  Type type();

  /**
   * Web pages with more information about the pattern. Default: none.
   * @return links with more information
   */
  String[] urls() default {};

  /**
   * Refactorings that lead to (or are related to) the pattern. Default: none.
   * @return the related refactorings
   */
  Refactoring[] refactorings() default {};

  /**
   * Other pattern annotations related to this one (taken from the "Related Patterns" section of
   * the source). Default: none.
   * @return the related pattern annotations
   */
  Class[] related() default {};
}
