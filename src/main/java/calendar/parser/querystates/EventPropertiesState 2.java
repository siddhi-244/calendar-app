package calendar.parser.querystates;

import static calendar.parser.querystates.CopyQueryState.COPY_ON;
import static calendar.parser.querystates.CreateQueryState.REPEATS;
import static calendar.parser.querystates.EditQueryState.PROPERTY;
import static calendar.parser.querystates.EditQueryState.WITH;

import calendar.parser.ParserContext;
import calendar.parser.QueryType;
import java.util.Collections;
import java.util.List;

/**
 * An enum representing states related to the properties of event like subject, from
 * time, end time etc.
 */
enum EventPropertiesState implements QueryState {

  EVENT {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      if (!token.equals("\"")) {
        context.setContextParam(ParserContext.SupportedParams.SUBJECT, token);
      }
      return expect(token, "\"", DOUBLE_QUOTE, SUBJECT);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return "incomplete query";
    }
  },

  SUBJECT {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      if (context.getQueryType() == QueryType.COPY) {
        return expect(token, "on", COPY_ON);
      } else {
        return expect(token, "from", FROM, expect(token, "on", ON));
      }
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "expected \"from\" or \"on\", received %s", context.getLastParsedToken()
      );
    }
  },

  DOUBLE_QUOTE {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      context.initialisePropertyBuilder(token);
      return expect(!token.equals("\""), SUBJECT_WORD);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return "empty subject provided while creating event";
    }
  },

  SUBJECT_WORD {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      boolean isEditValue = context.isSubjectSet();
      if (!token.equals("\"")) {
        context.appendPropertyWord(token);
      } else {
        context.finaliseProperty(isEditValue
            ? ParserContext.SupportedParams.EDIT_PROPERTY_VALUE :
            ParserContext.SupportedParams.SUBJECT
        );
      }
      return expect(
          token, "\"", expect(isEditValue, PROPERTY, SUBJECT), SUBJECT_WORD
      );
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return "multi-word subject not ended with double quotes";
    }
  },

  FROM {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      context.setContextParam(ParserContext.SupportedParams.FROM, token);
      return expect(isDateTime(token), FROM_DATETIME);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "expected date time string in format yyyy-mm-ddThh::mm, received %s",
          context.getLastParsedToken()
      );
    }
  },

  ON {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      context.setContextParam(ParserContext.SupportedParams.ON, token);
      if (context.getQueryType() == QueryType.SHOW) {
        return expect(isDateTime(token), ON_DATE);
      } else {
        return expect(isDate(token), ON_DATE);
      }
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "expected date string in format yyyy-mm-dd, received %s", context.getLastParsedToken()
      );
    }
  },

  FROM_DATETIME {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      QueryState isTo = expect(token, "to", TO);
      return expect(
          context.getQueryType() == QueryType.EDIT,
          expect(token, "with", WITH, isTo),
          isTo
      );
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "expected %s, received %s",
          context.getQueryType() == QueryType.CREATE ? "\"to\"" : "\"with\" or \"to\"",
          context.getLastParsedToken()
      );
    }
  },

  TO {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      context.setContextParam(ParserContext.SupportedParams.TO, token);
      return expect(isDateTime(token), TO_DATETIME);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "expected date time string in format yyyy-mm-ddThh::mm, received %s",
          context.getLastParsedToken()
      );
    }
  },

  TO_DATETIME(List.of(QueryType.CREATE, QueryType.PRINT)) {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return expect(
          context.getQueryType() == QueryType.EDIT,
          expect(token, "with", WITH),
          expect(token, "repeats", REPEATS)
      );
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "expected \"%s\", received %s",
          context.getQueryType() == QueryType.EDIT ? "with" : "repeats",
          context.getLastParsedToken()
      );
    }
  },

  ON_DATE(List.of(QueryType.CREATE, QueryType.PRINT, QueryType.SHOW)) {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return expect(token, "repeats", REPEATS);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format("expected \"repeats\", received %s", context.getLastParsedToken());
    }
  };

  private final List<QueryType> allowedToEndFor;

  /**
   * Initializes this enum constant as a non-terminal state.
   */
  EventPropertiesState() {
    allowedToEndFor = Collections.emptyList();
  }

  /**
   * Initializes this enum constant as terminal state for queries in the
   * list provided.
   *
   * @param allowedToEndFor the list of query types for which this enum state
   *                        can be terminal
   */
  EventPropertiesState(List<QueryType> allowedToEndFor) {
    this.allowedToEndFor = allowedToEndFor;
  }

  @Override
  public boolean canEndQuery(QueryType queryType) {
    return allowedToEndFor.contains(queryType);
  }

}
