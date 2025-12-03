package com.chuka.gradesystem.gui;

import com.chuka.gradesystem.model.Course;
import com.chuka.gradesystem.service.DataManager;
import com.chuka.gradesystem.util.Constants;
import com.chuka.gradesystem.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class CoursePanel extends JPanel implements ActionListener, KeyListener {

    private DataManager dataManager;

    // Table components
    private JTable courseTable;
    private DefaultTableModel tableModel;
    private JScrollPane tableScrollPane;

    // Form components
    private JTextField courseCodeField, courseNameField, instructorField, searchField;
    private JSpinner creditsSpinner;

    // Buttons
    private JButton addButton, updateButton, deleteButton, clearButton;

    public CoursePanel(DataManager dataManager) {
        this.dataManager = dataManager;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        initializeComponents();
        refreshData();
    }

    private void initializeComponents() {
        // Create table
        createTable();

        // Create form panel
        JPanel formPanel = createFormPanel();

        // Create button panel
        JPanel buttonPanel = createButtonPanel();

        // Create search panel
        JPanel searchPanel = createSearchPanel();

        // Layout
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(searchPanel, BorderLayout.NORTH);
        topPanel.add(tableScrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(formPanel, BorderLayout.CENTER);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void createTable() {
        tableModel = new DefaultTableModel(new String[]{"Code", "Name", "Credits", "Instructor"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        courseTable = new JTable(tableModel);
        courseTable.setFont(new Font("Arial", Font.PLAIN, 12));
        courseTable.setRowHeight(25);
        courseTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        courseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        courseTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    loadSelectedCourse();
                }
            }
        });

        tableScrollPane = new JScrollPane(courseTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Course Records"));
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 4, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Course Information"));

        // Row 1
        panel.add(new JLabel("Course Code:"));
        courseCodeField = new JTextField();
        panel.add(courseCodeField);

        panel.add(new JLabel("Course Name:"));
        courseNameField = new JTextField();
        panel.add(courseNameField);

        // Row 2
        panel.add(new JLabel("Credits:"));
        SpinnerNumberModel creditsModel = new SpinnerNumberModel(3, 1, 10, 1);
        creditsSpinner = new JSpinner(creditsModel);
        panel.add(creditsSpinner);

        panel.add(new JLabel("Instructor:"));
        instructorField = new JTextField();
        panel.add(instructorField);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        addButton = new JButton("Add Course");
        addButton.addActionListener(this);

        updateButton = new JButton("Update");
        updateButton.addActionListener(this);

        deleteButton = new JButton("Delete");
        deleteButton.addActionListener(this);

        clearButton = new JButton("Clear");
        clearButton.addActionListener(this);

        panel.add(addButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        panel.add(clearButton);

        return panel;
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        panel.add(new JLabel("Search:"));
        searchField = new JTextField(30);
        searchField.addKeyListener(this);
        panel.add(searchField);

        return panel;
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        List<Course> courses = dataManager.loadAllCourses();
        for (Course course : courses) {
            Object[] row = {
                    course.getCourseCode(),
                    course.getCourseName(),
                    course.getCredits(),
                    course.getInstructor()
            };
            tableModel.addRow(row);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addButton) {
            addCourse();
        } else if (e.getSource() == updateButton) {
            updateCourse();
        } else if (e.getSource() == deleteButton) {
            deleteCourse();
        } else if (e.getSource() == clearButton) {
            clearForm();
        }
    }

    private void addCourse() {
        if (!validateInput()) {
            return;
        }

        Course course = new Course(
                courseCodeField.getText().trim(),
                courseNameField.getText().trim(),
                (Integer) creditsSpinner.getValue(),
                instructorField.getText().trim()
        );

        if (dataManager.saveCourse(course)) {
            JOptionPane.showMessageDialog(this, "Course added successfully!");
            refreshData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add course!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateCourse() {
        int selectedRow = courseTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a course to update.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!validateInput()) {
            return;
        }

        String courseCode = (String) tableModel.getValueAt(selectedRow, 0);
        Course course = dataManager.findCourseByCode(courseCode);

        if (course != null) {
            course.setCourseName(courseNameField.getText().trim());
            course.setCredits((Integer) creditsSpinner.getValue());
            course.setInstructor(instructorField.getText().trim());
            course.setCourseCode(courseCodeField.getText().trim());


            if (dataManager.updateCourse(course)) {
                JOptionPane.showMessageDialog(this, "Course updated successfully!");
                refreshData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update course!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteCourse() {
        int selectedRow = courseTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, Constants.MSG_NO_SELECTION, "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String courseCode = (String) tableModel.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this, Constants.MSG_DELETE_CONFIRM, "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (dataManager.deleteCourse(courseCode)) {
                JOptionPane.showMessageDialog(this, "Course deleted successfully!");
                refreshData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete course!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadSelectedCourse() {
        int selectedRow = courseTable.getSelectedRow();
        if (selectedRow == -1) {
            return;
        }

        String courseCode = (String) tableModel.getValueAt(selectedRow, 0);
        Course course = dataManager.findCourseByCode(courseCode);

        if (course != null) {
            courseCodeField.setText(course.getCourseCode());
            courseNameField.setText(course.getCourseName());
            creditsSpinner.setValue(course.getCredits());
            instructorField.setText(course.getInstructor());
        }
    }

    private void clearForm() {
        courseCodeField.setText("");
        courseNameField.setText("");
        creditsSpinner.setValue(1);
        instructorField.setText("");
    }

    private boolean validateInput() {
        if (!ValidationUtil.isValidCourseCode(courseCodeField.getText())) {
            JOptionPane.showMessageDialog(this, "Invalid Course Code format!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (ValidationUtil.isEmpty(courseNameField.getText())) {
            JOptionPane.showMessageDialog(this, "Please enter a Course Name!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!ValidationUtil.isValidCredits((Integer) creditsSpinner.getValue())) {
            JOptionPane.showMessageDialog(this, "Invalid credits value!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private void searchCourses(String query) {
        tableModel.setRowCount(0);
        List<Course> courses = dataManager.loadAllCourses();
        for (Course course : courses) {
            if (course.getCourseName().toLowerCase().contains(query.toLowerCase()) ||
                course.getCourseCode().toLowerCase().contains(query.toLowerCase())) {

                Object[] row = {
                        course.getCourseCode(),
                        course.getCourseName(),
                        course.getCredits(),
                        course.getInstructor()
                };
                tableModel.addRow(row);
            }
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            refreshData();
        } else {
            searchCourses(query);
        }
    }
}