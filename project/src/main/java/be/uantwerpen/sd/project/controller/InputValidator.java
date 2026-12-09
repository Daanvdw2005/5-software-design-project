package be.uantwerpen.sd.project.controller;

// Shared parsing/validation of text-field input, used by the controllers.
// Every method throws an IllegalArgumentException with a message the view can show in an Alert.
final class InputValidator {

    private InputValidator() {
        // only static helpers
    }

    static String requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        return name.trim();
    }

    static int parseInt(String text, String fieldName) {
        try {
            return Integer.parseInt(text == null ? "" : text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a whole number");
        }
    }

    static int parseNonNegative(String text, String fieldName) {
        int value = parseInt(text, fieldName);
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative");
        }
        return value;
    }

    static String normalize(String text) {
        return text == null ? "" : text.trim();
    }
}
