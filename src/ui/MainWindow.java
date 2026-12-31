package ui;

import data.DataLoader;
import data.InputData;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public final class MainWindow extends JFrame {
    private final InputData data = new InputData();
    private final SubjectPanel subjectPanel = new SubjectPanel(data, this::refreshSubjectChoices);
    private final CohortPanel cohortPanel = new CohortPanel(data);
    private final TeacherPanel teacherPanel = new TeacherPanel(data);
    private final RoomPanel roomPanel = new RoomPanel(data);
    private final JLabel status = new JLabel("يمكنك حفظ المدخلات كملف؛ الحفظ لا ينشئ جدولاً تلقائياً.");

    public MainWindow() {
        super("منظّم الدوام الجامعي | إدخال البيانات");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setMinimumSize(new java.awt.Dimension(820, 580));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UiStyle.PALE_BLUE);

        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBackground(UiStyle.PALE_BLUE);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));
        root.add(createHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(UiStyle.BOLD);
        tabs.setBackground(UiStyle.WHITE);
        tabs.addTab("المواد", subjectPanel);
        tabs.addTab("الدفعات", cohortPanel);
        tabs.addTab("المدرسون", teacherPanel);
        tabs.addTab("القاعات والمختبرات", roomPanel);
        root.add(tabs, BorderLayout.CENTER);
        root.add(createFooter(), BorderLayout.SOUTH);
        setContentPane(root);
        applyComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiStyle.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(17, 20, 17, 20));

        JPanel texts = new JPanel(new BorderLayout(0, 5));
        texts.setOpaque(false);
        JLabel title = new JLabel("إعداد بيانات الدوام");
        title.setForeground(UiStyle.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 23));
        JLabel subtitle = new JLabel("أدخلي المواد والدفعات والمدرسين والقاعات، ثم احفظي ملف البيانات");
        subtitle.setForeground(new java.awt.Color(211, 224, 240));
        subtitle.setFont(UiStyle.BODY);
        texts.add(title, BorderLayout.NORTH);
        texts.add(subtitle, BorderLayout.CENTER);
        header.add(texts, BorderLayout.CENTER);
        return header;
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout(12, 8));
        footer.setBackground(UiStyle.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiStyle.BORDER),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        JButton save = new JButton("حفظ ملف البيانات...");
        UiStyle.primary(save);
        save.addActionListener(event -> saveJson());
        footer.add(save, BorderLayout.LINE_START);
        status.setFont(UiStyle.BODY.deriveFont(12f));
        status.setForeground(UiStyle.MUTED);
        footer.add(status, BorderLayout.CENTER);
        return footer;
    }

    private void refreshSubjectChoices() {
        cohortPanel.refreshSubjects();
        teacherPanel.refreshSubjects();
    }

    private void saveJson() {
        if (data.subjects.isEmpty() && data.cohorts.isEmpty()
                && data.teachers.isEmpty() && data.rooms.isEmpty()) {
            status.setText("أضيفي بيانات قبل الحفظ.");
            JOptionPane.showMessageDialog(this,
                    "أضيفي مادة أو دفعة أو مدرساً أو قاعة واحدة على الأقل قبل الحفظ.",
                    "لا توجد بيانات", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("اختاري مكان حفظ ملف البيانات");
        chooser.setFileFilter(new FileNameExtensionFilter("ملفات JSON (*.json)", "json"));
        chooser.setSelectedFile(new File("university-timetable.json"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File selectedFile = chooser.getSelectedFile();
        if (!selectedFile.getName().toLowerCase(Locale.ROOT).endsWith(".json")) {
            selectedFile = new File(selectedFile.getPath() + ".json");
        }
        Path selected = selectedFile.toPath();
        if (Files.isDirectory(selected)) {
            JOptionPane.showMessageDialog(this,
                    "اختاري اسم ملف، وليس مجلداً.", "مسار غير صالح", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (Files.exists(selected)) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "الملف موجود. هل تريدين استبداله؟", "تأكيد الاستبدال",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) return;
        }
        try {
            DataLoader.save(data, selected);
            String savedPath = selected.toAbsolutePath().normalize().toString();
            status.setText("تم الحفظ: " + savedPath);
            JOptionPane.showMessageDialog(this,
                    "تم حفظ ملف المدخلات بنجاح:\n" + savedPath
                            + "\n\nهذا الملف يحفظ المدخلات فقط؛ لا يتم إنشاء جدول تلقائياً.",
                    "تم الحفظ", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException exception) {
            status.setText("تعذر حفظ الملف.");
            JOptionPane.showMessageDialog(this,
                    "تعذر حفظ الملف: " + exception.getMessage(), "خطأ بالحفظ", JOptionPane.ERROR_MESSAGE);
        }
    }
}
