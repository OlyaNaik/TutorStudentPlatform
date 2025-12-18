package com.tutorapp.ui.student;

import com.tutorapp.model.Student;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class LessonsFrame extends JFrame {
    private Student currentStudent;
    private LocalDate currentDate;
    private Map<LocalDate, String> lessonsMap;

    private JLabel monthYearLabel;
    private JPanel calendarPanel;
    private JTextArea dayDetailsArea;

    public LessonsFrame(Student student) {
        this.currentStudent = student;
        this.currentDate = LocalDate.now();
        this.lessonsMap = new HashMap<>();

        initUI();
    }

    private void initUI() {
        setTitle("Мои занятия");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new BorderLayout());

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        JButton prevYearBtn = new JButton("<< Год");
        JButton prevMonthBtn = new JButton("< Месяц");
        JButton todayBtn = new JButton("Сегодня");
        JButton nextMonthBtn = new JButton("Месяц >");
        JButton nextYearBtn = new JButton("Год >>");

        monthYearLabel = new JLabel("", SwingConstants.CENTER);
        monthYearLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

        navPanel.add(prevYearBtn);
        navPanel.add(prevMonthBtn);
        navPanel.add(todayBtn);
        navPanel.add(nextMonthBtn);
        navPanel.add(nextYearBtn);

        topPanel.add(navPanel, BorderLayout.NORTH);
        topPanel.add(monthYearLabel, BorderLayout.CENTER);

        JButton addLessonBtn = new JButton("+ Добавить занятие");
        addLessonBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        addLessonBtn.setPreferredSize(new Dimension(200, 35));
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(addLessonBtn);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        calendarPanel = new JPanel(new GridLayout(0, 7, 2, 2));
        calendarPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));

        JPanel detailsPanel = new JPanel(new BorderLayout());
        detailsPanel.setBorder(BorderFactory.createTitledBorder("Занятия на выбранный день"));

        dayDetailsArea = new JTextArea();
        dayDetailsArea.setEditable(false);
        dayDetailsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        dayDetailsArea.setLineWrap(true);
        dayDetailsArea.setWrapStyleWord(true);

        JScrollPane detailsScroll = new JScrollPane(dayDetailsArea);
        detailsScroll.setPreferredSize(new Dimension(300, 0));

        detailsPanel.add(detailsScroll, BorderLayout.CENTER);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(calendarPanel, BorderLayout.CENTER);
        mainPanel.add(detailsPanel, BorderLayout.EAST);

        prevYearBtn.addActionListener(e -> {
            currentDate = currentDate.minusYears(1);
            updateCalendar();
        });

        prevMonthBtn.addActionListener(e -> {
            currentDate = currentDate.minusMonths(1);
            updateCalendar();
        });

        todayBtn.addActionListener(e -> {
            currentDate = LocalDate.now();
            updateCalendar();
        });

        nextMonthBtn.addActionListener(e -> {
            currentDate = currentDate.plusMonths(1);
            updateCalendar();
        });

        nextYearBtn.addActionListener(e -> {
            currentDate = currentDate.plusYears(1);
            updateCalendar();
        });

        addLessonBtn.addActionListener(e -> {
            addNewLesson();
        });

        updateCalendar();

        add(mainPanel);
        setVisible(true);
    }

    private void updateCalendar() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy", java.util.Locale.forLanguageTag("ru"));
        monthYearLabel.setText(currentDate.format(formatter));

        calendarPanel.removeAll();

        String[] daysOfWeek = {"Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"};
        for (String day : daysOfWeek) {
            JLabel dayLabel = new JLabel(day, SwingConstants.CENTER);
            dayLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
            dayLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            dayLabel.setBackground(new Color(240, 240, 240));
            dayLabel.setOpaque(true);
            calendarPanel.add(dayLabel);
        }

        YearMonth yearMonth = YearMonth.from(currentDate);
        LocalDate firstOfMonth = yearMonth.atDay(1);
        int dayOfWeek = firstOfMonth.getDayOfWeek().getValue();

        for (int i = 1; i < dayOfWeek; i++) {
            calendarPanel.add(new JPanel());
        }

        int daysInMonth = yearMonth.lengthOfMonth();
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = yearMonth.atDay(day);
            JPanel dayPanel = createDayPanel(date);
            calendarPanel.add(dayPanel);
        }

        int totalCells = 42;
        int cellsUsed = dayOfWeek - 1 + daysInMonth;
        for (int i = cellsUsed; i < totalCells; i++) {
            calendarPanel.add(new JPanel());
        }

        calendarPanel.revalidate();
        calendarPanel.repaint();
    }

    private JPanel createDayPanel(LocalDate date) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        JLabel dayLabel = new JLabel(String.valueOf(date.getDayOfMonth()), SwingConstants.CENTER);
        dayLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));

        if (date.equals(LocalDate.now())) {
            panel.setBackground(new Color(173, 216, 230));
            dayLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        } else if (date.getMonthValue() != currentDate.getMonthValue()) {
            panel.setBackground(new Color(245, 245, 245));
            dayLabel.setForeground(Color.GRAY);
        }

        if (lessonsMap.containsKey(date)) {
            JLabel lessonIndicator = new JLabel("•");
            lessonIndicator.setForeground(Color.RED);
            lessonIndicator.setFont(new Font("SansSerif", Font.BOLD, 20));
            lessonIndicator.setHorizontalAlignment(SwingConstants.CENTER);
            panel.add(lessonIndicator, BorderLayout.SOUTH);
        }

        panel.add(dayLabel, BorderLayout.NORTH);
        panel.setOpaque(true);

        panel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                showDayDetails(date);
            }
        });

        return panel;
    }

    private void showDayDetails(LocalDate date) {
        StringBuilder details = new StringBuilder();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

        details.append("Дата: ").append(date.format(dateFormatter)).append("\n");
        details.append("------------------------\n\n");

        if (lessonsMap.containsKey(date)) {
            details.append(lessonsMap.get(date));
        } else {
            details.append("Занятий нет\n\n");
            details.append("Чтобы добавить занятие:\n");
            details.append("1. Нажмите кнопку 'Добавить занятие'\n");
            details.append("2. Выберите дату: ").append(date.format(dateFormatter)).append("\n");
            details.append("3. Заполните информацию о занятии");
        }

        dayDetailsArea.setText(details.toString());
        dayDetailsArea.setCaretPosition(0);
    }

    private void addNewLesson() {
        JDialog dialog = new JDialog(this, "Добавить занятие", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Дата:"), gbc);

        gbc.gridx = 1; gbc.gridy = row;
        JTextField dateField = new JTextField(LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")), 15);
        formPanel.add(dateField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Время начала:"), gbc);

        gbc.gridx = 1; gbc.gridy = row;
        JComboBox<String> hourCombo = new JComboBox<>();
        JComboBox<String> minuteCombo = new JComboBox<>();

        for (int i = 8; i <= 21; i++) {
            hourCombo.addItem(String.format("%02d", i));
        }
        for (int i = 0; i < 60; i += 5) {
            minuteCombo.addItem(String.format("%02d", i));
        }

        JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        timePanel.add(hourCombo);
        timePanel.add(new JLabel(":"));
        timePanel.add(minuteCombo);
        formPanel.add(timePanel, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Длительность:"), gbc);

        gbc.gridx = 1; gbc.gridy = row;
        JComboBox<String> durationCombo = new JComboBox<>(new String[]{"45 мин", "60 мин", "90 мин", "120 мин"});
        formPanel.add(durationCombo, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Предмет:"), gbc);

        gbc.gridx = 1; gbc.gridy = row;
        JComboBox<String> subjectCombo = new JComboBox<>(new String[]{
                "Математика", "Физика", "Химия", "Информатика",
                "Русский язык", "Литература", "История", "Английский язык"
        });
        formPanel.add(subjectCombo, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Тип:"), gbc);

        gbc.gridx = 1; gbc.gridy = row;
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Онлайн", "Оффлайн", "Самоподготовка"});
        formPanel.add(typeCombo, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("Описание:"), gbc);

        gbc.gridx = 1; gbc.gridy = row;
        JTextArea descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        formPanel.add(scrollPane, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton saveBtn = new JButton("Сохранить");
        JButton cancelBtn = new JButton("Отмена");

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        saveBtn.addActionListener(e -> {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
                LocalDate selectedDate = LocalDate.parse(dateField.getText(), formatter);

                String time = hourCombo.getSelectedItem() + ":" + minuteCombo.getSelectedItem();
                String subject = (String) subjectCombo.getSelectedItem();
                String type = (String) typeCombo.getSelectedItem();
                String duration = (String) durationCombo.getSelectedItem();
                String description = descriptionArea.getText().trim();

                String lessonInfo = String.format(
                        subject, time, duration, type,
                        description.isEmpty() ? "Без описания" : description
                );

                lessonsMap.put(selectedDate, lessonInfo);

                updateCalendar();

                showDayDetails(selectedDate);

                JOptionPane.showMessageDialog(dialog,
                        "Занятие успешно добавлено!",
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);

                dialog.dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Ошибка в формате даты. Используйте ДД.ММ.ГГГГ",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
}