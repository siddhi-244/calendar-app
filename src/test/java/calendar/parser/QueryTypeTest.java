package calendar.parser;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/**
 * Represents tests for {@link QueryType} enumeration instances.
 */
public class QueryTypeTest {

  @Test
  public void testExitDoesNotReturnString() {
    assertNull(QueryType.EXIT.performQueryAction(null, null));
  }

  @Test
  public void testExportDoesNotReturnString() {
    assertNull(QueryType.EXPORT.performQueryAction(null, null));
  }

  @Test
  public void testCorrectTypeReturnedForToken() {
    assertEquals(QueryType.CREATE, QueryType.getForToken("create"));
    assertEquals(QueryType.EDIT, QueryType.getForToken("edit"));
    assertEquals(QueryType.PRINT, QueryType.getForToken("print"));
    assertEquals(QueryType.EXPORT, QueryType.getForToken("export"));
    assertEquals(QueryType.SHOW, QueryType.getForToken("show"));
    assertEquals(QueryType.EXIT, QueryType.getForToken("exit"));
  }

  @Test
  public void testCorrectTypeReturnedForNewTokens() {
    assertEquals(QueryType.USE, QueryType.getForToken("use"));
    assertEquals(QueryType.COPY, QueryType.getForToken("copy"));
  }

}
