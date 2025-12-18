package com.tutorapp.ui.tutor;

import com.tutorapp.model.Booking;
import com.tutorapp.model.Student;
import com.tutorapp.model.Tutor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TutorRequestDialog extends JDialog {

    private static final String BASE_URL = "http://26.12.169.215:8080/server";
    private final HttpClient http = HttpClient.newHttpClient();

    private final Tutor currentTutor;

    private JTable requestsTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    private JButton acceptButton;
    private JButton rejectButton;
    private JButton refreshButton;
    private JLabel statsLabel;

    private final List<BookingRow> currentRows = new ArrayList<>();

    public TutorRequestDialog(JFrame parent, Tutor tutor) {
        super(parent, "Заявки на занятия", true);
        this.currentTutor = tutor;

        initUI();
        loadRequests();
        setSize(1000, 600);
        setLocationRelativeTo(parent);
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        topPanel.add(new JLabel("Фильтр:"));
        statusFilter = new JComboBox<>(new String[]{
                "Все заявки",
                "Ожидает",
                "Подтверждено",
                "Завершено",
                "Отменено"
        });
        statusFilter.addActionListener(e -> loadRequests());
        topPanel.add(statusFilter);

        refreshButton = new JButton("Обновить");
        refreshButton.addActionListener(e -> loadRequests());
        topPanel.add(refreshButton);

        statsLabel = new JLabel("Загрузка...");
        topPanel.add(statsLabel);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Ученик", "Email", "Предмет", "Дата", "Время", "Статус", "Цена"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        requestsTable = new JTable(tableModel);
        requestsTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(requestsTable);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        acceptButton = new JButton("Принять");
        acceptButton.addActionListener(e -> acceptRequest());
        bottomPanel.add(acceptButton);

        rejectButton = new JButton("Отклонить");
        rejectButton.addActionListener(e -> rejectRequest());
        bottomPanel.add(rejectButton);

        JButton viewButton = new JButton("Подробнее");
        viewButton.addActionListener(e -> viewDetails());
        bottomPanel.add(viewButton);

        JButton closeButton = new JButton("Закрыть");
        closeButton.addActionListener(e -> dispose());
        bottomPanel.add(closeButton);

        add(bottomPanel, BorderLayout.SOUTH);

        requestsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateButtons();
        });

        updateButtons();
    }

    private void loadRequests() {
        try {
            long tutorId = currentTutor.getId();
            String url = BASE_URL + "/api/bookings/tutor?tutorId=" + tutorId;
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

            if (resp.statusCode() != 200) {
                JOptionPane.showMessageDialog(this,
                        "Ошибка сервера: " + resp.statusCode() + "\n" + resp.body(),
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            List<Booking> all = parseBookingsJson(resp.body());
            String filter = (String) statusFilter.getSelectedItem();
            List<Booking> filtered = filterBookings(all, filter);

            updateTable(filtered);
            updateStats(all);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка загрузки: " + e.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private List<Booking> filterBookings(List<Booking> bookings, String filter) {
        if (filter == null || "Все заявки".equals(filter)) return bookings;
        return bookings.stream()
                .filter(b -> getStatusText(b.getStatus()).equals(filter))
                .toList();
    }

    private String getStatusText(Booking.BookingStatus status) {
        if (status == null) return "-";
        return switch (status) {
            case PENDING -> "Ожидает";
            case CONFIRMED -> "Подтверждено";
            case COMPLETED -> "Завершено";
            case CANCELLED -> "Отменено";
        };
    }

    private void updateTable(List<Booking> bookings) {
        tableModel.setRowCount(0);
        currentRows.clear();

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        for (Booking b : bookings) {
            Student s = fetchStudent(b.getStudentId()); // HTTP запрос на студента (можно оптимизировать пачкой, но так проще)
            String studentName = (s != null) ? (s.getFirst_name() + " " + s.getLast_name()) : "Неизвестно";
            String studentEmail = (s != null) ? s.getEmail() : "-";

            tableModel.addRow(new Object[]{
                    b.getId(),
                    studentName,
                    studentEmail,
                    b.getSubject(),
                    (b.getBookingDate() != null ? b.getBookingDate().format(dateFormatter) : "-"),
                    (b.getBookingDate() != null ? b.getBookingDate().format(timeFormatter) : "-"),
                    getStatusText(b.getStatus()),
                    b.getPrice() != null ? String.format("%.0f руб.", b.getPrice()) : "-"
            });

            currentRows.add(new BookingRow(b, s));
        }

        updateButtons();
    }

    private void updateStats(List<Booking> bookings) {
        long pending = bookings.stream().filter(b -> b.getStatus() == Booking.BookingStatus.PENDING).count();
        long confirmed = bookings.stream().filter(b -> b.getStatus() == Booking.BookingStatus.CONFIRMED).count();
        statsLabel.setText(String.format("Всего: %d | Ожидают: %d | Подтверждены: %d",
                bookings.size(), pending, confirmed));
    }

    private void updateButtons() {
        int row = requestsTable.getSelectedRow();
        boolean has = row >= 0 && row < currentRows.size();
        if (!has) {
            acceptButton.setEnabled(false);
            rejectButton.setEnabled(false);
            return;
        }

        Booking b = currentRows.get(row).booking;
        boolean isPending = b.getStatus() == Booking.BookingStatus.PENDING;

        acceptButton.setEnabled(isPending);
        rejectButton.setEnabled(isPending);
    }

    private void acceptRequest() {
        int row = requestsTable.getSelectedRow();
        if (row < 0 || row >= currentRows.size()) return;
        Booking b = currentRows.get(row).booking;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Принять заявку #" + b.getId() + "?",
                "Подтверждение",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        boolean ok = updateStatusHTTP(b.getId(), "CONFIRMED", null);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Заявка принята");
            loadRequests();
        } else {
            JOptionPane.showMessageDialog(this, "Ошибка принятия заявки");
        }
    }

    private void rejectRequest() {
        int row = requestsTable.getSelectedRow();
        if (row < 0 || row >= currentRows.size()) return;

        Booking b = currentRows.get(row).booking;

        String reason = JOptionPane.showInputDialog(this,
                "Причина отказа:",
                "Отклонение",
                JOptionPane.QUESTION_MESSAGE);

        if (reason == null || reason.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Укажите причину");
            return;
        }

        boolean ok = updateStatusHTTP(b.getId(), "CANCELLED", reason.trim());
        if (ok) {
            JOptionPane.showMessageDialog(this, "Заявка отклонена");
            loadRequests();
        } else {
            JOptionPane.showMessageDialog(this, "Ошибка отклонения заявки");
        }
    }

    private boolean updateStatusHTTP(Long bookingId, String status, String reason) {
        try {
            String body =
                    "bookingId=" + enc(String.valueOf(bookingId)) +
                            "&status=" + enc(status) +
                            (reason != null ? "&reason=" + enc(reason) : "");

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/booking-status"))
                    .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            return resp.statusCode() == 200;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void viewDetails() {
        int row = requestsTable.getSelectedRow();
        if (row < 0 || row >= currentRows.size()) {
            JOptionPane.showMessageDialog(this, "Выберите заявку");
            return;
        }

        BookingRow br = currentRows.get(row);
        showDetailsDialog(br.booking, br.student);
    }

    private void showDetailsDialog(Booking booking, Student student) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

        StringBuilder details = new StringBuilder();
        details.append("=== ДЕТАЛИ ЗАЯВКИ ===\n\n");

        if (student != null) {
            details.append("Ученик: ").append(student.getFirst_name()).append(" ").append(student.getLast_name()).append("\n");
            details.append("Email: ").append(student.getEmail()).append("\n");
            if (student.getGrade() != null) details.append("Класс: ").append(student.getGrade()).append("\n");
            details.append("\n");
        }

        details.append("Предмет: ").append(booking.getSubject()).append("\n");
        if (booking.getBookingDate() != null) {
            details.append("Дата/время: ").append(booking.getBookingDate().format(formatter)).append("\n");
        }
        details.append("Длительность: ").append(booking.getDuration()).append("\n");
        details.append("Статус: ").append(getStatusText(booking.getStatus())).append("\n");
        if (booking.getPrice() != null) details.append("Цена: ").append(booking.getPrice()).append(" руб.\n");
        if (booking.getNotes() != null && !booking.getNotes().isEmpty()) {
            details.append("\nПримечания:\n").append(booking.getNotes()).append("\n");
        }

        JTextArea textArea = new JTextArea(details.toString(), 15, 40);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JOptionPane.showMessageDialog(this, new JScrollPane(textArea),
                "Заявка #" + booking.getId(),
                JOptionPane.INFORMATION_MESSAGE);
    }

    private Student fetchStudent(Long studentId) {
        try {
            if (studentId == null) return null;
            String url = BASE_URL + "/api/students?id=" + studentId;
            HttpRequest req = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() != 200) return null;
            return parseStudentJson(resp.body());
        } catch (Exception e) {
            return null;
        }
    }

    private List<Booking> parseBookingsJson(String json) {
        List<Booking> list = new ArrayList<>();
        String j = json.trim();
        if (!j.startsWith("[") || !j.endsWith("]")) return list;

        j = j.substring(1, j.length() - 1).trim();
        if (j.isEmpty()) return list;

        List<String> objects = splitJsonObjects(j);
        for (String obj : objects) {
            Booking b = parseBookingObject(obj);
            if (b != null) list.add(b);
        }
        return list;
    }
    private Booking parseBookingObject(String obj) {
        try {
            String o = obj.trim();
            if (!o.startsWith("{") || !o.endsWith("}")) return null;

            Booking b = new Booking();

            b.setId((long) getLong(o, "id"));
            b.setStudentId((long) getLong(o, "student_id"));
            b.setTutorId((long) getLong(o, "tutor_id"));
            b.setSubject(getString(o, "subject"));
            b.setNotes(getString(o, "notes"));

            String status = getString(o, "status");
            if (status != null) b.setStatus(Booking.BookingStatus.valueOf(status));

            String bd = getString(o, "booking_date");
            if (bd != null && !bd.isEmpty()) b.setBookingDate(LocalDateTime.parse(bd));

            String dur = getString(o, "duration");
            if (dur != null && dur.contains(":")) {
                // "HH:mm" или "HH:mm:ss"
                String[] parts = dur.split(":");
                int hh = Integer.parseInt(parts[0]);
                int mm = Integer.parseInt(parts[1]);
                b.setDuration(LocalTime.of(hh, mm));
            }

            if (hasKey(o, "price")) {
                double price = getDouble(o, "price");
                // если пришло 0 и null отличать сложно без явного null, но ок
                b.setPrice(price);
            }

            return b;
        } catch (Exception e) {
            return null;
        }
    }

    private Student parseStudentJson(String json) {
        try {
            String o = json.trim();
            if (!o.startsWith("{") || !o.endsWith("}")) return null;

            Student s = new Student();
            s.setId((int) getLong(o, "id"));
            s.setFirst_name(getString(o, "first_name"));
            s.setLast_name(getString(o, "last_name"));
            s.setEmail(getString(o, "email"));
            s.setGrade(getString(o, "grade"));
            s.setSubjects(getString(o, "subjects"));
            return s;
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean hasKey(String json, String key) {
        return json.contains("\"" + key + "\":");
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private static List<String> splitJsonObjects(String s) {
        List<String> out = new ArrayList<>();
        int depth = 0;
        int start = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '{') depth++;
            else if (c == '}') depth--;
            if (depth == 0 && c == '}' && i + 1 < s.length()) {
                out.add(s.substring(start, i + 1));
                int j = i + 1;
                while (j < s.length() && (s.charAt(j) == ',' || Character.isWhitespace(s.charAt(j)))) j++;
                start = j;
                i = j - 1;
            }
        }
        if (start < s.length()) out.add(s.substring(start));
        return out;
    }

    private static String getString(String json, String key) {
        String p = "\"" + key + "\":";
        int i = json.indexOf(p);
        if (i < 0) return null;
        i += p.length();
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
        if (i >= json.length()) return null;

        if (json.charAt(i) == 'n') return null; // null
        if (json.charAt(i) != '"') return null;

        int start = ++i;
        StringBuilder sb = new StringBuilder();
        while (i < json.length()) {
            char c = json.charAt(i++);
            if (c == '\\') {
                if (i < json.length()) sb.append(json.charAt(i++));
            } else if (c == '"') break;
            else sb.append(c);
        }
        return sb.toString();
    }
    private static long getLong(String json, String key) {
        String p = "\"" + key + "\":";
        int i = json.indexOf(p);
        if (i < 0) return 0;
        i += p.length();
        while (i < json.length() && (json.charAt(i) == ' ')) i++;
        int start = i;
        while (i < json.length() && "-0123456789".indexOf(json.charAt(i)) >= 0) i++;
        return Long.parseLong(json.substring(start, i));
    }

    private static double getDouble(String json, String key) {
        String p = "\"" + key + "\":";
        int i = json.indexOf(p);
        if (i < 0) return 0;
        i += p.length();
        while (i < json.length() && (json.charAt(i) == ' ')) i++;
        int start = i;
        while (i < json.length() && "-0123456789.".indexOf(json.charAt(i)) >= 0) i++;
        return Double.parseDouble(json.substring(start, i));
    }

    private static class BookingRow {
        final Booking booking;
        final Student student;
        BookingRow(Booking b, Student s) {
            this.booking = b;
            this.student = s;
        }
    }
}