package org.jpatterns.doc;

import java.lang.annotation.*;

/**
 * Classes that take part in the pattern together with the annotated element.
 * <p>
 * <b>Deprecated:</b> Please use the <code>participants</code> attribute of the pattern and role
 * annotations instead.
 *
 * @author Heinz Kabutz
 * @since 2010-08-09
 * @deprecated Please use the <code>participants</code> attribute of the pattern and role
 * annotations instead.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({
    ElementType.TYPE,
    ElementType.CONSTRUCTOR,
    ElementType.FIELD,
    ElementType.LOCAL_VARIABLE,
    ElementType.METHOD,
    ElementType.PARAMETER
    })
@Documented
@Inherited
@Deprecated
public @interface PatternParticipants {
  /**
   * The participating classes.
   * @return the value of the annotation
   */
  Class[] value();
}
