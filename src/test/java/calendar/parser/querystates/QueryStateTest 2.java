package calendar.parser.querystates;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import calendar.parser.ParserContext;
import calendar.parser.QueryType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

/**
 * Represents tests for some random states which are present in the parser.
 */
public class QueryStateTest {

  @Test
  public void testErrorState() {
    QueryState state = QueryState.ERROR;
    assertEquals(state, state.acceptToken("something", null));
    assertFalse(state.canEndQuery(null));
    assertTrue(state.getErrorMessage(null).contains("error"));
  }

  @Test
  public void testStartState() {
    QueryState state = CommonState.START;
    assertEquals(
        QueryState.ERROR,
        state.acceptToken("unknown command", new ParserContext())
    );
    String[] expectedCommands = new String[] {"create", "edit", "print", "export", "exit", "show"};
    String errorMessage = state.getErrorMessage(new ParserContext());
    for (String command : expectedCommands) {
      assertTrue(errorMessage.contains(command));
    }
  }

  @Test
  public void testEditState() {
    QueryState state = EditQueryState.EDIT;
    String[] expectedTokens = new String[] {"event", "events", "series"};
    String errorMessage = state.getErrorMessage(new ParserContext());
    for (String command : expectedTokens) {
      assertTrue(errorMessage.contains(command));
    }
  }

  @Test
  public void testFromDateTimeState() {
    QueryState state = EventPropertiesState.FROM_DATETIME;
    ParserContext context = new ParserContext();

    context.setQueryType(QueryType.CREATE);
    String errorMessage1 = state.getErrorMessage(context);
    assertTrue(errorMessage1.contains("expected \"to\""));

    context.setQueryType(QueryType.EDIT);
    String errorMessage2 = state.getErrorMessage(context);
    System.out.println(errorMessage2);
    assertTrue(errorMessage2.contains("expected \"with\" or \"to\""));
  }

  @Test
  public void testEditEventState() {
    QueryState state = EditQueryState.EDIT_EVENT;
    String[] expectedKeys = new String[] {
        "subject", "start", "end", "description", "location", "status"
    };
    String errorMessage = state.getErrorMessage(new ParserContext());
    for (String command : expectedKeys) {
      assertTrue(errorMessage.contains(command));
    }
  }

  @Test
  public void testToDateTimeState() {
    QueryState state = EventPropertiesState.TO_DATETIME;
    ParserContext context = new ParserContext();

    context.setQueryType(QueryType.CREATE);
    String errorMessage1 = state.getErrorMessage(context);
    System.out.println(errorMessage1);
    assertTrue(errorMessage1.contains("expected \"repeats\""));

    context.setQueryType(QueryType.EDIT);
    String errorMessage2 = state.getErrorMessage(context);
    System.out.println(errorMessage2);
    assertTrue(errorMessage2.contains("expected \"with\""));
  }

  @Test
  public void testRandomStates() {
    QueryState state;

    state = EventPropertiesState.EVENT;
    assertFalse(state.canEndQuery(QueryType.CREATE));
    assertTrue(state.getErrorMessage(null).contains("incomplete query"));

    state = EditQueryState.PROPERTY;
    assertFalse(state.canEndQuery(QueryType.CREATE));
    assertTrue(state.canEndQuery(QueryType.EDIT));
    assertTrue(
        state.getErrorMessage(new ParserContext())
            .contains("no token expected after providing property")
    );

    state = EditQueryState.WITH;
    assertFalse(state.canEndQuery(QueryType.EDIT));
    assertFalse(state.canEndQuery(QueryType.EXPORT));

    state = CalendarPropertiesState.ARG_TIMEZONE;
    assertFalse(state.canEndQuery(QueryType.COPY));
    assertFalse(state.canEndQuery(QueryType.CREATE));
    assertFalse(state.canEndQuery(QueryType.EDIT));
    assertTrue(state.getErrorMessage(new ParserContext()).contains("got unexpected token"));

    state = CopyQueryState.COPY_ON_DATE;
    assertFalse(state.canEndQuery(QueryType.COPY));
    assertTrue(state.getErrorMessage(new ParserContext()).contains("expected \"--target\""));

    state = CopyQueryState.COPY_FROM;
    assertFalse(state.canEndQuery(QueryType.COPY));
    assertTrue(state.getErrorMessage(new ParserContext()).contains("expected \"and\""));

    for (QueryState current : new QueryState[] {
        CopyQueryState.COPY_ON, CopyQueryState.COPY_BETWEEN,
        CopyQueryState.AND, CopyQueryState.COPY_TO
    }) {
      assertTrue(
          current.getErrorMessage(new ParserContext())
              .contains("expected date string in format yyyy-mm-dd")
      );
    }
  }

  @Test
  public void testErrorMessagesNotEmpty() {
    List<QueryState> states = new ArrayList<>();
    Collections.addAll(states, CommonState.values());
    Collections.addAll(states, CreateQueryState.values());
    Collections.addAll(states, EditQueryState.values());
    Collections.addAll(states, EventPropertiesState.values());
    Collections.addAll(states, PrintQueryState.values());
    Collections.addAll(states, MiscellaneousQueryState.values());
    ParserContext parserContext = new ParserContext();
    for (QueryState state : states) {
      assertFalse(state.getErrorMessage(parserContext).isEmpty());
    }
  }

}
