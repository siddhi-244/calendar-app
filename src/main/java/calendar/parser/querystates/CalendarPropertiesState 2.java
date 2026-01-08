package calendar.parser.querystates;

import static calendar.parser.querystates.CommonState.END;
import static calendar.parser.querystates.CopyQueryState.COPY_TO;
import static calendar.parser.querystates.EditQueryState.WITH;

import calendar.parser.ParserContext;
import calendar.parser.QueryType;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * An enum representing states related to create calendar query.
 */
public enum CalendarPropertiesState implements QueryState {

  CALENDAR {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return expect(token, "--name", ARG_NAME);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return "expected \"--name\" followed by calendar name to be edited";
    }
  },

  ARG_NAME {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      context.setContextParam(ParserContext.SupportedParams.CALENDAR_NAME, token);
      return CALENDAR_NAME;
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return "got unexpected token " + context.getLastParsedToken();
    }
  },

  CALENDAR_NAME {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      QueryType queryType = context.getQueryType();
      if (queryType == QueryType.CREATE) {
        return expect(token, "--timezone", ARG_TIMEZONE);
      } else if (queryType == QueryType.EDIT) {
        return expect(token, "--property", CALENDAR_PROPERTY);
      } else {
        return expect(token, "to", COPY_TO);
      }
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      if (context.getQueryType() == QueryType.CREATE) {
        return "expected \"--timezone\" followed by timezone of the calendar to be created";
      } else if (context.getQueryType() == QueryType.EDIT) {
        return "expected \"--property\" followed by calendar property to be edited";
      } else {
        return String.format("expected \"to\", received %s", context.getLastParsedToken());
      }
    }

    @Override
    public boolean canEndQuery(QueryType queryType) {
      return queryType == QueryType.USE;
    }
  },

  ARG_TIMEZONE {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      context.setContextParam(ParserContext.SupportedParams.TIMEZONE, token);
      return END;
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return "got unexpected token " + context.getLastParsedToken();
    }
  },

  CALENDAR_PROPERTY {
    private final Set<String> allowedProperties = Set.of("name", "timezone");

    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      context.setContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_KEY, token);
      return expect(allowedProperties.contains(token), WITH);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "allowed properties to edit: %s, got %s",
          allowedProperties.stream().map(s -> "\"" + s + "\"").collect(Collectors.joining(", ")),
          context.getLastParsedToken()
      );
    }
  };

  @Override
  public boolean canEndQuery(QueryType queryType) {
    return false;
  }

}
