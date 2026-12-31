package ui;

import data.InputData;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Locale;

final class SubjectPanel extends JPanel {
    private final InputData data;
    private final Runnable onChange;
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> subjectList = new JList<>(listModel);
    private final JTextField nameField = new JTextField();
    private final JComboBox<Integer> theoryHours = new JComboBox<>(new Integer[]{2, 3});
    private final JComboBox<Integer> practicalHours = new JComboBox<>(new Integer[]{2, 3});

    SubjectPanel(InputData data, Runnable onChange) {
        this.data = data;
        this.onChange = onChange;
        setLayout(new BorderLayout(14, 14));
        setBackground(UiStyle.PALE_BLUE);

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        UiStyle.card(form);
        UiStyle.field(nameField);
        form.add(UiStyle.label("اسم المادة"));
        form.add(nameField);
        form.add(UiStyle.label("ساعات النظري"));
        form.add(theoryHours);
        form.add(UiStyle.label("ساعات العملي"));
        form.add(practicalHours);

        JButton add = new JButton("إضافة المادة");
        UiStyle.primary(add);
        form.add(new JPanel());
        form.add(add);
        add.addActionListener(event -> addSubject());

        JPanel listCard = new JPanel(new BorderLayout(8, 8));
        UiStyle.card(listCard);
        listCard.add(UiStyle.label("المواد المضافة"), BorderLayout.NORTH);
        subjectList.setFont(UiStyle.BODY);
        subjectList.setBackground(UiStyle.WHITE);
        listCard.add(new JScrollPane(subjectList), BorderLayout.CENTER);
        JButton remove = new JButton("حذف المحدد");
        UiStyle.secondary(remove);
        remove.addActionListener(event -> removeSubject());
        listCard.add(remove, BorderLayout.SOUTH);

        add(form, BorderLayout.NORTH);
        add(listCard, BorderLayout.CENTER);
        refresh();
    }

    void refresh() {
        listModel.clear();
        for (InputData.SubjectData subject : data.subjects) {
            listModel.addElement(subject.name + "  |  نظري " + subject.theoryHours
                    + "  |  عملي " + subject.practicalHours);
        }
    }

    private void addSubject() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showError("اكتبي اسم المادة أولًا.");
            return;
        }
        if (data.subjects.stream().anyMatch(s -> s.name.equalsIgnoreCase(name))) {
            showError("اسم المادة موجود مسبقًا.");
            return;
        }
        InputData.SubjectData subject = new InputData.SubjectData();
        subject.name = name;
        subject.theoryHours = (Integer) theoryHours.getSelectedItem();
        subject.practicalHours = (Integer) practicalHours.getSelectedItem();
        data.subjects.add(subject);
        nameField.setText("");
        refresh();
        onChange.run();
    }

    private void removeSubject() {
        int index = subjectList.getSelectedIndex();
        if (index < 0) return;
        String name = data.subjects.get(index).name;
        boolean used = data.cohorts.stream().anyMatch(c -> c.subjects.contains(name))
                || data.teachers.stream().anyMatch(t -> t.subjects.contains(name));
        if (used) {
            showError("المادة مرتبطة بدفعة أو مدرس. احذفي الارتباط أولًا.");
            return;
        }
        data.subjects.remove(index);
        refresh();
        onChange.run();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "تنبيه", JOptionPane.WARNING_MESSAGE);
    }
}
