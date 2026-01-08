package calendar.parser.querystates;

import static calendar.parser.querystates.CalendarPropertiesState.CALENDAR;
import static calendar.parser.querystates.CommonState.END;
import static calendar.parser.querystates.EventPropertiesState.ON;

import calendar.parser.ParserContext;
import calendar.parser.QueryType;

/**
 * An enum representing states for simple queries like export, show and exit.
 */
enum MiscellaneousQueryState implements QueryState {

  EXPORT {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return expect(token, "cal", CAL);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format("expected \"cal\", received \"%s\"", context.getLastParsedToken());
    }
  },

  CAL {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      context.setContextParam(ParserContext.SupportedParams.FILENAME, token);
      return expect(isValidFilename(token), END);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "expected valid filename ending with .csv, received \"%s\"", context.getLastParsedToken()
      );
    }
  },

  SHOW {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return expect(token, "status", STATUS);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "expected valid filename ending with .csv, received \"%s\"", context.getLastParsedToken()
      );
    }
  },

  STATUS {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return expect(token, "on", ON);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "expected \"on\", received \"%s\"", context.getLastParsedToken()
      );
    }
  },

  USE(QueryType.USE) {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return expect(token, "calendar", CALENDAR);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format("expected \"calendar\", received \"%s\"", context.getLastParsedToken());
    }
  },

  EXIT(QueryType.EXIT) {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return ERROR;
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return "received unexpected token";
    }
  };

  private final QueryType finalFor;

  /**
   * Initializes this enum constant as a non-terminal state.
   */
  MiscellaneousQueryState() {
    finalFor = null;
  }

  /**
   * Initializes this enum constant as a terminal state for query with type
   * {@code finalFor}.
   *
   * @param finalFor the query type for which this state can be terminal
   */
  MiscellaneousQueryState(QueryType finalFor) {
    this.finalFor = finalFor;
  }

  @Override
  public boolean canEndQuery(QueryType queryType) {
    return queryType == finalFor;
  }

}
