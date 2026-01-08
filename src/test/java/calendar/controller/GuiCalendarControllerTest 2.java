package calendar.controller;

import static org.testng.AssertJUnit.assertFalse;
import static org.testng.AssertJUnit.assertTrue;

import calendar.helper.MockCalendarModel;
import calendar.helper.MockGuiView;
import calendar.model.Event;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Map;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

/**
 * Represents tests for {@link GuiCalendarControllerImpl}. This class uses mocks
 * to test the gui controller, and thus it does not need any Swing ADT threads or
 * actual windows to test.
 */
public class GuiCalendarControllerTest {

  private MockCalendarModel model;
  private MockGuiView view;
  private CalendarActions actions;

  /**
   * Sets up the controller with the mock model and mock view. Also sets the actions
   * to created {@link GuiCalendarControllerImpl} object.
   */
  @Before
  public void setUp() {
    model = new MockCalendarModel();
    view = new MockGuiView();
    GuiCalendarControllerImpl controllerImpl = new GuiCalendarControllerImpl(model, view);
    actions = controllerImpl;
    controllerImpl.run();
    model.clear();
    view.clear();
  }

  /**
   * Deletes the created files by the tests in this class.
   *
   * @throws IOException when error occurs while deleting files
   */
  @AfterClass
  public static void tearDown() throws IOException {
    Files.deleteIfExists(Paths.get("test.csv"));
    Files.deleteIfExists(Paths.get("test.ics"));
  }

  @Test
  public void imitateCreateButtonPressed() {
    actions.createCalendarButtonPressed("New Calendar", "America/New_York");
    checkMethodCalledForModel("createCalendar(New Calendar, America/New_York)");
    checkMethodCalledForView("publishAllCalendarList([])");
    checkMethodCalledForView("publishSuccessMessage(Success!, Calendar created successfully)");
  }

  @Test
  public void imitateCreateButtonPressedOnFail() {
    model.fail();
    actions.createCalendarButtonPressed("New Calendar", "America/New_York");
    checkMethodCalledForView("publishErrorMessage(Error!, Calendar with name already exists)");
  }

  @Test
  public void imitateEditPressedWithSameName() {
    actions.editCalendarButtonPressed("Default", "America/New_York");
    assertFalse(model.getAction().contains("editCalendarProperty(Default, name, Default)"));
  }

  @Test
  public void imitateEditButtonPressed() {
    actions.editCalendarButtonPressed("New Calendar", "America/New_York");
    checkMethodCalledForModel("editCalendarProperty(Default, name, New Calendar)");
    checkMethodCalledForModel("editCalendarProperty(New Calendar, timezone, America/New_York)");
    checkMethodCalledForView("publishAllCalendarList([])");
    checkMethodCalledForView("publishEventsList([])");
    checkMethodCalledForView("publishSuccessMessage(Success!, Calendar edited successfully)");
  }

  @Test
  public void imitateEditButtonPressedOnFail() {
    model.fail();
    actions.editCalendarButtonPressed("New Calendar", "America/New_York");
    checkMethodCalledForView("publishErrorMessage(Error!, Calendar with name already exists)");
  }

  @Test
  public void imitateSingleEventEditButtonPressed() {
    actions.editSingleEventButtonPressed(
        "imitate",
        "2025-11-23T00::00",
        "2025-11-23T23::59",
        Map.of("subject", "imitate2")
    );
    checkMethodCalledForModel(
        "editSingleEvent(imitate, 2025-11-23T00::00, 2025-11-23T23::59, {subject=imitate2})"
    );
    checkMethodCalledForView("publishEventsList([])");
    checkMethodCalledForView("publishSuccessMessage(Success!, Edit success)");
  }

  @Test
  public void imitateSingleEventEditButtonPressedOnFail() {
    model.fail();
    actions.editSingleEventButtonPressed(
        "imitate",
        "2025-11-23T00::00",
        "2025-11-23T23::59",
        Map.of("subject", "imitate2")
    );
    checkMethodCalledForView("publishErrorMessage(Error!, Some error occurred while editing)");
  }

