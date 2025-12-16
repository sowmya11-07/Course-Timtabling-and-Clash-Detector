import java.util.*;

class SectionEvent {
    String section;
    String subject;
    String teacher;
    int startTime;  // Minutes from midnight
    int duration;   // Duration in minutes

    public SectionEvent(String section, String subject, String teacher, int startTime, int duration) {
        this.section = section;
        this.subject = subject;
        this.teacher = teacher;
        this.startTime = startTime;
        this.duration = duration;
    }

    public int getEndTime() {
        return startTime + duration;
    }

    public boolean conflictsWith(SectionEvent other) {
        boolean timeOverlap =
                !(this.getEndTime() <= other.startTime ||
                  this.startTime >= other.getEndTime());

        return timeOverlap &&
               (this.section.equals(other.section) ||
                this.teacher.equals(other.teacher));
    }

    @Override
    public String toString() {
        return String.format(
                "%s - %s (%s): %s - %s",
                section, subject, teacher,
                formatTime(startTime),
                formatTime(getEndTime())
        );
    }

    private String formatTime(int minutes) {
        int hour = minutes / 60;
        int min = minutes % 60;
        return String.format("%02d:%02d", hour, min);
    }
}

public class MultiSectionTimetableResolver {

    private List<SectionEvent> allEvents = new ArrayList<>();
    private final int dayStart = 540;  // 09:00
    private final int dayEnd = 1020;   // 17:00

    private final Scanner scanner = new Scanner(System.in);

    public void addSectionTimetable(String section, List<String[]> events) {
        System.out.println("\n=== Enter timetable for " + section + " ===");

        for (String[] template : events) {
            System.out.print("Enter subject for " + template[0] + ": ");
            String subject = scanner.nextLine();

            System.out.print("Enter teacher for " + template[0] + ": ");
            String teacher = scanner.nextLine();

            System.out.print("Enter preferred start time (HH:MM): ");
            int startTime = timeToMinutes(scanner.nextLine());

            int duration = Integer.parseInt(template[1]);

            addAndResolve(new SectionEvent(section, subject, teacher, startTime, duration));
        }
    }

    public boolean addAndResolve(SectionEvent event) {
        if (hasConflict(event)) {
            System.out.println("❌ Conflict detected for " + event.subject);
            SectionEvent resolved = findBestSlot(event);

            if (resolved != null) {
                allEvents.add(resolved);
                System.out.println("✅ Rescheduled to: " + resolved);
                return true;
            } else {
                System.out.println("❌ No available slot found.");
                return false;
            }
        }

        allEvents.add(event);
        System.out.println("✅ Added: " + event);
        return true;
    }

    private boolean hasConflict(SectionEvent event) {
        for (SectionEvent existing : allEvents) {
            if (existing.conflictsWith(event)) {
                return true;
            }
        }
        return false;
    }

    private SectionEvent findBestSlot(SectionEvent original) {
        for (int start = dayStart; start + original.duration <= dayEnd; start += 15) {
            SectionEvent candidate = new SectionEvent(
                    original.section,
                    original.subject,
                    original.teacher,
                    start,
                    original.duration
            );

            if (!hasConflict(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    public static int timeToMinutes(String time) {
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 60 +
               Integer.parseInt(parts[1]);
    }

    public void printFinalTimetable() {
        System.out.println("\n================ FINAL TIMETABLE ================");

        Map<String, List<SectionEvent>> bySection = new TreeMap<>();

        for (SectionEvent event : allEvents) {
            bySection
                .computeIfAbsent(event.section, k -> new ArrayList<>())
                .add(event);
        }

        for (String section : bySection.keySet()) {
            System.out.println("\nSECTION: " + section);
            System.out.println("--------------------------------");

            List<SectionEvent> events = bySection.get(section);
            events.sort(Comparator.comparingInt(e -> e.startTime));

            for (SectionEvent e : events) {
                System.out.println(e);
                
            }
        }
    }

    public static void main(String[] args) {
        MultiSectionTimetableResolver resolver = new MultiSectionTimetableResolver();

        List<String[]> sectionA = Arrays.asList(
                new String[]{"Period 1", "90"},
                new String[]{"Period 2", "60"},
                new String[]{"Period 3", "60"},
                new String[]{"Period 4", "90"}
        );

        List<String[]> sectionB = Arrays.asList(
                new String[]{"Period 1", "60"},
                new String[]{"Period 2", "90"},
                new String[]{"Period 3", "60"},
                new String[]{"Period 4", "60"}
        );

        resolver.addSectionTimetable("Section-A", sectionA);
        resolver.addSectionTimetable("Section-B", sectionB);

        resolver.printFinalTimetable();
    }
}
