package com.chuka.gradesystem.util;

import java.util.Locale;

public class FormatTest {

    public static void main(String[] args) {
        String s_id = "S001";
        String s_name = "Alice Smith";
        double gpa = 3.85;

        // Test with default locale
        try {
            String formattedString = String.format("%s - %s (GPA: %.2f)", s_id, s_name, gpa);
            System.out.println("Default Locale: " + Locale.getDefault());
            System.out.println("Formatted String: " + formattedString);
        } catch (Exception e) {
            System.out.println("Error with default locale:");
            e.printStackTrace();
        }

        System.out.println("---");

        // Test with a different locale (e.g., German)
        try {
            Locale.setDefault(Locale.GERMAN);
            String formattedString = String.format("%s - %s (GPA: %.2f)", s_id, s_name, gpa);
            System.out.println("Default Locale: " + Locale.getDefault());
            System.out.println("Formatted String: " + formattedString);
        } catch (Exception e) {
            System.out.println("Error with German locale:");
            e.printStackTrace();
        }
    }
}
