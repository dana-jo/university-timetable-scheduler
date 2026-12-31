package ui;

import data.InputData;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/** Five days by nine one-hour slots, converted to JSON time ranges. */
final class AvailabilityGrid extends JPanel {
    private static final String[] DAYS = {"الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس"};
    private static final String[] JSON_DAYS = {"SUNDAY", "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY"};
    private final JCheckBox[][] cells = new JCheckBox[5][9];

    AvailabilityGrid() {
        setLayout(new BorderLayout(0, 7));
        setOpaque(false);
        JLabel title = UiStyle.label("أوقات التفرغ — اختاري الساعات المتاحة");
        title.setFont(UiStyle.BOLD);
        add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(6, 10, 4, 4));
        grid.setBackground(UiStyle.WHITE);
        grid.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        grid.add(new JLabel(""));
        for (int slot = 0; slot < 9; slot++) {
            JLabel time = new JLabel(timeAt(slot), JLabel.CENTER);
            time.setFont(UiStyle.BODY.deriveFont(11f));
            time.setForeground(UiStyle.MUTED);
            grid.add(time);
        }

        for (int day = 0; day < 5; day++) {
            JLabel dayLabel = new JLabel(DAYS[day]);
            dayLabel.setFont(UiStyle.BODY.deriveFont(12f));
            grid.add(dayLabel);
            for (int slot = 0; slot < 9; slot++) {
                JCheckBox cell = new JCheckBox();
                cell.setHorizontalAlignment(JCheckBox.CENTER);
                cell.setBackground(UiStyle.WHITE);
                cells[day][slot] = cell;
                grid.add(cell);
            }
        }
        add(grid, BorderLayout.CENTER);
    }

    List<InputData.AvailabilityData> getRanges() {
        List<InputData.AvailabilityData> ranges = new ArrayList<>();
        for (int day = 0; day < 5; day++) {
            int slot = 0;
            while (slot < 9) {
                if (!cells[day][slot].isSelected()) {
                    slot++;
                    continue;
                }
                int start = slot;
                while (slot < 9 && cells[day][slot].isSelected()) {
                    slot++;
                }
                ranges.add(new InputData.AvailabilityData(
                        JSON_DAYS[day], timeAt(start), timeAt(slot)));
            }
        }
        return ranges;
    }

    void clearSelection() {
        for (JCheckBox[] day : cells) {
            for (JCheckBox cell : day) {
                cell.setSelected(false);
            }
        }
    }

    private static String timeAt(int slot) {
        int minutes = 8 * 60 + 30 + slot * 60;
        return String.format("%d:%02d", minutes / 60, minutes % 60);
    }
}
