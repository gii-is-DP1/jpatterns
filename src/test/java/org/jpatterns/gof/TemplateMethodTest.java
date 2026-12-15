package org.jpatterns.gof;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

import java.io.*;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.*;

/**
 * @author Heinz Kabutz
 * @since 2010-08-09
 */
public class TemplateMethodTest {
  @TemplateMethodPattern.AbstractClass
  private static abstract class CloseHelper {
    @TemplateMethodPattern.TemplateMethod
    public final Object run(Object[] params) throws Exception {
      setUp(params);
      Exception ex = null;
      try {
        return doExecute(params);
      } catch (Exception ex1) {
        ex = ex1;
      } finally {
        try {
          tearDown(params);
        } catch (Exception ex1) {
          if (ex == null) {
            ex = ex1;
          }
        }
      }
      throw ex;
    }

    @TemplateMethodPattern.PrimitiveOperation
    protected abstract void setUp(Object[] params) throws Exception;

    @TemplateMethodPattern.PrimitiveOperation
    protected abstract Object doExecute(Object[] params) throws Exception;

    @TemplateMethodPattern.PrimitiveOperation
    protected abstract void tearDown(Object[] params) throws Exception;
  }

  @TemplateMethodPattern.ConcreteClass
  private static class DBHelper extends CloseHelper {
    private final Connection con;
    private Statement st;

    public DBHelper(Connection con) {
      this.con = con;
    }

    @TemplateMethodPattern.PrimitiveOperation
    protected void setUp(Object[] params) throws SQLException {
      st = con.createStatement();
    }

    @TemplateMethodPattern.PrimitiveOperation
    protected Integer doExecute(Object[] params) throws SQLException {
      return st.executeUpdate((String) params[0]);
    }

    @TemplateMethodPattern.PrimitiveOperation
    protected void tearDown(Object[] params) throws SQLException {
      st.close();
    }
  }

  @TemplateMethodPattern
  private static class FileHelper extends CloseHelper {
    private final String filename;
    private BufferedReader reader;

    public FileHelper(String filename) {
      this.filename = filename;
    }

    protected void setUp(Object[] params) throws FileNotFoundException {
      reader = new BufferedReader(new InputStreamReader(
          new FileInputStream(filename)
      ));
    }

    protected Integer doExecute(Object[] params) throws IOException {
      String s;
      int lines = 0;
      while ((s = reader.readLine()) != null) {
        lines++;
        System.out.printf("%05d: %s%n", lines, s);
      }
      return lines;
    }

    protected void tearDown(Object[] params) throws IOException {
      reader.close();
    }
  }

  @Test
  public void databaseResourcesAreSetupUsedAndClosed() throws Exception {
    final String[] params = {"sql"};
    final int rows = 1;
    // Hand-written test doubles (java.lang.reflect.Proxy) instead of a mocking
    // library, so the build has no dependency besides JUnit.
    final boolean[] statementClosed = {false};
    final Statement statement = stub(Statement.class, new InvocationHandler() {
      public Object invoke(Object proxy, Method m, Object[] args) {
        if (m.getName().equals("executeUpdate") && params[0].equals(args[0])) {
          return rows;
        }
        if (m.getName().equals("close")) {
          statementClosed[0] = true;
          return null;
        }
        throw new AssertionError("Unexpected call: " + m);
      }
    });
    final Connection con = stub(Connection.class, new InvocationHandler() {
      public Object invoke(Object proxy, Method m, Object[] args) {
        if (m.getName().equals("createStatement") && args == null) {
          return statement;
        }
        throw new AssertionError("Unexpected call: " + m);
      }
    });

    final DBHelper dbHelper = new DBHelper(con);
    assertEquals((Integer) rows, dbHelper.run(params));
    assertTrue("tearDown() must close the statement", statementClosed[0]);
  }

  private static <T> T stub(Class<T> type, InvocationHandler handler) {
    return type.cast(Proxy.newProxyInstance(
        TemplateMethodTest.class.getClassLoader(), new Class<?>[]{type},
        handler));
  }
}
