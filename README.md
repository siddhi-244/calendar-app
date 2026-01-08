# Group Pikachus Calendar Application

## Instructions to run the calendar jar

This calendar supports accepting commands from 3 input modes. The
user can either start interactively in which they can type the command
in command line standard input and will see the output of the commands
on the standard output. There is another mode called headless mode in
which user can specify the file from which to accept the input commands.
There is third mode which will start if the jar is not given any arguments
in command line. This will open a GUI for application.

The mode can be specified using command line arguments to the calendar
jar. The jar can accept one argument "mode" which takes either of the
two values - interactive or headless. If this mode is not specified, then
the application will assume interactive mode and will wait for user to type
commands in the standard input.

To run with GUI mode:

`java -jar calendar.jar`

This will open a GUI window. Use following instructions to operate the GUI window:

- There will be a default calendar created initially with name "Default". It will contain the system timezone.
- Use "Create Calenadar" button to create any new calenadr.
- First select the calendar in left list to create event. After selecting, you will be able to see if there are
  any events scheduled on selected day or not. The days with events scheduled will have a pink ribbon on their bottom.
- To create event, use "Create Event" button.
- To edit calendar properties, use "Edit Calendar" button in left panel.
- To copy events, use copy events button in the left panel.
- To see events, click on the day when the event is scheduled. You will see list of events in the right panel.
- To edit event, click on the event shown in right panel. Edit box will appear.

## Interactive and Headless (Commands mode)

To run application using commands, follow below instructions:

`java -jar calendar.jar --mode interactive`

To run with headless mode, user has to specify a filename from which to
fetch the commands.

`java -jar calendar.jar --mode headless <path to file>`

In either modes, the output will be printed to standard output and can
be redirected using command line to some file.

## Sample Usage

Dates use the format `YYYY-MM-DD`.  
Times use the format `hh:mm`.  
Combined date and time use the format `YYYY-MM-DDThh::mm`.

---

## Calendar Level Commands

### Creating a new calendar

In order to provide any new commands like create event, edit event, inquire
the status at a time etc., a calendar should be selected. Initially, there
will be no calendar created by default, so providing commands would create
error. Thus, a calendar first needs to be created with a timezone and then
the user needs to specify to use this calendar in order to further provide
any other commands.

To create a calendar, use command as follows:
```
create calendar --name calendar1 --timezone America/New_York
```

### Selecting a calendar to use
```
use calendar --name calendar1
```

### Editing name of calendar
```
edit calendar --name calendar1 --property name calendar2
```

### Editing timezone of calendar
```
edit calendar --name calendar1 --property timezone America/Los_Angeles
```

## Event Level Commands

## 1. Creating Events

### Single Event
```
create event Meeting from 2025-11-01T09::00 to 2025-11-01T10::00
```

### Repeating Event (Fixed Count)
```
create event "Team Sync" from 2025-11-01T09::00 to 2025-11-01T10::00 repeats MR for 5 times
```

### Repeating Event (Until Date)
```
create event "Yoga Class" from 2025-11-02T07::00 to 2025-11-02T08::00 repeats TR until 2025-12-31
```

### All-Day Event
```
create event Holiday on 2025-12-25
```

### All-Day Repeating Event (Fixed Count)
```
create event "Project Review" on 2025-11-04 repeats WF for 4 times
```

### All-Day Repeating Event (Until Date)
```
create event "Weekly Report" on 2025-11-05 repeats F until 2026-01-15
```

---

## 2. Editing Events

### Edit Single Instance
```
edit event location Meeting from 2025-11-01T09::00 to 2025-11-01T10::00 with Conference
```

### Edit Event Series from a Specific Date
```
edit events description "Team Sync" from 2025-11-08T09::00 with "Weekly progress updates"
```

### Edit Entire Series
```
edit series start "Yoga Class" from 2025-11-02T07::00 with 2025-11-02T07::30
```

---

## 3. Querying Events

### Events on a Specific Day
```
print events on 2025-11-01
```

### Events in a Time Interval
```
print events from 2025-11-01T00::00 to 2025-11-02T23::59
```

---

## 4. Copying events

### Copy single event
```
copy event "Meeting 1" on 2025-12-01T00::00 --target calendar1 to 2025-01-12T00::30
```

### Copy all events on a date
```
copy events on 2025-12-02 --target calendar1 to 2025-12-02
```

### Copy all events between a date range
```
copy events between 2025-12-01 and 2025-12-31 --target calendar1 to 2026-01-01
```

## 5. Miscellaneous Commands

### Export Calendar
```
export cal my_calendar.csv
```

### Check Status
```
show status on 2025-11-01T09::30
```

### Exit Program
```
exit
```

---

## Notes

- If a subject contains spaces, enclose it in double quotes.
- Commands are case-insensitive.
- Invalid commands produce descriptive error messages.
- Two events cannot share the same subject, start, and end time.