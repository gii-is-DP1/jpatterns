/**
 * JPatterns: annotations to document the design patterns used in your code.
 * <p>
 * Design patterns are usually encoded in Java in an ad-hoc fashion: in class
 * names or in comments. It is impossible to determine a pattern accurately from
 * the class structure alone without knowing the intent of the author. These
 * annotations make that intent explicit, for your team-mates, your teachers and
 * your future self.
 * <p>
 * Every pattern has one <em>pattern annotation</em> (for example
 * {@link org.jpatterns.gof.CompositePattern}) and, nested inside it, one
 * annotation per <em>role</em> (for example
 * {@link org.jpatterns.gof.CompositePattern.Leaf}). All of them are retained at
 * runtime and have the optional attributes <code>participants</code> and
 * <code>comment</code>.
 * <ul>
 * <li>{@link org.jpatterns.gof}: the 23 patterns of the Gang of Four.</li>
 * <li>{@link org.jpatterns.jee}: Core J2EE patterns (Business Delegate, DAO) and MVC.</li>
 * <li>{@link org.jpatterns.plopd}: Null Object.</li>
 * <li>{@link org.jpatterns.core}: the meta-annotation {@link org.jpatterns.core.DesignPattern} and
 * its enums.</li>
 * <li>{@link org.jpatterns.doc}: deprecated annotations kept for compatibility.</li>
 * </ul>
 * <p>
 * jpatterns.org was conceived during one of the Java Specialists Club design
 * patterns sessions. The original project is led by Michael Hunger and Heinz
 * Kabutz (<a href="https://github.com/jexp/jpatterns">jexp/jpatterns</a>). This
 * fork, with extended documentation for students, is maintained by the teaching
 * staff of <em>Dise&ntilde;o y Pruebas 1</em> (Universidad de Sevilla).
 * <p>
 * Student guide: <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/README.md">English</a> | <a
 * href="https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/README.md">Espa&ntilde;ol</a>
 */
package org.jpatterns;
