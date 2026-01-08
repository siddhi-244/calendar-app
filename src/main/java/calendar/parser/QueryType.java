package calendar.parser;

import calendar.model.Event;
import calendar.model.MultipleCalendar;
import java.util.Map;

/**
 * Represents the type of queries that the calendar supports. There are numerous types
 * of queries supported for creating events, editing events, exporting them to  a file,
 * printing events etc.
 */
public enum QueryType {

  CREATE {
    @Override
    public String performQueryAction(MultipleCalendar calendarManager, ParserContext context) {
      String calendarName = context.getContextParam(ParserContext.SupportedParams.CALENDAR_NAME);

      if (calendarName != null) {
        String timezone = context.getContextParam(ParserContext.SupportedParams.TIMEZONE);
        calendarManager.createCalendar(calendarName, timezone);
        return "Calendar created: " + calendarName;
      } else {
        Event event;
        if (context.getContextParam(ParserContext.SupportedParams.ON) != null) {
          event = new Event.EventBuilder(
              context.getContextParam(ParserContext.SupportedParams.SUBJECT),
              context.getContextParam(ParserContext.SupportedParams.ON)
          ).build();
        } else {
          event = new Event.EventBuilder(
              context.getContextParam(ParserContext.SupportedParams.SUBJECT),
              context.getContextParam(ParserContext.SupportedParams.FROM),
              context.getContextParam(ParserContext.SupportedParams.TO)
          ).build();
        }
        String weekdays = context.getContextParam(ParserContext.SupportedParams.WEEKDAYS);
        if (weekdays != null) {
          calendarManager.createEvent(
              event,
              weekdays,
              context.getContextParam(ParserContext.SupportedParams.N_REPEATS),
              context.getContextParam(ParserContext.SupportedParams.UNTIL)
          );
        } else {
          calendarManager.createEvent(event);
        }
        return null;
      }
    }
  },

  EDIT {
    @Override
    public String performQueryAction(MultipleCalendar calendarManager, ParserContext context) {
      String calendarName = context.getContextParam(ParserContext.SupportedParams.CALENDAR_NAME);
      if (calendarName != null) {
        String property =
            context.getContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_KEY);
        String newValue = context.getContextParam(
            ParserContext.SupportedParams.EDIT_PROPERTY_VALUE);
        calendarManager.editCalendarProperty(calendarName, property, newValue);
        return "Calendar property updated";
      } else {
        String editType = context.getContextParam(ParserContext.SupportedParams.EDIT_EVENT_TYPE);
        String property = context.getContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_KEY);
        String subject = context.getContextParam(ParserContext.SupportedParams.SUBJECT);
        String from = context.getContextParam(ParserContext.SupportedParams.FROM);
        String to = context.getContextParam(ParserContext.SupportedParams.TO);
        String newValue =
            context.getContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_VALUE);

        if ("event".equalsIgnoreCase(editType)) {
          if (to == null || to.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "End date/time is required for editing single event"
            );
          }
          calendarManager.editSingleEvent(subject, from, to, Map.of(property, newValue));
        } else if ("events".equalsIgnoreCase(editType)) {
          calendarManager.editFutureEvents(subject, from, Map.of(property, newValue));
        } else {
          calendarManager.editSeriesEvents(subject, from, Map.of(property, newValue));
        }
        return null;
      }
    }
  },

  PRINT {
    @Override
    public String performQueryAction(MultipleCalendar calendarManager, ParserContext context) {
      if (context.getContextParam(ParserContext.SupportedParams.ON) != null) {
        return calendarManager.printEvents(
            context.getContextParam(ParserContext.SupportedParams.ON)
        );
      }
      return calendarManager.printEvents(
          context.getContextParam(ParserContext.SupportedParams.FROM),
          context.getContextParam(ParserContext.SupportedParams.TO)
      );
    }
  },

  EXPORT {
    @Override
    public String performQueryAction(MultipleCalendar calendarManager, ParserContext context) {
      return null;
    }
  },

  SHOW {
    @Override
    public String performQueryAction(MultipleCalendar calendarManager, ParserContext context) {
      return calendarManager.getUserStatus(
          context.getContextParam(ParserContext.SupportedParams.ON));
    }
  },

  COPY {
    @Override
    public String performQueryAction(MultipleCalendar calendarManager, ParserContext context) {
      String subject = context.getContextParam(ParserContext.SupportedParams.SUBJECT);
      String on = context.getContextParam(ParserContext.SupportedParams.ON);
      String from = context.getContextParam(ParserContext.SupportedParams.FROM);
      String to = context.getContextParam(ParserContext.SupportedParams.TO);
      String targetCalendar =
          context.getContextParam(ParserContext.SupportedParams.CALENDAR_NAME);
      String copyTo = context.getContextParam(ParserContext.SupportedParams.COPY_TO);

      if (subject != null) {
        calendarManager.copyEvent(subject, on, targetCalendar, copyTo);
      } else if (to != null) {
        calendarManager.copyEventsBetweenDates(from, to, targetCalendar, copyTo);
      } else {
        calendarManager.copyEventsOnDate(on, targetCalendar, copyTo);
      }
      return null;
    }
  },

  USE {
    @Override
    public String performQueryAction(MultipleCalendar calendarManager, ParserContext context) {
      String calendarName = context.getContextParam(ParserContext.SupportedParams.CALENDAR_NAME);
      calendarManager.useCalendar(calendarName);
      return "Switched to calendar: " + calendarName;
    }
  },

  EXIT {
    @Override
    public String performQueryAction(MultipleCalendar calendarManager, ParserContext context) {
      return null;
    }
  };

  /**
   * Retrieves the corresponding {@code QueryType} for the given token.
   *
   * @param token string representation of the given query type
   * @return the matching {@code QueryType} if found; otherwise, {@code null}
   */
  public static QueryType getForToken(String token) {
    try {
      return QueryType.valueOf(token.trim().toUpperCase());
    } catch (IllegalArgumentException e) {
      return null;
    }
  }

  /**
   * Performs the action mapped to the query.
   *
   * @param calendarModel calendar model
   * @param context       parser context that has variables stored
   * @return string to be printed out after executing the queries
   */
  public abstract String performQueryAction(MultipleCalendar calendarModel, ParserContext context);
}
