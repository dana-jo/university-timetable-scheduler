package ui;

import data.InputData;
import model.RoomType;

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

final class RoomPanel extends JPanel {
    private final InputData data;
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> roomList = new JList<>(listModel);
    private final JTextField name = new JTextField();
    private final JComboBox<RoomType> type = new JComboBox<>(RoomType.values());
    private final AvailabilityGrid availability = new AvailabilityGrid();

    RoomPanel(InputData data) {
        this.data = data;
        setLayout(new BorderLayout(14, 14));
        setBackground(UiStyle.PALE_BLUE);

        JPanel form = new JPanel(new BorderLayout(10, 14));
        UiStyle.card(form);
        JPanel fields = new JPanel(new GridLayout(2, 2, 10, 8));
        fields.setOpaque(false);
        UiStyle.field(name);
        fields.add(UiStyle.label("اسم القاعة أو المختبر"));
        fields.add(UiStyle.label("النوع"));
        fields.add(name);
        fields.add(type);
        form.add(fields, BorderLayout.NORTH);
        form.add(availability, BorderLayout.CENTER);
        JButton add = new JButton("إضافة القاعة");
        UiStyle.primary(add);
        JPanel action = new JPanel(new BorderLayout());
        action.setOpaque(false);
        action.add(add, BorderLayout.LINE_END);
        form.add(action, BorderLayout.SOUTH);
        add.addActionListener(event -> addRoom());

        JPanel listCard = new JPanel(new BorderLayout(8, 8));
        UiStyle.card(listCard);
        listCard.add(UiStyle.label("القاعات والمختبرات المضافة"), BorderLayout.NORTH);
        roomList.setFont(UiStyle.BODY);
        listCard.add(new JScrollPane(roomList), BorderLayout.CENTER);
        JButton remove = new JButton("حذف المحدد");
        UiStyle.secondary(remove);
        remove.addActionListener(event -> removeRoom());
        listCard.add(remove, BorderLayout.SOUTH);

        add(form, BorderLayout.NORTH);
        add(listCard, BorderLayout.CENTER);
        refresh();
    }

    private void refresh() {
        listModel.clear();
        for (InputData.RoomData room : data.rooms) {
            listModel.addElement(room.name + "  |  " + room.type + "  |  "
                    + room.available.size() + " فترات إتاحة");
        }
    }

    private void addRoom() {
        String roomName = name.getText().trim();
        if (roomName.isEmpty()) {
            showError("اكتبي اسم القاعة أولًا.");
            return;
        }
        if (data.rooms.stream().anyMatch(r -> r.name.equalsIgnoreCase(roomName))) {
            showError("اسم القاعة موجود مسبقًا.");
            return;
        }
        InputData.RoomData room = new InputData.RoomData();
        room.name = roomName;
        room.type = ((RoomType) type.getSelectedItem()).name();
        room.available = availability.getRanges();
        data.rooms.add(room);
        name.setText("");
        availability.clearSelection();
        refresh();
    }

    private void removeRoom() {
        int index = roomList.getSelectedIndex();
        if (index >= 0) {
            data.rooms.remove(index);
            refresh();
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "تنبيه", JOptionPane.WARNING_MESSAGE);
    }
}
