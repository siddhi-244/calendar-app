package calendar.parser.querystates;

import static calendar.parser.querystates.CalendarPropertiesState.CALENDAR;
import static calendar.parser.querystates.EventPropertiesState.DOUBLE_QUOTE;
import static calendar.parser.querystates.EventPropertiesState.EVENT;

import calendar.parser.ParserContext;
import calendar.parser.QueryType;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * An enum representing states related to edit event query.
 */
enum EditQueryState implements QueryState {

  EDIT(false) {

    private final Set<String> allowedProperties = Set.of("event", "events", "series", "calendar");

    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      context.setContextParam(ParserContext.SupportedParams.EDIT_EVENT_TYPE, token.toLowerCase());
      return expect(
          token,
          "calendar",
          CALENDAR,
          expect(allowedProperties.contains(token.toLowerCase()), EDIT_EVENT)
      );
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "expected one of the options: \"event\", \"events\", \"series\" or \"calendar\", got %s",
          context.getLastParsedToken()
      );
    }
  },

  EDIT_EVENT(false) {

    private final Set<String> allowedProperties = Set.of(
        "subject", "start", "end", "description", "location", "status"
    );

    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      context.setContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_KEY, token);
      return expect(allowedProperties.contains(token.toLowerCase()), EVENT);
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "allowed properties to edit: %s, got %s",
          allowedProperties.stream().map(s -> "\"" + s + "\"").collect(Collectors.joining(", ")),
          context.getLastParsedToken()
      );
    }
  },

  WITH(false) {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      String key = context.getContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_KEY);
      context.setContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_VALUE, token);
      return expect(
          (!"start".equalsIgnoreCase(key) && !"end".equalsIgnoreCase(key))
              || isDateTime(token),
          expect(
              key.equalsIgnoreCase("subject")
                  || key.equalsIgnoreCase("description"),
              expect(token, "\"", DOUBLE_QUOTE, PROPERTY),
              PROPERTY
          )
      );
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return String.format(
          "for setting start or end properties of event, the property value needs to be in "
              + "date time format i.e. yyyy-mm-ddThh::mm, but got %s",
          context.getLastParsedToken()
      );
    }
  },

  PROPERTY(true) {
    @Override
    public QueryState acceptToken(String token, ParserContext context) {
      return ERROR;
    }

    @Override
    public String getErrorMessage(ParserContext context) {
      return "no token expected after providing property";
    }
  };

  private final boolean canBeFinal;

  /**
   * Creates this enum constant with {@code canBeFinal} boolean value. This value
   * indicates whether this state can be a terminal state for edit query or not.
   *
   * @param canBeFinal boolean representing whether this state can be terminal state
   *                   for edit query or not
   */
  EditQueryState(boolean canBeFinal) {
    this.canBeFinal = canBeFinal;
  }

  @Override
  public boolean canEndQuery(QueryType queryType) {
    return canBeFinal && queryType == QueryType.EDIT;
  }

}
