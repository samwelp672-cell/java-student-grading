package com.chuka.gradesystem.gui;

import com.chuka.gradesystem.model.Student;
import com.chuka.gradesystem.service.DataManager;
import com.chuka.gradesystem.service.GradeService;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;
import com.chuka.gradesystem.model.Grade;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DashboardPanel extends JPanel {

    private DataManager dataManager;
    private GradeService gradeService;

    private JLabel totalStudentsLabel;
    private JLabel totalCoursesLabel;
    private JLabel totalGradesLabel;
    private JLabel averageGpaLabel;
    private JList<String> honorRollList;
    private DefaultListModel<String> honorRollListModel;
    private GradeDistributionPanel gradeDistributionPanel;

    public DashboardPanel(DataManager dataManager, GradeService gradeService) {
        this.dataManager = dataManager;
        this.gradeService = gradeService;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Main content panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        // Statistics Panel
        JPanel statsPanel = createStatsPanel();
        mainPanel.add(statsPanel, BorderLayout.NORTH);

        // Honor Roll Panel
        JPanel honorRollPanel = createHonorRollPanel();
        mainPanel.add(honorRollPanel, BorderLayout.CENTER);

        // Grade Distribution Panel
        gradeDistributionPanel = new GradeDistributionPanel();
        mainPanel.add(gradeDistributionPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        // Refresh Button
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshData());
        add(refreshButton, BorderLayout.SOUTH);

        refreshData();
    }

    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Overall Statistics"));

        totalStudentsLabel = createStatLabel("Total Students: 0");
        totalCoursesLabel = createStatLabel("Total Courses: 0");
        totalGradesLabel = createStatLabel("Total Grades: 0");
        averageGpaLabel = createStatLabel("Average GPA: 0.0");

        statsPanel.add(createStatBox(totalStudentsLabel));
        statsPanel.add(createStatBox(totalCoursesLabel));
        statsPanel.add(createStatBox(totalGradesLabel));
        statsPanel.add(createStatBox(averageGpaLabel));

        return statsPanel;
    }

    private JLabel createStatLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        return label;
    }
    
    private JPanel createStatBox(JLabel label) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createHonorRollPanel() {
        JPanel honorRollPanel = new JPanel(new BorderLayout());
        honorRollPanel.setBorder(BorderFactory.createTitledBorder("Honor Roll Students (GPA >= 3.5)"));

        honorRollListModel = new DefaultListModel<>();
        honorRollList = new JList<>(honorRollListModel);
        honorRollList.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(honorRollList);

        honorRollPanel.add(scrollPane, BorderLayout.CENTER);
        return honorRollPanel;
    }

    public void refreshData() {
        // Load data
        List<Student> students = dataManager.loadAllStudents();
        List<com.chuka.gradesystem.model.Course> courses = dataManager.loadAllCourses();
        List<Grade> grades = dataManager.loadAllGrades();

        // Update statistics
        totalStudentsLabel.setText("Total Students: " + students.size());
        totalCoursesLabel.setText("Total Courses: " + courses.size());
        totalGradesLabel.setText("Total Grades: " + grades.size());

        double totalGpa = 0;
        int studentsWithGrades = 0;
        for (Student student : students) {
            if (student.getGrades() != null && !student.getGrades().isEmpty()) {
                totalGpa += gradeService.calculateCGPA(student);
                studentsWithGrades++;
            }
        }
        double averageGpa = (studentsWithGrades > 0) ? (totalGpa / studentsWithGrades) : 0.0;
        averageGpaLabel.setText(String.format(Locale.US, "Average GPA: %.2f", averageGpa));

        // Update honor roll
        honorRollListModel.clear();
        List<Student> honorRollStudents = students.stream()
                .filter(gradeService::isHonorRoll)
                .collect(Collectors.toList());

        if (honorRollStudents.isEmpty()) {
            honorRollListModel.addElement("No students on the honor roll.");
        } else {
            honorRollStudents.forEach(student -> {
                double gpa = gradeService.calculateCGPA(student);
                honorRollListModel.addElement(String.format(Locale.US, "%s - %s (GPA: %.2f)",
                        student.getStudentId(), student.getName(), gpa));
            });
        }

        // Update grade distribution
        gradeDistributionPanel.updateGrades(grades);
    }
    
    /**
     * Inner class for custom painting of the grade distribution chart.
     */
    private class GradeDistributionPanel extends JPanel {
        private Map<String, Integer> gradeCounts = new HashMap<>();
        private final String[] GRADES = {"A", "B", "C", "D", "F"};
        private final Color[] COLORS = {new Color(70, 130, 180), new Color(100, 149, 237), new Color(135, 206, 250), new Color(255, 165, 0), new Color(255, 99, 71)};

        public GradeDistributionPanel() {
            setBorder(BorderFactory.createTitledBorder("Grade Distribution"));
            setPreferredSize(new Dimension(0, 200));
            for (String grade : GRADES) {
                gradeCounts.put(grade, 0);
            }
        }

        public void updateGrades(List<Grade> grades) {
            gradeCounts.clear();
             for (String grade : GRADES) {
                gradeCounts.put(grade, 0);
            }
            for (Grade grade : grades) {
                String letterGrade = gradeService.getLetterGrade(grade.getScore());
                gradeCounts.put(letterGrade, gradeCounts.getOrDefault(letterGrade, 0) + 1);
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            
            int totalGrades = gradeCounts.values().stream().mapToInt(Integer::intValue).sum();
            if (totalGrades == 0) {
                 g2d.drawString("No grade data to display.", getWidth() / 2 - 50, getHeight() / 2);
                return;
            }

            int barWidth = getWidth() / (GRADES.length * 2);
            int maxCount = gradeCounts.values().stream().mapToInt(Integer::intValue).max().orElse(0);
            int chartHeight = getHeight() - 50;

            for (int i = 0; i < GRADES.length; i++) {
                String grade = GRADES[i];
                int count = gradeCounts.getOrDefault(grade, 0);
                int barHeight = (maxCount == 0) ? 0 : (int) (((double) count / maxCount) * chartHeight);

                int x = (i * 2 + 1) * barWidth;
                int y = chartHeight - barHeight + 30;

                g2d.setColor(COLORS[i]);
                g2d.fillRect(x, y, barWidth, barHeight);

                g2d.setColor(Color.BLACK);
                g2d.drawRect(x, y, barWidth, barHeight);
                g2d.drawString(grade, x + barWidth / 2 - 5, chartHeight + 45);
                g2d.drawString(String.valueOf(count), x + barWidth / 2 - 5, y - 5);
            }
        }
    }
}