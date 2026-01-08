package calendar.parser.querystates;

import static calendar.parser.querystates.CalendarPropertiesState.CALENDAR;
import static calendar.parser.querystates.CommonState.END;
import static calendar.parser.querystates.EventPropertiesState.EVENT;

import calendar.parser.ParserContext;
import calendar.parser.QueryType;

/**
 * An enum representing states related to create event query.
 */
enum CreateQueryState implements QueryState {

  CREATE {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return expect(token, "event", EVENT, expect(token, "calendar", CALENDAR));
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format("expected \"event\", received %s", context.getLastParsedToken());
    }
  },

  REPEATS {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      context.setContextParam(ParserContext.SupportedParams.WEEKDAYS, token);
      return expect(isWeekday(token), WEEKDAYS);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "expected string representing weekdays (MTWRFSU), received %s",
          context.getLastParsedToken()
      );
    }
  },

  WEEKDAYS {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return expect(token, "for", FOR, expect(token, "until", UNTIL));
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "expected \"for\" or \"until\", received %s",
          context.getLastParsedToken()
      );
    }
  },

  FOR {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      context.setContextParam(ParserContext.SupportedParams.N_REPEATS, token);
      return expect(isNumber(token), N_REPEATS);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format("expected a number, received %s", context.getLastParsedToken());
    }
  },

  UNTIL {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      context.setContextParam(ParserContext.SupportedParams.UNTIL, token);
      return expect(isDate(token), END);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "expected date string in format yyyy-mm-dd, received %s", context.getLastParsedToken()
      );
    }
  },

  N_REPEATS {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return expect(token, "times", END);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format("expected \"times\", received %s", context.getLastParsedToken());
    }
  };

  @Override
  public boolean canEndQuery(QueryType queryType) {
    return false;
  }

}
