package calendar.parser;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Before;
import org.junit.Test;

/**
 * Class representing unit tests for {@code QueryParser}.
 */
public class QueryParserTest {
  private QueryParser parser;

  /**
   * Initializes query parser object.
   */
  @Before
  public void setUp() {
    parser = new QueryParserImpl();
  }

  @Test
  public void testCreateSingleEvent() {
    ParserContext result = parser.execute(
        "create event Meeting from 2024-10-27T10::00 to 2024-10-27T11::00");
    assertEquals(QueryType.CREATE, result.getQueryType());
    assertEquals("Meeting", result.getContextParam(ParserContext.SupportedParams.SUBJECT));
    assertEquals("2024-10-27T10::00", result.getContextParam(ParserContext.SupportedParams.FROM));
    assertEquals("2024-10-27T11::00", result.getContextParam(ParserContext.SupportedParams.TO));
  }

  @Test
  public void testCreateSingleAllDayEvent() {
    ParserContext result = parser.execute("create event Birthday on 2024-12-25");

    assertEquals(QueryType.CREATE, result.getQueryType());
    assertEquals("Birthday", result.getContextParam(ParserContext.SupportedParams.SUBJECT));
    assertEquals("2024-12-25", result.getContextParam(ParserContext.SupportedParams.ON));
  }

  @Test
  public void testCreateSeriesWithOccurrence() {
    ParserContext result = parser.execute(
        "create event Standup from 2024-10-27T09::00 to "
            + "2024-10-27T09::30 repeats MTWRF for 10 times");

    assertEquals("MTWRF", result.getContextParam(ParserContext.SupportedParams.WEEKDAYS));
    assertEquals("10", result.getContextParam(ParserContext.SupportedParams.N_REPEATS));
    assertNull(result.getContextParam(ParserContext.SupportedParams.UNTIL));
  }

  @Test
  public void testCreateSeriesWithUntilDate() {
    ParserContext result = parser.execute(
        "create event Yoga on 2024-10-27 repeats MW until 2024-12-31");

    assertEquals("MW", result.getContextParam(ParserContext.SupportedParams.WEEKDAYS));
    assertEquals("2024-12-31", result.getContextParam(ParserContext.SupportedParams.UNTIL));
    assertNull(result.getContextParam(ParserContext.SupportedParams.N_REPEATS));
  }

  @Test
  public void testEditSingleEvent() {
    ParserContext result = parser.execute(
        "edit event subject Meeting from 2024-10-27T10::00 to "
            + "2024-10-27T11::00 with \"New Meeting\"");

    assertEquals(QueryType.EDIT, result.getQueryType());
    assertEquals("event", result.getContextParam(ParserContext.SupportedParams.EDIT_EVENT_TYPE));
  }