  @Test
  public void imitateSeriesEventsEditButtonPressed() {
    actions.editSeriesEventsButtonPressed(
        "imitate",
        "2025-11-23T00::00",
        Map.of("subject", "imitate2")
    );
    checkMethodCalledForModel("editSeriesEvents(imitate, 2025-11-23T00::00, {subject=imitate2})");
    checkMethodCalledForView("publishEventsList([])");
    checkMethodCalledForView("publishSuccessMessage(Success!, Edit success)");
  }

  @Test
  public void imitateSeriesEventsEditButtonPressedOnFail() {
    model.fail();
    actions.editSeriesEventsButtonPressed(
        "imitate",
        "2025-11-23T00::00",
        Map.of("subject", "imitate2")
    );
    checkMethodCalledForView("publishErrorMessage(Error!, Some error occurred while editing)");
  }

  @Test
  public void imitateFutureEventsEditButtonPressed() {
    actions.editFutureEventsButtonPressed(
        "imitate",
        "2025-11-23T00::00",
        Map.of("subject", "imitate2")
    );
    checkMethodCalledForModel("editFutureEvents(imitate, 2025-11-23T00::00, {subject=imitate2})");
    checkMethodCalledForView("publishEventsList([])");
    checkMethodCalledForView("publishSuccessMessage(Success!, Edit success)");
  }

  @Test
  public void imitateFutureEventsEditButtonPressedOnFail() {
    model.fail();
    actions.editFutureEventsButtonPressed(
        "imitate",
        "2025-11-23T00::00",
        Map.of("subject", "imitate2")
    );
    checkMethodCalledForView("publishErrorMessage(Error!, Some error occurred while editing)");
  }

  @Test
  public void imitateCalendarListSelectionClicked() {
    actions.calendarListSelectionClicked("Another Calendar");
    checkMethodCalledForModel("useCalendar(Another Calendar)");
    checkMethodCalledForView("publishEventsList([])");
    checkMethodCalledForView("publishActiveCalendar(Another Calendar, America/New_York)");
  }

  @Test
  public void imitateDayTileClicked() {
    actions.dayTileClicked(LocalDate.of(2025, 11, 25));
    checkMethodCalledForView("changeSelectedDate(2025-11-25)");
    checkMethodCalledForView("publishEventsList([])");
  }

  @Test
  public void imitateCreateSingleEventButtonPressed() {
    Event event = new Event.EventBuilder("test", "2025-11-25T00::00", "2025-11-25T01::00")
        .location("Boston")
        .build();
    actions.createSingleEventButtonPressed(event);
    checkMethodCalledForModel("createEvent(" + event.toString() + ")");
    checkMethodCalledForView("publishEventsList([])");
    checkMethodCalledForView("publishSuccessMessage(Success!, Event created successfully)");
  }

  @Test
  public void imitateCreateSingleEventButtonPressedOnFail() {
    model.fail();
    Event event = new Event.EventBuilder("test", "2025-11-25T00::00", "2025-11-25T01::00")
        .location("Boston")
        .build();
    actions.createSingleEventButtonPressed(event);
    checkMethodCalledForView("publishErrorMessage(Error!, Event creation failed)");
  }

  @Test
  public void imitateCreateRecurringEventForButtonPressed() {
    Event event = new Event.EventBuilder("test", "2025-11-25T00::00", "2025-11-25T01::00")
        .location("Boston")
        .build();
    actions.createRecurringEventForTimesButtonPressed(event, "MW", 5);
    checkMethodCalledForModel("createEvent(" + event.toString() + ", MW, 5, null)");
    checkMethodCalledForView("publishEventsList([])");
    checkMethodCalledForView("publishSuccessMessage(Success!, Events created successfully)");
  }

