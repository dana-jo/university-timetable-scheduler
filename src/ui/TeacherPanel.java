package ui;

import data.InputData;
import model.SessionType;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

final class TeacherPanel extends JPanel {
    private final InputData data;
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> teacherList = new JList<>(listModel);
    private final JTextField name = new JTextField();
    private final JComboBox<SessionType> type = new JComboBox<>(SessionType.values());
    private final JPanel subjectChoices = new JPanel(new GridLayout(0, 3, 5, 4));
    private final List<JCheckBox> subjectChecks = new ArrayList<>();
    private final AvailabilityGrid availability = new AvailabilityGrid();

    TeacherPanel(InputData data) {
        this.data = data;
        setLayout(new BorderLayout(14, 14));
        setBackground(UiStyle.PALE_BLUE);

        JPanel form = new JPanel(new BorderLayout(10, 12));
        UiStyle.card(form);
        JPanel fields = new JPanel(new GridLayout(2, 2, 10, 8));
        fields.setOpaque(false);
        UiStyle.field(name);
        fields.add(UiStyle.label("اسم المدرّس"));
        fields.add(UiStyle.label("نوع الجلسات"));
        fields.add(name);
        fields.add(type);
        form.add(fields, BorderLayout.NORTH);

        JPanel middle = new JPanel(new BorderLayout(8, 8));
        middle.setOpaque(false);
        middle.add(UiStyle.label("المواد التي يدرّسها"), BorderLayout.NORTH);
        subjectChoices.setOpaque(false);
        JScrollPane subjectScroll = new JScrollPane(subjectChoices);
        subjectScroll.setBorder(null);
        subjectScroll.setPreferredSize(new java.awt.Dimension(0, 90));
        middle.add(subjectScroll, BorderLayout.CENTER);
        form.add(middle, BorderLayout.CENTER);
        form.add(availability, BorderLayout.SOUTH);

        JButton add = new JButton("إضافة المدرّس");
        UiStyle.primary(add);
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.add(add, BorderLayout.LINE_END);
        JPanel outer = new JPanel(new BorderLayout(0, 10));
        outer.setOpaque(false);
        outer.add(form, BorderLayout.CENTER);
        outer.add(actions, BorderLayout.SOUTH);

        JPanel listCard = new JPanel(new BorderLayout(8, 8));
        UiStyle.card(listCard);
        listCard.add(UiStyle.label("المدرسون المضافون"), BorderLayout.NORTH);
        teacherList.setFont(UiStyle.BODY);
        listCard.add(new JScrollPane(teacherList), BorderLayout.CENTER);
        JButton remove = new JButton("حذف المحدد");
        UiStyle.secondary(remove);
        remove.addActionListener(event -> removeTeacher());
        listCard.add(remove, BorderLayout.SOUTH);

        add(outer, BorderLayout.NORTH);
        add(listCard, BorderLayout.CENTER);
        add.addActionListener(event -> addTeacher());
        refreshSubjects();
        refresh();
    }

    void refreshSubjects() {
        subjectChoices.removeAll();
        subjectChecks.clear();
        for (InputData.SubjectData subject : data.subjects) {
            JCheckBox check = new JCheckBox(subject.name);
            check.setBackground(UiStyle.WHITE);
            subjectChecks.add(check);
            subjectChoices.add(check);
        }
        subjectChoices.revalidate();
        subjectChoices.repaint();
    }

    private void refresh() {
        listModel.clear();
        for (InputData.TeacherData teacher : data.teachers) {
            listModel.addElement(teacher.name + "  |  " + teacher.type + "  |  "
                    + teacher.subjects.size() + " مواد  |  " + teacher.available.size() + " فترات تفرغ");
        }
    }

    private void addTeacher() {
        String teacherName = name.getText().trim();
        if (teacherName.isEmpty()) {
            showError("اكتبي اسم المدرّس أولًا.");
            return;
        }
        if (data.teachers.stream().anyMatch(t -> t.name.equalsIgnoreCase(teacherName))) {
            showError("اسم المدرّس موجود مسبقًا.");
            return;
        }
        List<String> selectedSubjects = new ArrayList<>();
        for (JCheckBox check : subjectChecks) {
            if (check.isSelected()) selectedSubjects.add(check.getText());
        }
        if (selectedSubjects.isEmpty()) {
            showError("اختاري مادة واحدة على الأقل.");
            return;
        }

        InputData.TeacherData teacher = new InputData.TeacherData();
        teacher.name = teacherName;
        teacher.type = ((SessionType) type.getSelectedItem()).name();
        teacher.subjects = selectedSubjects;
        teacher.available = availability.getRanges();
        data.teachers.add(teacher);
        name.setText("");
        subjectChecks.forEach(check -> check.setSelected(false));
        availability.clearSelection();
        refresh();
    }

    private void removeTeacher() {
        int index = teacherList.getSelectedIndex();
        if (index >= 0) {
            data.teachers.remove(index);
            refresh();
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "تنبيه", JOptionPane.WARNING_MESSAGE);
    }
}
