package data;

import model.Cohort;
import model.Group;
import model.Room;
import model.RoomType;
import model.Session;
import model.SessionType;
import model.Specialization;
import model.Subject;
import model.Teacher;
import search.DFS;
import state.Schedule;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ScheduleGenerator {
    private static final int SLOTS_PER_DAY = 9;
    private static final int FIRST_SLOT_MINUTES = 8 * 60 + 30;

    private ScheduleGenerator() {
    }

    public static Schedule generate(InputData data) {
        if (data == null) {
            throw new IllegalArgumentException("لا توجد بيانات لإنشاء الجدول.");
        }

        Map<String, Subject> subjectsByName = createSubjects(data.subjects);
        List<Cohort> cohorts = createCohorts(data.cohorts, subjectsByName);
        if (cohorts.isEmpty()) {
            throw new IllegalArgumentException("أضيفي دفعة واحدة على الأقل قبل إنشاء الجدول.");
        }

        List<Session> sessions = createSessions(cohorts);
        List<Teacher> teachers = createTeachers(data.teachers, subjectsByName);
        List<Room> rooms = createRooms(data.rooms);
        checkEverySessionHasATeacher(sessions, teachers);

        return new DFS(sessions, teachers, rooms).search();
    }

    private static Map<String, Subject> createSubjects(List<InputData.SubjectData> source) {
        Map<String, Subject> subjects = new LinkedHashMap<>();
        for (InputData.SubjectData item : requireList(source, "المواد")) {
            if (item == null) {
                throw new IllegalArgumentException("توجد مادة فارغة في المدخلات.");
            }
            String name = requireText(item.name, "اسم المادة");
            if (item.theoryHours < 1 || item.theoryHours > SLOTS_PER_DAY
                    || item.practicalHours < 1 || item.practicalHours > SLOTS_PER_DAY) {
                throw new IllegalArgumentException("عدد ساعات المادة غير صالح: " + name);
            }
            Subject subject = new Subject(name, item.theoryHours, item.practicalHours);
            if (subjects.putIfAbsent(name, subject) != null) {
                throw new IllegalArgumentException("اسم المادة مكرر: " + name);
            }
        }
        if (subjects.isEmpty()) {
            throw new IllegalArgumentException("أضيفي مادة واحدة على الأقل قبل إنشاء الجدول.");
        }
        return subjects;
    }

    private static List<Cohort> createCohorts(
            List<InputData.CohortData> source, Map<String, Subject> subjectsByName) {
        List<Cohort> cohorts = new ArrayList<>();
        for (InputData.CohortData item : requireList(source, "الدفعات")) {
            if (item == null) {
                throw new IllegalArgumentException("توجد دفعة فارغة في المدخلات.");
            }
            if (item.groups < 1) {
                throw new IllegalArgumentException("عدد مجموعات الدفعة يجب أن يكون أكبر من صفر.");
            }
            Specialization specialization = parseEnum(
                    Specialization.class, item.specialization, "تخصص الدفعة");
            Cohort cohort = new Cohort(item.year, specialization, item.groups);
            List<String> cohortSubjects = requireList(item.subjects, "مواد الدفعة");
            if (cohortSubjects.isEmpty()) {
                throw new IllegalArgumentException("أضيفي مادة واحدة على الأقل لكل دفعة.");
            }
            for (String subjectName : cohortSubjects) {
                cohort.addSubject(findSubject(subjectsByName, subjectName));
            }
            cohorts.add(cohort);
        }
        return cohorts;
    }

    private static List<Session> createSessions(List<Cohort> cohorts) {
        Map<Subject, Session> theoreticalSessions = new LinkedHashMap<>();
        List<Session> practicalSessions = new ArrayList<>();

        for (Cohort cohort : cohorts) {
            for (Subject subject : cohort.subjects) {
                Session session = theoreticalSessions.get(subject);
                if (session == null) {
                    session = new Session(subject, SessionType.THEORETICAL,
                            subject.num_of_hours_theoretical);
                    theoreticalSessions.put(subject, session);
                }
                session.addCohortToTheoreticalSession(cohort);
            }
        }

        for (Cohort cohort : cohorts) {
            for (int groupNumber = 1; groupNumber <= cohort.num_of_groups; groupNumber++) {
                Group group = new Group(groupNumber, cohort);
                for (Subject subject : cohort.subjects) {
                    practicalSessions.add(new Session(subject, SessionType.PRACTICAL,
                            group, subject.num_of_hours_practical));
                }
            }
        }

        List<Session> sessions = new ArrayList<>(theoreticalSessions.values());
        sessions.addAll(practicalSessions);
        return sessions;
    }

    private static List<Teacher> createTeachers(
            List<InputData.TeacherData> source, Map<String, Subject> subjectsByName) {
        List<Teacher> teachers = new ArrayList<>();
        for (InputData.TeacherData item : requireList(source, "المدرسون")) {
            if (item == null) {
                throw new IllegalArgumentException("يوجد مدرس فارغ في المدخلات.");
            }
            String name = requireText(item.name, "اسم المدرس");
            SessionType type = parseEnum(SessionType.class, item.type, "نوع جلسات المدرس");
            List<Subject> teacherSubjects = new ArrayList<>();
            for (String subjectName : requireList(item.subjects, "مواد المدرس")) {
                teacherSubjects.add(findSubject(subjectsByName, subjectName));
            }
            if (teacherSubjects.isEmpty()) {
                throw new IllegalArgumentException("اختاري مادة واحدة على الأقل للمدرس: " + name);
            }

            Teacher teacher = new Teacher(name, type, teacherSubjects);
            applyAvailability(teacher, requireList(item.available, "أوقات تفرغ المدرس"));
            teachers.add(teacher);
        }
        return teachers;
    }

    private static List<Room> createRooms(List<InputData.RoomData> source) {
        List<Room> rooms = new ArrayList<>();
        for (InputData.RoomData item : requireList(source, "القاعات")) {
            if (item == null) {
                throw new IllegalArgumentException("توجد قاعة فارغة في المدخلات.");
            }
            String name = requireText(item.name, "اسم القاعة");
            RoomType type = parseEnum(RoomType.class, item.type, "نوع القاعة");
            Room room = new Room(name, type);
            applyAvailability(room, requireList(item.available, "أوقات إتاحة القاعة"));
            rooms.add(room);
        }
        return rooms;
    }

    private static void applyAvailability(
            Teacher teacher, List<InputData.AvailabilityData> ranges) {
        for (InputData.AvailabilityData range : ranges) {
            int day = dayIndex(range);
            int start = slotIndex(range.from, "بداية فترة التفرغ");
            int end = slotIndex(range.to, "نهاية فترة التفرغ");
            validateRange(start, end);
            teacher.markAvailable(day, start, end);
        }
    }

    private static void applyAvailability(Room room, List<InputData.AvailabilityData> ranges) {
        for (InputData.AvailabilityData range : ranges) {
            int day = dayIndex(range);
            int start = slotIndex(range.from, "بداية فترة إتاحة القاعة");
            int end = slotIndex(range.to, "نهاية فترة إتاحة القاعة");
            validateRange(start, end);
            room.markAvailable(day, start, end);
        }
    }

    private static int dayIndex(InputData.AvailabilityData range) {
        if (range == null) {
            throw new IllegalArgumentException("توجد فترة إتاحة فارغة.");
        }
        DayOfWeek day = parseEnum(DayOfWeek.class, range.day, "يوم فترة الإتاحة");
        if (day == DayOfWeek.FRIDAY || day == DayOfWeek.SATURDAY) {
            throw new IllegalArgumentException("أيام الدوام المدعومة من الأحد إلى الخميس فقط.");
        }
        return day == DayOfWeek.SUNDAY ? 0 : day.getValue();
    }

    private static int slotIndex(String time, String label) {
        String value = requireText(time, label);
        String[] parts = value.split(":", -1);
        if (parts.length != 2) {
            throw new IllegalArgumentException(label + " غير صالح: " + value);
        }

        final int hour;
        final int minute;
        try {
            hour = Integer.parseInt(parts[0]);
            minute = Integer.parseInt(parts[1]);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(label + " غير صالح: " + value, exception);
        }

        if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
            throw new IllegalArgumentException(label + " غير صالح: " + value);
        }
        int offset = hour * 60 + minute - FIRST_SLOT_MINUTES;
        if (offset < 0 || offset > SLOTS_PER_DAY * 60 || offset % 60 != 0) {
            throw new IllegalArgumentException(
                    label + " يجب أن يطابق فترات الساعة ابتداءً من 08:30: " + value);
        }
        return offset / 60;
    }

    private static void validateRange(int start, int end) {
        if (start >= SLOTS_PER_DAY || start >= end || end > SLOTS_PER_DAY) {
            throw new IllegalArgumentException("فترة الإتاحة يجب أن تكون صحيحة وضمن أوقات الدوام.");
        }
    }

    private static void checkEverySessionHasATeacher(List<Session> sessions, List<Teacher> teachers) {
        for (Session session : sessions) {
            boolean hasTeacher = teachers.stream().anyMatch(teacher -> teacher.canGiveThisSession(session));
            if (!hasTeacher) {
                throw new IllegalArgumentException("لا يوجد مدرس مؤهل للجلسة: "
                        + session.subject.name + " (" + session.sessionType + ").");
            }
        }
    }

    private static Subject findSubject(Map<String, Subject> subjectsByName, String subjectName) {
        String name = requireText(subjectName, "اسم المادة المرتبطة");
        Subject subject = subjectsByName.get(name);
        if (subject == null) {
            throw new IllegalArgumentException("المادة المرتبطة غير موجودة: " + name);
        }
        return subject;
    }

    private static String requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " مطلوب.");
        }
        return value.trim();
    }

    private static <T> List<T> requireList(List<T> values, String label) {
        if (values == null) {
            throw new IllegalArgumentException("قائمة " + label + " غير موجودة.");
        }
        return values;
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> enumType, String value, String label) {
        String name = requireText(value, label).toUpperCase(Locale.ROOT);
        try {
            return Enum.valueOf(enumType, name);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(label + " غير معروف: " + value, exception);
        }
    }
}
