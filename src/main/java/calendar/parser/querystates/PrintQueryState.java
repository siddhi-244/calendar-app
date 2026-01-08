package calendar.parser.querystates;

import static calendar.parser.querystates.EventPropertiesState.FROM;
import static calendar.parser.querystates.EventPropertiesState.ON;

import calendar.parser.ParserContext;
import calendar.parser.QueryType;

/**
 * An enum for states related to print event query.
 */
enum PrintQueryState implements QueryState {

  PRINT {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return expect(token, "events", PRINT_EVENTS);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format("expected \"events\", received %s", context.getLastParsedToken());
    }
  },

  PRINT_EVENTS {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return expect(token, "on", ON, expect(token, "from", FROM));
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "expected \"on\" or \"from\", received %s", context.getLastParsedToken()
      );
    }
  };

  @Override
  public boolean canEndQuery(QueryType queryType) {
    return false;
  }

}
