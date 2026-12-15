package org.jpatterns.examples.report;

import org.jpatterns.core.DesignPattern;
import org.jpatterns.core.Type;
import org.jpatterns.gof.CompositePattern;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/** The reflection snippets of the user guide, checked. */
public class ReflectionExampleTest {
  @Test
  public void readsRoleAndMetaAnnotations() throws Exception {
    Class<?> type = Class.forName("org.jpatterns.examples.composite.Tournament");

    CompositePattern.Composite role = type.getAnnotation(CompositePattern.Composite.class);
    assertNotNull(role);
    assertEquals("A tournament (or a round) is made of other competitions", role.comment());

    DesignPattern meta = CompositePattern.class.getAnnotation(DesignPattern.class);
    assertEquals(Type.STRUCTURAL, meta.type());
    assertEquals(5, meta.related().length);

    // A role annotation is nested inside a pattern annotation that carries @DesignPattern
    assertEquals(CompositePattern.class, role.annotationType().getEnclosingClass());
  }
}
