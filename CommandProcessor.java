import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class CommandProcessor {
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ROOT);

    public String process(String input) {
        String commandLine = input.trim();
        if (commandLine.isEmpty()) {
            return "ERROR: Command cannot be empty.";
        }

        int separator = firstWhitespace(commandLine);
        String command = (separator < 0
                ? commandLine
                : commandLine.substring(0, separator)).toUpperCase(Locale.ROOT);
        String argument = separator < 0
                ? ""
                : commandLine.substring(separator).trim();

        switch (command) {
            case "UPPER":
                return transform(argument, "UPPER", value -> value.toUpperCase(Locale.ROOT));
            case "LOWER":
                return transform(argument, "LOWER", value -> value.toLowerCase(Locale.ROOT));
            case "REVERSE":
                return transform(argument, "REVERSE", value -> new StringBuilder(value).reverse().toString());
            case "LENGTH":
                return transform(argument, "LENGTH", value -> String.valueOf(value.length()));
            case "TIME":
                return argument.isEmpty()
                        ? LocalTime.now().format(TIME_FORMAT)
                        : "ERROR: TIME does not accept an argument.";
            case "EXIT":
                return argument.isEmpty()
                        ? "BYE"
                        : "ERROR: EXIT does not accept an argument.";
            default:
                return "ERROR: Unknown command. Supported commands: UPPER, LOWER, REVERSE, LENGTH, TIME, EXIT.";
        }
    }

    private String transform(String argument, String command, TextOperation operation) {
        if (argument.isEmpty()) {
            return "ERROR: " + command + " requires text.";
        }
        return operation.apply(argument);
    }

    private int firstWhitespace(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (Character.isWhitespace(value.charAt(i))) {
                return i;
            }
        }
        return -1;
    }

    private interface TextOperation {
        String apply(String value);
    }
}
