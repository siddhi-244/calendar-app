package calendar.parser.querystates;

import static calendar.parser.querystates.CopyQueryState.COPY;
import static calendar.parser.querystates.CreateQueryState.CREATE;
import static calendar.parser.querystates.EditQueryState.EDIT;
import static calendar.parser.querystates.MiscellaneousQueryState.EXIT;
import static calendar.parser.querystates.MiscellaneousQueryState.EXPORT;
import static calendar.parser.querystates.MiscellaneousQueryState.SHOW;
import static calendar.parser.querystates.MiscellaneousQueryState.USE;
import static calendar.parser.querystates.PrintQueryState.PRINT;

import calendar.parser.ParserContext;
import calendar.parser.QueryType;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * An enum storing states which are common for all type of queries supported by the parser.
 */
public enum CommonState implements QueryState {

  /**
   * The start state represents initial state while parsing any query. This state
   * accepts the first token in the query and navigates the parser to the next
   * appropriate query-specific state.
   */
  START {
    private final Map<String, QueryState> states = Map.of(
        "create", CREATE,
        "edit", EDIT,
        "print", PRINT,
        "export", EXPORT,
        "show", SHOW,
        "copy", COPY,
        "use", USE,
        "exit", EXIT
    );

    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      String tokenLowerCase = token.toLowerCase();
      context.setQueryType(QueryType.getForToken(tokenLowerCase));
      return states.getOrDefault(tokenLowerCase, ERROR);
    }

    @Override
    public boolean canEndQuery(QueryType queryType) {
      return false;
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "expected commands are %s, received %s",
          states.keySet()
              .stream()
              .map(s -> "\"" + s + "\"")
              .collect(Collectors.joining(", ")),
          context.getLastParsedToken()
      );
    }
  },

  /**
   * The end state represents the end state while parsing any query. This state will
   * not accept any token as this is the end. If any token is provided, then it will
   * give {@link QueryState#ERROR} as next token.
   */
  END {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return ERROR;
    }

    @Override
    public boolean canEndQuery(QueryType queryType) {
      return true;
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format("new token is not expected, received %s", context.getLastParsedToken());
    }
  },

}
