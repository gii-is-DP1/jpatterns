package org.jpatterns.core;

/**
 * Refactorings that can be referenced from {@link DesignPattern#refactorings()}.
 *
 * @author Michael Hunger
 * @since 2010-08-08
 */
public enum Refactoring {
  /**
   * Turn a long method into its own object (Fowler: <em>Replace Method with Method Object</em>).
   */
  ExtractMethodObject,
  /**
   * Replace a group of parameters with an object (Fowler: <em>Introduce Parameter Object</em>).
   */
  ExtractParameterObject
}
