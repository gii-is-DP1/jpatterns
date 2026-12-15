package org.jpatterns.doc;

import java.lang.annotation.*;

/**
 * Free-text comment about the use of a pattern at this point of the code.
 * <p>
 * <b>Deprecated:</b> Please use the <code>comment</code> attribute of the pattern and role
 * annotations instead.
 *
 * @author Heinz Kabutz
 * @since 2010-08-09
 * @deprecated Please use the <code>comment</code> attribute of the pattern and role annotations
 * instead.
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
public @interface PatternComment {
  /**
   * The comment.
   * @return the value of the annotation
   */
  String value();
}
