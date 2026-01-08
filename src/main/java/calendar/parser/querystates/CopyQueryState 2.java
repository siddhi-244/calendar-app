package calendar.parser.querystates;

import static calendar.parser.querystates.CalendarPropertiesState.ARG_NAME;
import static calendar.parser.querystates.CommonState.END;
import static calendar.parser.querystates.CommonState.START;
import static calendar.parser.querystates.EventPropertiesState.EVENT;

import calendar.parser.ParserContext;
import calendar.parser.QueryType;
import java.util.function.Function;

/**
 * An enum representing states related to copy query.
 */
public enum CopyQueryState implements QueryState {

  COPY {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      context.setContextParam(ParserContext.SupportedParams.COPY_EVENT_TYPE, token);
      return expect(
          token,
          "event",
          EVENT,
          expect(token, "events", EVENTS)
      );
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "expected \"event\" or \"events\", received %s", context.getLastParsedToken()
      );
    }
  },

  EVENTS {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return expect(token, "on", COPY_ON, expect(token, "between", COPY_BETWEEN));
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "expected \"on\" or \"from\", received %s", context.getLastParsedToken()
      );
    }
  },

  COPY_ON {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      context.setContextParam(ParserContext.SupportedParams.ON, token);
      return expect(getTokenVerifier(context).apply(token), COPY_ON_DATE);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return getErrorMessageForDateString(context.getLastParsedToken());
    }
  },

  COPY_BETWEEN {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      context.setContextParam(ParserContext.SupportedParams.FROM, token);
      return expect(isDate(token), COPY_FROM);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return getErrorMessageForDateString(context.getLastParsedToken());
    }
  },

  COPY_FROM {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return expect(token, "and", AND);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format("expected \"and\", received %s", context.getLastParsedToken());
    }
  },

  AND {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      context.setContextParam(ParserContext.SupportedParams.TO, token);
      return expect(isDate(token), COPY_ON_DATE);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return getErrorMessageForDateString(context.getLastParsedToken());
    }
  },

  COPY_ON_DATE {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return expect(token, "--target", ARG_NAME);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format("expected \"--target\", received %s", context.getLastParsedToken());
    }
  },

  COPY_TO {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      context.setContextParam(ParserContext.SupportedParams.COPY_TO, token);
      return expect(getTokenVerifier(context).apply(token), END);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return getErrorMessageForDateString(context.getLastParsedToken());
    }
  };

  @Override
  public boolean canEndQuery(QueryType queryType) {
    return false;
  }

  private static String getErrorMessageForDateString(String receivedToken) {
    return String.format("expected date string in format yyyy-mm-dd, received %s", receivedToken);
  }

  private static Function<String, Boolean> getTokenVerifier(ParserContext context) {
    return context.getContextParam(ParserContext.SupportedParams.COPY_EVENT_TYPE)
        .equalsIgnoreCase("event") ? START::isDateTime : START::isDate;
  }

}