  @Test
  public void testEditSingleEventWithLongDescription() {
    ParserContext result = parser.execute(
        "edit event description Meeting from 2024-10-27T10::00 to "
            + "2024-10-27T11::00 with \"New Description\"");

    assertEquals(QueryType.EDIT, result.getQueryType());
    assertEquals("event", result.getContextParam(ParserContext.SupportedParams.EDIT_EVENT_TYPE));
    assertEquals(
        "New Description",
        result.getContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_VALUE)
    );
  }

  @Test
  public void testExportCalendar() {
    ParserContext result = parser.execute("export cal events.csv");

    assertEquals(QueryType.EXPORT, result.getQueryType());
    assertEquals("events.csv", result.getContextParam(ParserContext.SupportedParams.FILENAME));
  }

  @Test
  public void testExportCalendarAsIcal() {
    ParserContext result = parser.execute("export cal events.ical");

    assertEquals(QueryType.EXPORT, result.getQueryType());
    assertEquals("events.ical", result.getContextParam(ParserContext.SupportedParams.FILENAME));
  }

  @Test
  public void testExportCalendarAsIcs() {
    ParserContext result = parser.execute("export cal events.ics");

    assertEquals(QueryType.EXPORT, result.getQueryType());
    assertEquals("events.ics", result.getContextParam(ParserContext.SupportedParams.FILENAME));
  }

  @Test(expected = IncorrectQueryException.class)
  public void testExportInvalidFilename() {
    parser.execute("export cal events.txt");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testExportFilenameWithSpaces() {
    parser.execute("export cal my events.csv");
  }

  @Test
  public void testShowStatus() {
    ParserContext result = parser.execute("show status on 2024-10-27T14::30");

    assertEquals(QueryType.SHOW, result.getQueryType());
    assertEquals("2024-10-27T14::30", result.getContextParam(ParserContext.SupportedParams.ON));
  }

  @Test
  public void testExit() throws IncorrectQueryException {
    ParserContext result = parser.execute("exit");
    assertEquals(QueryType.EXIT, result.getQueryType());
  }

  @Test(expected = IncorrectQueryException.class)
  public void testInvalidCommand() {
    parser.execute("delete event Meeting");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testIncompleteQuery() {
    parser.execute("create event");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testInvalidDateFormat() {
    parser.execute("create event Meeting on 27-10-2024");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testInvalidWeekdays() {
    parser.execute("create event Meeting on 2024-10-27 repeats XYZ for 5 times");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testMissingRequiredToken() {
    parser.execute("create event Meeting from 2024-10-27T10::00");
  }

  @Test
  public void testCaseInsensitiveCommands() {
    ParserContext result = parser.execute("exit");
    ParserContext result2 = parser.execute("EXIT");
    ParserContext result3 = parser.execute("Exit");
    assertEquals(QueryType.EXIT, result.getQueryType());
    assertEquals(QueryType.EXIT, result2.getQueryType());
    assertEquals(QueryType.EXIT, result3.getQueryType());
  }

  @Test(expected = IncorrectQueryException.class)
  public void testInvalidEditType() {
    parser.execute(
        "edit eve subject Meeting from 2024-10-27T10::00 to "
            + "2024-10-27T11::00 with \"New Meeting\"");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testEditEventWithInvalidProperty() {
    parser.execute(
        "edit event repeats Meeting from 2024-10-27T10::00 to 2024-10-27T11::00 with NewValue");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testEditEventStartWithInvalidDateTime() throws IncorrectQueryException {
    parser.execute(
        "edit event start Meeting from 2024-10-27T10:00 to 2024-10-27T11:00 with 2024-10-27");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testPrintInvalidTokenAfterPrint() throws IncorrectQueryException {
    parser.execute("print something");
  }

  @Test
  public void testPrintEventsOn() throws IncorrectQueryException {
    ParserContext result = parser.execute("print events on 2024-10-27");
    assertEquals(QueryType.PRINT, result.getQueryType());
    assertEquals("2024-10-27", result.getContextParam(ParserContext.SupportedParams.ON));
  }

  @Test(expected = IncorrectQueryException.class)
  public void testPrintInvalidTokenAfterPrintEvents() throws IncorrectQueryException {
    parser.execute("print events until");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testPrintIncomplete() {
    parser.execute("print");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testInvalidTokenAfterExport() {
    parser.execute("export calendar");
  }

  @Test
  public void testExportFile() {
    ParserContext result = parser.execute("export cal filename.csv");
    assertEquals(QueryType.EXPORT, result.getQueryType());
    assertEquals("filename.csv", result.getContextParam(ParserContext.SupportedParams.FILENAME));
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCreateInvalidTokenAfterRepeats() {
    parser.execute("create event yellow on 2025-10-24 repeats MTW for");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCreateInvalidTokenAfterFor() {
    parser.execute("create event yellow on 2025-10-24 repeats MTW for y");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCreateInvalidTokenAfterUntil() {
    parser.execute("create event yellow on 2025-10-24 repeats MTW for 4");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCreateSeriesInvalidDateFormat() {
    parser.execute("create event Meeting on 2024-10-27 repeats MW until 10-27-2024");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCreateSeriesMissingTimes() {
    parser.execute("create event Meeting on 2024-10-27 repeats MW for 10 occurrences");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCreateSeriesExtraTokenAfterTimes() {
    parser.execute("create event Meeting on 2024-10-27 repeats MW for 10 times extra");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCreateSeriesExtraTokenAfterUntilDate() {
    parser.execute("create event Meeting on 2024-10-27 repeats MW until 2024-12-31 extra");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCreateSeriesExtraTokenAfterOnDate() {
    parser.execute("create event Meeting on 2024-10-27 extra");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCreateEventInvalidTokenAfterSubject() {
    parser.execute("create event Meeting at");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCreateEventEmptyQuotedSubject() {
    parser.execute("create event \"\" from 2024-10-27T10::00 to 2024-10-27T11::00");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCreateEventMultiWordSubjectNoClosingQuote() {
    parser.execute("create event \"Team Meeting from 2024-10-27T10::00");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCreateEventInvalidDateTimeAfterFrom() {
    parser.execute("create event Meeting from 2024-10-27");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testEditEventInvalidTokenAfterFromDateTime() {
    parser.execute("edit event subject Meeting from 2024-10-27T10::00 at");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCreateEventInvalidDateTimeAfterTo() {
    parser.execute("create event Meeting from 2024-10-27T10::00 to 2024-10-27");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCreateEventInvalidTokenAfterToDateTime() {
    parser.execute("create event Meeting from 2024-10-27T10::00 to 2024-10-27T11::00 every");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testEditEventInvalidTokenAfterToDateTime() {
    parser.execute("edit event subject Meeting from 2024-10-27T10::00 to 2024-10-27T11::00 at");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCreateEventInvalidTokenAfterOnDate() {
    parser.execute("create event Meeting on 2024-10-27 every");
  }

  @Test
  public void testCreateEventWithQuotedSubject() {
    ParserContext result = parser.execute(
        "create event \"Team Meeting\" from 2024-10-27T10::00 to 2024-10-27T11::00");
    assertEquals("Team Meeting", result.getContextParam(ParserContext.SupportedParams.SUBJECT));
  }

  @Test(expected = IncorrectQueryException.class)
  public void testEditEventEndWithInvalidDateTime() {
    parser.execute(
        "edit event end Meeting from 2024-10-27T10::00 to 2024-10-27T11::00 with InvalidDate");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testEditEventStartWithPlainText() {
    parser.execute(
        "edit event start Meeting from 2024-10-27T10::00 to 2024-10-27T11::00 with tomorrow");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testEditEventExtraTokenAfterProperty() {
    parser.execute(
        "edit event subject Meeting from 2024-10-27T10::00 to "
            + "2024-10-27T11::00 with NewSubject extra");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testEditEventsExtraTokenAfterProperty() {
    parser.execute("edit events location Meeting from 2024-10-27T10::00 with NewLocation extra");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testEditSeriesExtraTokenAfterProperty() {
    parser.execute("edit series status Meeting from 2024-10-27T10::00 with Private extra");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testExportExtraTokenAfterFilename() {
    parser.execute("export cal events.csv extra");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testShowInvalidTokenAfterShow() {
    parser.execute("show events");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testShowStatusInvalidToken() {
    parser.execute("show status at 2024-10-27T14::30");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testExitExtraToken() {
    parser.execute("exit now");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testPrintEventsIncomplete() {
    parser.execute("print events");
  }

  @Test
  public void testEditEventStartWithValidDateTime() {
    ParserContext result = parser.execute(
        "edit event start Meeting from 2024-10-27T10::00 to 2024-10-27T11::00 "
            + "with 2024-10-27T09::00");
    assertEquals(QueryType.EDIT, result.getQueryType());
    assertEquals("start", result.getContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_KEY));
    assertEquals("2024-10-27T09::00",
        result.getContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_VALUE));
  }

  @Test
  public void testEditEventEndWithValidDateTime() {
    ParserContext result = parser.execute(
        "edit event end Meeting from 2024-10-27T10::00 to "
            + "2024-10-27T11::00 with 2024-10-27T12::00");
    assertEquals(QueryType.EDIT, result.getQueryType());
    assertEquals("end", result.getContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_KEY));
    assertEquals("2024-10-27T12::00",
        result.getContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_VALUE));
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCreateEventInvalidTokenAfterFromDate() {
    parser.execute(
        "create event meeting from 2025-10-24T06::00 euu");
  }

  @Test(expected = NullPointerException.class)
  public void testEmptyStringQuery() {
    parser.execute("");
  }

  @Test
  public void testPrintInvalidTokenErrorMessage() {
    try {
      parser.execute("print something");
    } catch (IncorrectQueryException e) {
      assertTrue(e.getMessage().contains("expected \"events\""));
      assertTrue(e.getMessage().contains("something"));
    }
  }

  @Test
  public void testPrintEventsInvalidTokenErrorMessage() {
    try {
      parser.execute("print events until");
    } catch (IncorrectQueryException e) {
      assertTrue(e.getMessage().contains("expected \"on\" or \"from\""));
      assertTrue(e.getMessage().contains("until"));
    }
  }

  @Test(expected = IncorrectQueryException.class)
  public void testNonNumberForOccurrence() {
    parser.execute("create event Meeting on 2024-10-27 repeats MW for abc times");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testLettersInsteadOfNumber() {
    parser.execute("create event Meeting on 2024-10-27 repeats MW for ten times");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testMultipleInvalidTokens() {
    parser.execute("create invalid1 invalid2");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testConsecutiveBadTokens() {
    parser.execute("create event Meeting wrong1 wrong2");
  }

  @Test
  public void testExportErrorMessage() {
    try {
      parser.execute("export calendar");
      fail("Should have thrown IncorrectQueryException");
    } catch (IncorrectQueryException e) {
      assertTrue(e.getMessage().contains("expected \"cal\""));
    }
  }

  @Test(expected = IncorrectQueryException.class)
  public void testExportIncomplete() {
    parser.execute("export");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testExportCalIncomplete() {
    parser.execute("export cal");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testShowIncomplete() {
    parser.execute("show");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testShowStatusIncomplete() {
    parser.execute("show status");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditEventMissingEndDateTime() {
    ParserContext context = new ParserContext();
    context.setQueryType(QueryType.EDIT);
    context.setContextParam(ParserContext.SupportedParams.EDIT_EVENT_TYPE, "event");
    context.setContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_KEY, "subject");
    context.setContextParam(ParserContext.SupportedParams.SUBJECT, "Meeting");
    context.setContextParam(ParserContext.SupportedParams.FROM, "2024-10-27T10::00");
    context.setContextParam(ParserContext.SupportedParams.TO, null);
    context.setContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_VALUE, "New Meeting");

    QueryType.EDIT.performQueryAction(null, context);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testEditEventWithEmptyEndDateTime() {
    ParserContext context = new ParserContext();
    context.setQueryType(QueryType.EDIT);
    context.setContextParam(ParserContext.SupportedParams.EDIT_EVENT_TYPE, "event");
    context.setContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_KEY, "subject");
    context.setContextParam(ParserContext.SupportedParams.SUBJECT, "Meeting");
    context.setContextParam(ParserContext.SupportedParams.FROM, "2024-10-27T10::00");
    context.setContextParam(ParserContext.SupportedParams.TO, "   ");
    context.setContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_VALUE, "New Meeting");

    QueryType.EDIT.performQueryAction(null, context);
  }

  @Test(expected = IncorrectQueryException.class)
  public void testErrorAfterCalendarName() {
    parser.execute("create calendar --name cal1");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testErrorAfterCalendar() {
    parser.execute("create calendar --name");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testErrorAfterTimeZone() {
    parser.execute("create calendar --name cal2 --timezone");
  }

  @Test
  public void testCreateCalendar() {
    ParserContext result = parser.execute("create calendar --name cal1 --timezone Asia/Kolkata");
    assertEquals(QueryType.CREATE, result.getQueryType());
    assertEquals("cal1", result.getContextParam(ParserContext.SupportedParams.CALENDAR_NAME));
    assertEquals("Asia/Kolkata", result.getContextParam(ParserContext.SupportedParams.TIMEZONE));
  }

  @Test
  public void testCopyEvent() {
    ParserContext result = parser.execute(
        "copy event Meeting on 2024-10-27T14::00 --target Cal2 to 2024-10-28T10::00");
    assertEquals(QueryType.COPY, result.getQueryType());
    assertEquals("Meeting", result.getContextParam(ParserContext.SupportedParams.SUBJECT));
    assertEquals("2024-10-27T14::00", result.getContextParam(ParserContext.SupportedParams.ON));
    assertEquals("Cal2", result.getContextParam(ParserContext.SupportedParams.CALENDAR_NAME));
    assertEquals("2024-10-28T10::00",
        result.getContextParam(ParserContext.SupportedParams.COPY_TO));
  }

  @Test
  public void testCopyEventsOnDate() {
    ParserContext result = parser.execute(
        "copy events on 2024-10-27 --target WorkCal to 2024-11-15");
    assertEquals(QueryType.COPY, result.getQueryType());
    assertEquals("2024-10-27", result.getContextParam(ParserContext.SupportedParams.ON));
    assertEquals("WorkCal", result.getContextParam(ParserContext.SupportedParams.CALENDAR_NAME));
    assertEquals("2024-11-15", result.getContextParam(ParserContext.SupportedParams.COPY_TO));
  }

  @Test
  public void testCopyEventsBetweenDates() {
    ParserContext result = parser.execute(
        "copy events between 2024-09-05 and 2024-12-18 --target Spring2025 to 2025-01-08");
    assertEquals(QueryType.COPY, result.getQueryType());
    assertEquals("2024-09-05", result.getContextParam(ParserContext.SupportedParams.FROM));
    assertEquals("2024-12-18", result.getContextParam(ParserContext.SupportedParams.TO));
    assertEquals("Spring2025", result.getContextParam(ParserContext.SupportedParams.CALENDAR_NAME));
    assertEquals("2025-01-08", result.getContextParam(ParserContext.SupportedParams.COPY_TO));
  }

  @Test
  public void testEditCalendarProperty() {
    ParserContext result = parser.execute(
        "edit calendar --name MyCalendar --property timezone America/Los_Angeles"
    );

    assertEquals(QueryType.EDIT, result.getQueryType());
    assertEquals("MyCalendar", result.getContextParam(ParserContext.SupportedParams.CALENDAR_NAME));
    assertEquals("timezone",
        result.getContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_KEY));
    assertEquals("America/Los_Angeles",
        result.getContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_VALUE));
  }

  @Test
  public void testEditCalendarName() {
    ParserContext result = parser.execute(
        "edit calendar --name OldName --property name NewName");
    assertEquals(QueryType.EDIT, result.getQueryType());
    assertEquals("OldName", result.getContextParam(ParserContext.SupportedParams.CALENDAR_NAME));
    assertEquals("NewName",
        result.getContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_VALUE));
    assertEquals("name", result.getContextParam(ParserContext.SupportedParams.EDIT_PROPERTY_KEY));
  }

  @Test(expected = IncorrectQueryException.class)
  public void testEditCalendarInvalidTokenAfterName() {
    parser.execute("edit calendar --name MyCalendar invalid");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testUseCalendarInvalidTokenAfterName() {
    parser.execute("use calendar --name MyCal invalid");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCopyInvalidTokenAfterTargetName() {
    parser.execute("copy event Meeting on 2024-10-27T14::00 --target Cal2 invalid");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testUseCalendarIncomplete() {
    parser.execute("use calendar --name");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testUseCalendarMissingName() {
    parser.execute("use calendar");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCreateCalendarExtraTokenAfterTimezone() {
    parser.execute("create calendar --name Cal1 --timezone America/New_York extra");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testUseCalendarExtraTokenAfterName() {
    parser.execute("use calendar --name Cal1 extra");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testEditCalendarPropertyExtraToken() {
    parser.execute("edit calendar --name Cal1 --property timezone America/Chicago extra");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testCreateCalendarInvalidName() {
    parser.execute("create calendar --name \"invalid name\" --timezone America/New_York");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testEditCalendarInvalidProperty() {
    parser.execute("edit calendar --name Cal1 --property invalidproperty NewValue");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testEditCalendarWithLocationProperty() {
    parser.execute("edit calendar --name Cal1 --property location Boston");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testInvalidCopyKeywordCommand() {
    parser.execute(
        "copy eventz between 2025-02-01T00::00 and 2025-02-01T01::00 --target "
            + "calendar1 to 2025-01-02T03::00"
    );
  }

  @Test(expected = IncorrectQueryException.class)
  public void testIncompleteCopyCommand1() {
    parser.execute(
        "copy events between 2025-02-01T00::00 and 2025-02-01T01::00 --target "
            + "calendar1 to"
    );
  }

  @Test(expected = IncorrectQueryException.class)
  public void testIncompleteCopyCommand2() {
    parser.execute("copy");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testIncompleteCopyCommand3() {
    parser.execute("copy events");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testIncompleteCopyCommand4() {
    parser.execute("copy events from");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testIncompleteCopyCommand5() {
    parser.execute("copy events on");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testIncompleteCopyCommand6() {
    parser.execute("copy events between");
  }

  @Test(expected = IncorrectQueryException.class)
  public void testIncompleteCopyCommand7() {
    parser.execute("copy events between 2025-01-02 ");
  }

}
