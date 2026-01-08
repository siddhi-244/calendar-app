# Changes made in Calendar Application

## View Changes

A new interface for gui views has been created. Following new components have been added:

### Core GUI Components
- created CalendarGraphicalUserInterfaceView as main GUI entry point using Swing framework with maximized window display.
- implemented AbstractComponentCreator as base class for all UI components with shared styling methods and pink color palette constants.
- added ComponentCreator interface defining createComponent contract for all view components.

### Component Creators
- created CalendarTopBarCreator displaying active calendar name, timezone, and action buttons for creating calendars and exporting.
- implemented CalendarLeftSidebarCreator showing list of all calendars with color-coded rendering using ColoredCalendarListRenderer with 6 distinct colors.
- built CalendarCenterMonthViewCreator with full month calendar grid view, supporting month navigation, day selection, and event indicators.
- developed CalendarRightPanelCreator displaying scheduled events for selected day with scrollable event cards.

### Custom Components
- implemented DatePicker component with popup calendar dialog for intuitive date selection.
- DatePicker shows formatted date button (MM/dd/yyyy) that opens modal calendar popup on click.
- calendar popup supports month navigation and highlights today, selected date, and provides hover effects.
- created LabeledField component supporting text input, combo box selection, and multi-line text area with consistent styling.

### Dialog System

- created AbstractDialogCreator as base for all dialog windows with consistent sizing, positioning, and styling.
- implemented AbstractMessageDialogCreator for success and error message dialogs.
- added SuccessMessageDialog with green color scheme and success accent for positive feedback.
- built ErrorMessageDialog with red/pink color scheme for error notifications.
- all message dialogs include centered title, message text, and "Got it!" dismissal button.

## Controller Changes

A new controller which uses the GUI view and previous model is created. 

- implemented GuiCalendarControllerImpl bridging GUI view with MultipleCalendar model.
- created CalendarActions interface defining all action handlers for various actions like click and button presses on the gui.

# Features

All the features that were supported in command mode are supported in this GUI mode. These include:

- creating calendars
- editing calendars
- creating single event
- creating recurring events
- editing single event
- editing all events in series
- editing all events in future in series
- exporting calendar
- copying events between calendars
- viewing events