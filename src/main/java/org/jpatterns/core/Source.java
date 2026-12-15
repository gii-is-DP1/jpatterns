package org.jpatterns.core;

/**
 * Books and catalogues where the patterns annotated by this library are described.
 *
 * @author Michael Hunger
 * @since 2010-07-14
 */
public enum Source {
  /**
   * Gamma, Helm, Johnson and Vlissides (the "Gang of Four"), <em>Design Patterns: Elements of
   * Reusable Object-Oriented Software</em>, Addison-Wesley, 1994.
   */
  GoF,
  /**
   * Buschmann et al., <em>Pattern-Oriented Software Architecture</em>, Wiley, 1996.
   */
  POSA,
  /**
   * Fowler, <em>Patterns of Enterprise Application Architecture</em>, Addison-Wesley, 2002.
   */
  PoEAA,
  /**
   * Martin, Riehle and Buschmann (eds.), <em>Pattern Languages of Program Design 3</em>,
   * Addison-Wesley, 1997.
   */
  PLoPD3,
  /**
   * Alur, Crupi and Malks, <em>Core J2EE Patterns: Best Practices and Design Strategies</em>, 2nd
   * ed., Prentice Hall, 2003.
   */
  CoreJ2EE,
  /**
   * Any other source (for example, MVC from Smalltalk-80).
   */
  Other,
  /**
   * Hohpe and Woolf, <em>Enterprise Integration Patterns</em>, Addison-Wesley, 2003. (The constant
   * name is misspelled; it is kept for compatibility.)
   */
  Hophe
}
