package org.jpatterns.core;

/**
 * Categories of design patterns.
 *
 * @author Michael Hunger
 * @since 2010-07-14
 */
public enum Type {
  /**
   * Patterns about how objects are created (GoF).
   */
  CREATIONAL,
  /**
   * Patterns about how classes and objects are composed into larger structures (GoF).
   */
  STRUCTURAL,
  /**
   * Patterns about algorithms and the assignment of responsibilities between objects (GoF).
   */
  BEHAVIORAL,
  /**
   * Patterns about user interfaces.
   */
  USER_INTERFACE,
  /**
   * Patterns about messaging and integration.
   */
  MESSAGING,
  /**
   * Patterns for enterprise applications (Core J2EE, PoEAA...).
   */
  ENTERPRISE
}