  @Test
  public void imitateCreateRecurringEventForButtonPressedOnFail() {
    model.fail();
    Event event = new Event.EventBuilder("test", "2025-11-25T00::00", "2025-11-25T01::00")
        .location("Boston")
        .build();
    actions.createRecurringEventForTimesButtonPressed(event, "MW", 5);
    checkMethodCalledForView("publishErrorMessage(Error!, Event creation failed)");
  }

  @Test
  public void imitateCreateRecurringEventUntilButtonPressed() {
    Event event = new Event.EventBuilder("test", "2025-11-25T00::00", "2025-11-25T01::00")
        .location("Boston")
        .build();
    actions.createRecurringEventUntilDateButtonPressed(event, "MW", "2025-31-11");
    checkMethodCalledForModel("createEvent(" + event.toString() + ", MW, null, 2025-31-11)");
    checkMethodCalledForView("publishEventsList([])");
    checkMethodCalledForView("publishSuccessMessage(Success!, Events created successfully)");
  }

  @Test
  public void imitateCreateRecurringEventUntilButtonPressedOnFail() {
    model.fail();
    Event event = new Event.EventBuilder("test", "2025-11-25T00::00", "2025-11-25T01::00")
        .location("Boston")
        .build();
    actions.createRecurringEventUntilDateButtonPressed(event, "MW", "2025-31-11");
    checkMethodCalledForView("publishErrorMessage(Error!, Event creation failed)");
  }

  @Test
  public void imitateCopyEventButtonPressed() {
    actions.copySingleEventButtonPressed(
        "test", "2025-11-23T00::00", "calendar2", "2025-11-23T01::00"
    );
    checkMethodCalledForModel("copyEvent(test, 2025-11-23T00::00, calendar2)");
    checkMethodCalledForView("publishSuccessMessage(Success!, Event copied successfully)");
  }

  @Test
  public void imitateCopyEventButtonPressedOnFail() {
    model.fail();
    actions.copySingleEventButtonPressed(
        "test", "2025-11-23T00::00", "calendar2", "2025-11-23T01::00"
    );
    checkMethodCalledForView(
        "publishErrorMessage(Error!, Duplicate event observed while copying!)"
    );
  }

  @Test
  public void imitateCopyEventsForRangeButtonPressed() {
    actions.copyEventsForRangeButtonPressed(
        "2025-11-20", "2025-11-23", "calendar2", "2025-11-23"
    );
    checkMethodCalledForModel("copyEventsBetweenDates(2025-11-20, 2025-11-23, calendar2)");
    checkMethodCalledForView("publishSuccessMessage(Success!, All events copied successfully)");
  }

  @Test
  public void imitateCopyEventsForRangeButtonPressedOnFail() {
    model.fail();
    actions.copyEventsForRangeButtonPressed(
        "2025-11-20", "2025-11-23", "calendar2", "2025-11-23"
    );
    checkMethodCalledForView(
        "publishErrorMessage(Error!, Duplicate event observed while copying!)");
  }

  @Test
  public void imitateExportCalendarButtonPressed() {
    actions.exportCalendarButtonPressed("test", "test.csv", "csv");
    actions.exportCalendarButtonPressed("test", "test.ics", "ics");
    assertTrue(Files.exists(Paths.get("test.csv")));
    assertTrue(Files.exists(Paths.get("test.ics")));
    checkMethodCalledForView("publishSuccessMessage(Success!, Calendar exported successfully)");
  }

  @Test
  public void imitateExportCalendarButtonPressedOnFail() {
    model.fail();
    actions.exportCalendarButtonPressed("test", "test.ics", "ics");
    checkMethodCalledForView("publishErrorMessage(Error!, Error while exporting calendar)");
  }

  private void checkMethodCalledForModel(String signature) {
    assertTrue(model.getAction().contains(signature));
  }

  private void checkMethodCalledForView(String signature) {
    assertTrue(view.getAction().contains(signature));
  }

}
