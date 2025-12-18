package com.tutorapp.ui.student;

import com.tutorapp.model.Booking;
import com.tutorapp.model.Student;
import com.tutorapp.model.Tutor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.List;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class BookLessonDialog extends JDialog {
    private Student currentStudent;

    private JTextField subjectField;
    private JTable tutorsTable;
    private DefaultTableModel tableModel;
    private JLabel selectedTutorLabel;
    private JSpinner dateSpinner;
    private JSpinner timeSpinner;
    private JComboBox<String> durationCombo;
    private JTextArea notesArea;
    private JLabel priceLabel;

    private Long selectedTutorId = null;
    private String selectedTutorName = null;
    private Double selectedTutorRate = null;

    private final HttpClient http = HttpClient.newHttpClient();

    private final String BASE_URL = "http://26.12.169.215:8080/server";

    public BookLessonDialog(JFrame parent, Student student) {
        super(parent, "Запись на занятие", true);
        this.currentStudent = student;

        initUI();
        setSize(700, 600);
        setLocationRelativeTo(parent);
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel subjectPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        subjectPanel.setBorder(BorderFactory.createTitledBorder("1. Введите предмет"));

        subjectPanel.add(new JLabel("Предмет занятия:"));
        subjectField = new JTextField(20);
        subjectPanel.add(subjectField);

        JButton searchButton = new JButton("Найти репетиторов");
        searchButton.addActionListener(e -> searchTutors());
        subjectPanel.add(searchButton);

        JPanel tutorPanel = new JPanel(new BorderLayout());
        tutorPanel.setBorder(BorderFactory.createTitledBorder("2. Выберите репетитора (поставьте галочку ✓)"));

        String[] columns = {"✓", "ID", "Имя", "Фамилия", "Предмет", "Ставка/час", "Опыт"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Boolean.class;
                if (columnIndex == 1) return Long.class;
                if (columnIndex == 5) return Double.class;
                if (columnIndex == 6) return Integer.class;
                return String.class;
            }
        };

        tutorsTable = new JTable(tableModel);
        tutorsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tutorsTable.getColumnModel().getColumn(0).setPreferredWidth(30);
        tutorsTable.getColumnModel().getColumn(1).setPreferredWidth(40);
        tutorsTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        tutorsTable.getColumnModel().getColumn(6).setPreferredWidth(50);

        tutorsTable.getModel().addTableModelListener(e -> {
            if (e.getColumn() == 0) {
                int row = e.getFirstRow();
                boolean selected = (Boolean) tableModel.getValueAt(row, 0);

                if (selected) {
                    for (int i = 0; i < tableModel.getRowCount(); i++) {
                        if (i != row) {
                            tableModel.setValueAt(false, i, 0);
                        }
                    }
                    Object idValue = tableModel.getValueAt(row, 1);
                    if (idValue instanceof Integer) {
                        selectedTutorId = ((Integer) idValue).longValue();
                    } else {
                        selectedTutorId = (Long) idValue;
                    }

                    selectedTutorName = tableModel.getValueAt(row, 2) + " " + tableModel.getValueAt(row, 3);
                    selectedTutorRate = (Double) tableModel.getValueAt(row, 5);

                    selectedTutorLabel.setText("Выбран: " + selectedTutorName);
                    selectedTutorLabel.setForeground(Color.BLUE);

                    calculatePrice();

                } else {
                    selectedTutorId = null;
                    selectedTutorName = null;
                    selectedTutorRate = null;
                    selectedTutorLabel.setText("Не выбран");
                    selectedTutorLabel.setForeground(Color.RED);
                    priceLabel.setText("0.00 руб.");
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tutorsTable);
        tutorPanel.add(scrollPane, BorderLayout.CENTER);

        selectedTutorLabel = new JLabel("Не выбран");
        selectedTutorLabel.setForeground(Color.RED);
        JPanel labelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        labelPanel.add(selectedTutorLabel);
        tutorPanel.add(labelPanel, BorderLayout.SOUTH);

        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setBorder(BorderFactory.createTitledBorder("3. Укажите детали занятия"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row;
        detailsPanel.add(new JLabel("Дата занятия:"), gbc);

        gbc.gridx = 1; gbc.gridy = row;
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        dateSpinner = new JSpinner(new SpinnerDateModel(calendar.getTime(), null, null, Calendar.DAY_OF_MONTH));
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "dd.MM.yyyy"));
        detailsPanel.add(dateSpinner, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        detailsPanel.add(new JLabel("Время:"), gbc);

        gbc.gridx = 1; gbc.gridy = row;
        timeSpinner = new JSpinner(new SpinnerDateModel());
        timeSpinner.setEditor(new JSpinner.DateEditor(timeSpinner, "HH:mm"));
        detailsPanel.add(timeSpinner, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        detailsPanel.add(new JLabel("Длительность:"), gbc);

        gbc.gridx = 1; gbc.gridy = row;
        durationCombo = new JComboBox<>(new String[]{"1 час", "1.5 часа", "2 часа"});
        durationCombo.addActionListener(e -> calculatePrice());
        detailsPanel.add(durationCombo, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        detailsPanel.add(new JLabel("Примерная стоимость:"), gbc);

        gbc.gridx = 1; gbc.gridy = row;
        priceLabel = new JLabel("0.00 руб.");
        priceLabel.setFont(priceLabel.getFont().deriveFont(Font.BOLD));
        detailsPanel.add(priceLabel, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        detailsPanel.add(new JLabel("Примечания для репетитора:"), gbc);

        gbc.gridx = 1; gbc.gridy = row;
        notesArea = new JTextArea(4, 20);
        notesArea.setLineWrap(true);
        JScrollPane notesScroll = new JScrollPane(notesArea);
        detailsPanel.add(notesScroll, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton sendButton = new JButton("Отправить заявку");
        sendButton.setFont(sendButton.getFont().deriveFont(Font.BOLD));
        sendButton.addActionListener(e -> sendBooking());
        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(sendButton);
        buttonPanel.add(cancelButton);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.add(subjectPanel, BorderLayout.NORTH);
        mainPanel.add(tutorPanel, BorderLayout.CENTER);
        mainPanel.add(detailsPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void searchTutors() {
        String subject = subjectField.getText().trim();

        if (subject.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Введите предмет для поиска репетиторов!",
                    "Внимание", JOptionPane.WARNING_MESSAGE);
            subjectField.requestFocus();
            return;
        }

        try {
            String url = BASE_URL + "/api/tutors?subject=" + URLEncoder.encode(subject, StandardCharsets.UTF_8);
            HttpRequest req = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
            String json = http.send(req, HttpResponse.BodyHandlers.ofString()).body();

            List<Tutor> tutors = parseTutorsJson(json);

            if (tutors.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        String.format("Репетиторы по предмету '%s' не найдены.\nПопробуйте другой предмет.", subject),
                        "Результаты поиска", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            updateTutorsTable(tutors);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка поиска репетиторов: " + e.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void updateTutorsTable(List<Tutor> tutors) {
        tableModel.setRowCount(0);

        for (Tutor tutor : tutors) {
            tableModel.addRow(new Object[]{
                    false,
                    Long.valueOf(tutor.getId()),
                    tutor.getFirst_name(),
                    tutor.getLast_name(),
                    tutor.getSpecialization(),
                    tutor.getHourly_rate(),
                    tutor.getExperience_years()
            });
        }

        selectedTutorId = null;
        selectedTutorName = null;
        selectedTutorRate = null;
        selectedTutorLabel.setText("Не выбран");
        selectedTutorLabel.setForeground(Color.RED);
        priceLabel.setText("0.00 руб.");

        if (tutors.isEmpty()) {
            selectedTutorLabel.setText("Репетиторы не найдены");
        } else {
            selectedTutorLabel.setText("Найдено " + tutors.size() + " репетиторов. Выберите одного.");
        }
    }

    private void calculatePrice() {
        if (selectedTutorRate == null) {
            priceLabel.setText("0.00 руб.");
            return;
        }

        String durationStr = (String) durationCombo.getSelectedItem();
        double hours = parseDuration(durationStr);
        double price = selectedTutorRate * hours;

        priceLabel.setText(String.format("%.2f руб.", price));
    }

    private double parseDuration(String durationStr) {
        if (durationStr.contains("1.5")) return 1.5;
        return Double.parseDouble(durationStr.replaceAll("[^0-9.]", ""));
    }

    private void sendBooking() {
        String subject = subjectField.getText().trim();
        if (subject.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Введите предмет занятия!",
                    "Внимание", JOptionPane.WARNING_MESSAGE);
            subjectField.requestFocus();
            return;
        }
        if (selectedTutorId == null) {
            JOptionPane.showMessageDialog(this,
                    "Выберите репетитора (поставьте галочку ✓)!",
                    "Внимание", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            java.util.Date date = (java.util.Date) dateSpinner.getValue();
            java.util.Date time = (java.util.Date) timeSpinner.getValue(); // <-- исправлено (убран /)

            LocalDateTime dateTime = date.toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate()
                    .atTime(
                            time.toInstant()
                                    .atZone(java.time.ZoneId.systemDefault())
                                    .toLocalTime()
                    );

            if (dateTime.isBefore(LocalDateTime.now())) {
                JOptionPane.showMessageDialog(this,
                        "Нельзя выбрать прошедшую дату и время!",
                        "Внимание", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String durationStr = (String) durationCombo.getSelectedItem();
            LocalTime duration = parseDurationToLocalTime(durationStr);

            double hours = parseDuration(durationStr);
            double price = selectedTutorRate * hours;

            String bookingDateStr = dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")); // "2025-12-17T18:30:00"
            String durationTimeStr = String.format("%02d:%02d", duration.getHour(), duration.getMinute()); // "01:30"

            String body =
                    "studentId=" + currentStudent.getId() +
                            "&tutorId=" + selectedTutorId +
                            "&bookingDate=" + URLEncoder.encode(bookingDateStr, StandardCharsets.UTF_8) +
                            "&duration=" + URLEncoder.encode(durationTimeStr, StandardCharsets.UTF_8) +
                            "&subject=" + URLEncoder.encode(subject, StandardCharsets.UTF_8) +
                            "&status=PENDING" +
                            "&notes=" + URLEncoder.encode(notesArea.getText(), StandardCharsets.UTF_8) +
                            "&price=" + price;

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/booking-create"))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            String respJson = http.send(req, HttpResponse.BodyHandlers.ofString()).body();

            Long bookingId = extractId(respJson);

            if (bookingId != null && bookingId > 0) {
                showSuccessMessage(bookingId, dateTime, durationStr, price, subject);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Сервер не вернул id. Ответ: " + respJson,
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка отправки заявки: " + e.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private LocalTime parseDurationToLocalTime(String durationStr) {
        if (durationStr.contains("1.5")) {
            return LocalTime.of(1, 30);
        } else {
            int hours = Integer.parseInt(durationStr.replaceAll("[^0-9]", ""));
            return LocalTime.of(hours, 0);
        }
    }
    private void showSuccessMessage(Long bookingId, LocalDateTime dateTime,
                                    String duration, double price, String subject) {
        String message = String.format(
                "<html><body style='width: 350px;'>" +
                        "<h3>✅ Заявка отправлена!</h3>" +
                        "<b>Номер заявки:</b> #%d<br>" +
                        "<b>Репетитор:</b> %s<br>" +
                        "<b>Предмет:</b> %s<br>" +
                        "<b>Дата и время:</b> %s<br>" +
                        "<b>Длительность:</b> %s<br>" +
                        "<b>Стоимость:</b> %.2f руб.<br><br>" +
                        "<i>Репетитор получит вашу заявку и свяжется с вами.</i>" +
                        "</body></html>",
                bookingId,
                selectedTutorName,
                subject,
                dateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")),
                duration,
                price
        );

        JOptionPane.showMessageDialog(this, message,
                "Заявка отправлена", JOptionPane.INFORMATION_MESSAGE);
    }

    private Long extractId(String json) {
        if (json == null) return null;
        int i = json.indexOf("\"id\"");
        if (i < 0) return null;
        int colon = json.indexOf(":", i);
        if (colon < 0) return null;
        String num = json.substring(colon + 1).replaceAll("[^0-9]", "");
        if (num.isEmpty()) return null;
        return Long.parseLong(num);
    }

    private List<Tutor> parseTutorsJson(String json) throws SQLException {
        List<Tutor> result = new ArrayList<>();
        if (json == null) return result;

        String s = json.trim();
        if (!s.startsWith("[") || !s.endsWith("]")) return result;
        s = s.substring(1, s.length() - 1).trim();
        if (s.isEmpty()) return result;

        List<String> objects = splitJsonObjects(s);
        for (String obj : objects) {
            Tutor t = new Tutor();
            t.setId((int) getLongField(obj, "id", 0));
            t.setFirst_name(getStringField(obj, "first_name", ""));
            t.setLast_name(getStringField(obj, "last_name", ""));
            t.setSpecialization(getStringField(obj, "specialization", ""));
            t.setHourly_rate(getDoubleField(obj, "hourly_rate", 0.0));
            t.setExperience_years((int) getLongField(obj, "experience_years", 0));
            result.add(t);
        }
        return result;
    }

    private List<String> splitJsonObjects(String s) {
        List<String> out = new ArrayList<>();
        int depth = 0;
        int start = -1;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '{') {
                if (depth == 0) start = i;
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && start >= 0) {
                    out.add(s.substring(start, i + 1));
                    start = -1;
                }
            }
        }
        return out;
    }

    private String getStringField(String obj, String key, String def) {
        String needle = "\"" + key + "\":";
        int i = obj.indexOf(needle);
        if (i < 0) return def;
        int p = i + needle.length();
        while (p < obj.length() && Character.isWhitespace(obj.charAt(p))) p++;
        if (p >= obj.length() || obj.charAt(p) != '\"') return def;
        p++;
        StringBuilder sb = new StringBuilder();
        while (p < obj.length()) {
            char c = obj.charAt(p);
            if (c == '\\') {
                if (p + 1 < obj.length()) {
                    sb.append(obj.charAt(p + 1));
                    p += 2;
                    continue;
                }
            }
            if (c == '\"') break;
            sb.append(c);
            p++;
        }
        return sb.toString();
    }

    private long getLongField(String obj, String key, long def) {
        String needle = "\"" + key + "\":";
        int i = obj.indexOf(needle);
        if (i < 0) return def;
        int p = i + needle.length();
        String num = obj.substring(p).replaceAll("^[^0-9-]*", "").replaceAll("[^0-9-].*$", "");
        if (num.isEmpty()) return def;
        return Long.parseLong(num);
    }

    private double getDoubleField(String obj, String key, double def) {
        String needle = "\"" + key + "\":";
        int i = obj.indexOf(needle);
        if (i < 0) return def;
        int p = i + needle.length();
        String num = obj.substring(p).replaceAll("^[^0-9\\.-]*", "").replaceAll("[^0-9\\.-].*$", "");
        if (num.isEmpty()) return def;
        return Double.parseDouble(num);
    }
}