package com.tutorapp.ui.tutor;

import com.tutorapp.model.Tutor;
import com.tutorapp.model.Payment;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TutorFinanceFrame extends JFrame {
    private static final String BASE_URL = "http://26.12.169.215:8080/server";
    private final HttpClient http = HttpClient.newHttpClient();

    private Tutor currentTutor;
    private List<Payment> payments;
    private JTable paymentsTable;
    private DefaultTableModel tableModel;

    public TutorFinanceFrame(Tutor tutor) {
        this.currentTutor = tutor;
        this.payments = new ArrayList<>();
        initComponents();
        loadDataFromServer();
    }

    private void initComponents() {
        setTitle("Финансы репетитора");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("История платежей", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"Дата урока", "Ученик", "Сумма", "Статус"};
        tableModel = new DefaultTableModel(columns, 0);

        paymentsTable = new JTable(tableModel);
        paymentsTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(paymentsTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JButton closeButton = new JButton("Закрыть");
        closeButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(closeButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadDataFromServer() {
        payments.clear();

        try {
            String url = BASE_URL + "/api/tutor-payments?tutorId=" + currentTutor.getId();
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            String json = http.send(req, HttpResponse.BodyHandlers.ofString()).body();

            payments = parsePaymentsJson(json);

            fillTable();

            if (payments.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Нет данных о платежах",
                        "Информация",
                        JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка загрузки платежей: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void fillTable() {
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");

        for (Payment payment : payments) {
            String lessonDateStr = payment.getLessonDate() != null ? sdf.format(payment.getLessonDate()) : "-";

            Object[] row = {
                    lessonDateStr,
                    payment.getStudentName(),
                    String.format("%.0f руб", payment.getAmount()),
                    payment.getStatus()
            };

            tableModel.addRow(row);
        }
    }

    private List<Payment> parsePaymentsJson(String json) {
        List<Payment> list = new ArrayList<>();
        if (json == null) return list;
        String s = json.trim();
        if (!s.contains("\"ok\":true")) return list;

        int arrStart = s.indexOf("\"payments\":[");
        if (arrStart < 0) return list;

        int start = s.indexOf("[", arrStart);
        int end = s.indexOf("]", start);
        if (start < 0 || end < 0) return list;

        String arr = s.substring(start + 1, end).trim();
        if (arr.isEmpty()) return list;

        String[] objs = arr.split("\\},\\{");
        for (String obj : objs) {
            String o = obj;
            if (!o.startsWith("{")) o = "{" + o;
            if (!o.endsWith("}")) o = o + "}";

            Payment p = new Payment();
            p.setId(getInt(o, "id"));
            p.setStudentName(getString(o, "studentName"));
            p.setAmount(getDouble(o, "amount"));
            p.setStatus(getString(o, "status"));

            String dateStr = getString(o, "lessonDate");
            p.setLessonDate(parseDate(dateStr));

            list.add(p);
        }
        return list;
    }

    private Date parseDate(String yyyyMmDd) {
        try {
            if (yyyyMmDd == null || yyyyMmDd.isBlank()) return null;
            return new SimpleDateFormat("yyyy-MM-dd").parse(yyyyMmDd);
        } catch (Exception e) {
            return null;
        }
    }

    private String getString(String json, String key) {
        String pat = "\"" + key + "\":";
        int i = json.indexOf(pat);
        if (i < 0) return "";
        int q1 = json.indexOf("\"", i + pat.length());
        int q2 = json.indexOf("\"", q1 + 1);
        if (q1 < 0 || q2 < 0) return "";
        return json.substring(q1 + 1, q2);
    }

    private int getInt(String json, String key) {
        try {
            String pat = "\"" + key + "\":";
            int i = json.indexOf(pat);
            if (i < 0) return 0;
            int start = i + pat.length();
            int end = findNumberEnd(json, start);
            return Integer.parseInt(json.substring(start, end).replaceAll("[^0-9-]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private double getDouble(String json, String key) {
        try {
            String pat = "\"" + key + "\":";
            int i = json.indexOf(pat);
            if (i < 0) return 0;
            int start = i + pat.length();
            int end = findNumberEnd(json, start);
            return Double.parseDouble(json.substring(start, end).replaceAll("[^0-9\\.-]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private int findNumberEnd(String s, int start) {
        int i = start;
        while (i < s.length()) {
            char c = s.charAt(i);
            if ((c >= '0' && c <= '9') || c == '.' || c == '-' || c == ' ') {
                i++;
            } else {
                break;
            }
        }
        return i;
    }
}