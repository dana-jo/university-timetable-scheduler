package ui;

import data.InputData;
import model.Specialization;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

final class CohortPanel extends JPanel {
    private final InputData data;
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> cohortList = new JList<>(listModel);
    private final JComboBox<Specialization> specialization = new JComboBox<>(Specialization.values());
    private final JComboBox<Integer> year = new JComboBox<>(new Integer[]{4, 5});
    private final JSpinner groups = new JSpinner(new SpinnerNumberModel(1, 1, Integer.MAX_VALUE, 1));
    private final JPanel subjectChoices = new JPanel(new GridLayout(0, 2, 4, 4));
    private final List<JCheckBox> subjectChecks = new ArrayList<>();

    CohortPanel(InputData data) {
        this.data = data;
        setLayout(new BorderLayout(14, 14));
        setBackground(UiStyle.PALE_BLUE);

        JPanel form = new JPanel(new BorderLayout(10, 12));
        UiStyle.card(form);
        JPanel fields = new JPanel(new GridLayout(2, 3, 10, 8));
        fields.setOpaque(false);
        fields.add(UiStyle.label("التخصص"));
        fields.add(UiStyle.label("السنة"));
        fields.add(UiStyle.label("عدد المجموعات"));
        fields.add(specialization);
        fields.add(year);
        fields.add(groups);
        form.add(fields, BorderLayout.NORTH);

        JPanel subjectCard = new JPanel(new BorderLayout(0, 8));
        subjectCard.setOpaque(false);
        subjectCard.add(UiStyle.label("المواد — اختاري من المواد المضافة"), BorderLayout.NORTH);
        subjectChoices.setOpaque(false);
        JScrollPane subjectScroll = new JScrollPane(subjectChoices);
        subjectScroll.setBorder(null);
        subjectScroll.setPreferredSize(new java.awt.Dimension(0, 100));
        subjectCard.add(subjectScroll, BorderLayout.CENTER);
        form.add(subjectCard, BorderLayout.CENTER);

        JButton add = new JButton("إضافة الدفعة");
        UiStyle.primary(add);
        JPanel action = new JPanel(new BorderLayout());
        action.setOpaque(false);
        action.add(add, BorderLayout.LINE_END);
        form.add(action, BorderLayout.SOUTH);
        add.addActionListener(event -> addCohort());

        JPanel listCard = new JPanel(new BorderLayout(8, 8));
        UiStyle.card(listCard);
        listCard.add(UiStyle.label("الدفعات المضافة"), BorderLayout.NORTH);
        cohortList.setFont(UiStyle.BODY);
        listCard.add(new JScrollPane(cohortList), BorderLayout.CENTER);
        JButton remove = new JButton("حذف المحدد");
        UiStyle.secondary(remove);
        remove.addActionListener(event -> removeCohort());
        listCard.add(remove, BorderLayout.SOUTH);

        add(form, BorderLayout.NORTH);
        add(listCard, BorderLayout.CENTER);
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
        for (InputData.CohortData cohort : data.cohorts) {
            listModel.addElement("سنة " + cohort.year + "  |  " + cohort.specialization
                    + "  |  " + cohort.groups + " مجموعات  |  " + String.join("، ", cohort.subjects));
        }
    }

    private void addCohort() {
        Specialization selectedSpecialization = (Specialization) specialization.getSelectedItem();
        int selectedYear = (Integer) year.getSelectedItem();
        List<String> selectedSubjects = new ArrayList<>();
        for (JCheckBox check : subjectChecks) {
            if (check.isSelected()) selectedSubjects.add(check.getText());
        }
        if (selectedSubjects.isEmpty()) {
            showError("اختاري مادة واحدة على الأقل للدفعة.");
            return;
        }
        boolean duplicate = data.cohorts.stream().anyMatch(c -> c.year == selectedYear
                && c.specialization.equals(selectedSpecialization.name()));
        if (duplicate) {
            showError("هذه الدفعة موجودة مسبقًا.");
            return;
        }
        for (InputData.CohortData other : data.cohorts) {
            if (other.year != selectedYear && other.subjects.stream().anyMatch(selectedSubjects::contains)) {
                showError("المادة المشتركة يجب أن تكون ضمن دفعات من السنة نفسها.");
                return;
            }
        }
        InputData.CohortData cohort = new InputData.CohortData();
        cohort.specialization = selectedSpecialization.name();
        cohort.year = selectedYear;
        cohort.groups = (Integer) groups.getValue();
        cohort.subjects = selectedSubjects;
        data.cohorts.add(cohort);
        subjectChecks.forEach(check -> check.setSelected(false));
        refresh();
    }

    private void removeCohort() {
        int index = cohortList.getSelectedIndex();
        if (index >= 0) {
            data.cohorts.remove(index);
            refresh();
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "تنبيه", JOptionPane.WARNING_MESSAGE);
    }
}
