package org.jpatterns.examples.report;

import org.junit.Test;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.Assert.assertTrue;

public class PatternReportExampleTest {
  @Test
  public void findsTheAnnotationsOfTheExamples() throws Exception {
    Path testClasses = Paths.get(PatternReportExampleTest.class.getProtectionDomain()
        .getCodeSource().getLocation().toURI());
    List<String> report = PatternReport.scan(testClasses);
    assertTrue(report.contains("org.jpatterns.examples.composite.SingleMatch -> CompositePattern / Leaf"));
    assertTrue(report.contains("org.jpatterns.examples.strategy.Bot#strategy -> StrategyPattern / StrategyField"
        + "  // Can be replaced at runtime"));
    assertTrue(report.contains("org.jpatterns.examples.singleton.GameIdGenerator#getInstance() -> "
        + "SingletonPattern / SingletonMethod"));
  }
}
