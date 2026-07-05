import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.IOException;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;
import java.time.Instant;

public class TaskCLI {
    public static void main(String[] args) {
        App app = new App(args);
        app.run();
    }
}

class App {

    private static final Path FILE_PATH = Paths.get("tasks.json");

    String[] args;

    App(String[] args) {
        this.args = args;

        try {
            if (!Files.exists(FILE_PATH) || Files.readString(FILE_PATH).isBlank()) {
                Files.writeString(FILE_PATH, "[\n]");
            }
        } catch (IOException e) {
            System.err.println("Error opening file: " + e.getMessage());
        }  
    }

    public void addTask(String description) throws IOException {
        String content = Files.readString(FILE_PATH).trim();

 
        String currTimestamp = Instant.now().toString();
        String uuid = UUID.randomUUID().toString();
        String newJsonObj = String.format("  {\"id\": \"%s\", \"description\": \"%s\", \"status\": \"%s\", \"createdAt\": \"%s\", \"updatedAt\": \"%s\"}", uuid, description, Status.TODO.getLabel(), currTimestamp, currTimestamp);

        // Strip the closing bracket, format the comma separators, and re-append the bracket
        if (content.equals("[") || content.equals("[\n]")) {
            content = "[\n" + newJsonObj + "\n]";
        } else {
            content = content.substring(0, content.lastIndexOf("]")).trim();
            content = content + ",\n" + newJsonObj + "\n]";
        }
        
        Files.writeString(FILE_PATH, content);

        System.out.printf("Task added successfully (ID: %s).%n", uuid);
    }

    public void updateTask(String uuid, String newStatus, String description) throws IOException {
        String content = Files.readString(FILE_PATH);

        String[] lines = content.split("\n");
        StringBuilder updatedContent = new StringBuilder();
        String currTimestamp = Instant.now().toString();

        for (String line : lines) {
            if (line.contains("\"id\": \"" + uuid + "\"")) { 
                if (newStatus != null) {
                    line = line.replaceAll("\"status\": \"[^\"]+\"", "\"status\": \"" + newStatus + "\"");
                }
                line = line.replaceAll("\"updatedAt\": \"[^\"]+\"", "\"updatedAt\": \"" + currTimestamp + "\"");
                if (description != null) {
                    line = line.replaceAll("\"description\": \"[^\"]+\"", "\"description\": \"" + description + "\"");
                }
            }
            updatedContent.append(line).append("\n");
        }
        Files.writeString(FILE_PATH, updatedContent.toString().trim());
    }

    public void listTasks(boolean todo, boolean inProgress, boolean done) throws IOException {
        String content = Files.readString(FILE_PATH);

        String[] lines = content.split("\n");
        StringBuilder updatedContent = new StringBuilder();
        String currTimestamp = Instant.now().toString();

        for (String line : lines) {
            if (!done && line.contains("\"status\": \"done\"")) { 
            } else if (!todo && line.contains("\"status\": \"todo\"")) { 
            } else if (!inProgress && line.contains("\"status\": \"in-progress\"")) { 
            } else updatedContent.append(line).append("\n");
        }
        System.out.println(updatedContent.toString());
    }

    public void deleteTask(String uuid) throws IOException {
        String content = Files.readString(FILE_PATH);

        String[] lines = content.split("\n");
        StringBuilder updatedContent = new StringBuilder();
        String currTimestamp = Instant.now().toString();

        for (String line : lines) {
            if (line.contains("\"id\": \"" + uuid + "\"")) { 
            } else {
                updatedContent.append(line).append("\n");
            }
        }
        Files.writeString(FILE_PATH, updatedContent.toString().trim());
    }

    public void run() {
        if (args.length > 3) {
            System.out.printf("Error: There can't be more than 3 arguments.%n");
            System.exit(1);
        }

        if (args.length == 0) {
            System.out.printf("Error: There should be atleast 1 argument.%n");
            System.exit(1);
        }

        boolean isNotValid = true;

        Command command = null;

        for (Command com : Command.values()) {
            if (com.getLabel().equals(args[0])) {
                command = com;
                isNotValid = false;
                break;
            }
        }

        if (isNotValid) {
            System.out.printf("Error: %s is not a valid command.%n", args[0]);
            System.exit(1);
        }

        switch (command) {
            case Command.ADD -> {
                if (args.length != 2) {
                    System.out.printf("Error: 1 argument required after %s.%n", command.getLabel());
                    System.exit(1);
                }

                String description = args[1];

                try {
                    addTask(description);
                } catch (Exception e) {
                    System.out.printf("Error: something went wrong while parsing file.%n");
                    System.exit(1);
                }
            }
            case Command.UPDATE -> {
                if (args.length != 3) {
                    System.out.printf("Error: 2 arguments required after %s.%n", command.getLabel());
                    System.exit(1);
                }
                String uuid = args[1];
                String description = args[2];

                try {
                    updateTask(uuid, null, description);
                } catch (Exception e) {
                    System.out.printf("Error: something went wrong while parsing file.%n");
                    System.exit(1);
                }
            }
            case Command.DELETE -> {
                if (args.length != 2) {
                    System.out.printf("Error: 1 argument required after %s.%n", command.getLabel());
                    System.exit(1);
                }
                String uuid = args[1];
                try {
                    deleteTask(uuid);
                } catch (Exception e) {
                    System.out.printf("Error: something went wrong while parsing file.%n");
                    System.exit(1);
                }
            }
            case Command.MARK_IN_PROGRESS -> {
                if (args.length != 2) {
                    System.out.printf("Error: 1 argument required after %s.%n", command.getLabel());
                    System.exit(1);
                }
                String uuid = args[1];
                try {
                    updateTask(uuid, Status.IN_PROGRESS.getLabel(), null);
                } catch (Exception e) {
                    System.out.printf("Error: something went wrong while parsing file.%n");
                    System.exit(1);
                }
            }
            case Command.MARK_DONE -> {
                if (args.length != 2) {
                    System.out.printf("Error: 1 argument required after %s.%n", command.getLabel());
                    System.exit(1);
                }
                String uuid = args[1];
                try {
                    updateTask(uuid, Status.DONE.getLabel(), null);
                } catch (Exception e) {
                    System.out.printf("Error: something went wrong while parsing file.%n");
                    System.exit(1);
                }
            }
            case Command.LIST -> {
                if (args.length == 1) {
                    try {
                        listTasks(true, true, true);
                    } catch (Exception e) {
                        System.out.printf("Error: something went wrong while parsing file.%n");
                        System.exit(1);
                    }
                } else if (args.length == 2) {
                    String listOperation = args[1];
                    boolean isNotValidStatus = true;

                    Status status = null;

                    for (Status stat : Status.values()) {
                        if (stat.getLabel().equals(args[1])) {
                            status = stat;
                            isNotValidStatus = false;
                            break;
                        }
                    }

                    if (isNotValidStatus) {
                        System.out.printf("Error: %s is not a valid status.%n", args[1]);
                        System.exit(1);
                    }

                    try {
                        switch (status) {
                            case Status.TODO -> {
                                listTasks(true, false, false);
                            }
                            case Status.IN_PROGRESS-> {
                                listTasks(false, true, false);
                            }
                            case Status.DONE -> {
                                listTasks(false, false, true);
                            }
                        }
                    } catch (Exception e) {
                        System.out.printf("Error: something went wrong while parsing file.%n");
                        System.exit(1);
                    }
                } else {
                    System.out.printf("Error. More than 1 argument after %s is not allowed%n", command.getLabel());
                    System.exit(1);
                }
            }
        }

    }
}

enum Command {
    ADD("add"),
    UPDATE("update"),
    DELETE("delete"),
    MARK_IN_PROGRESS("mark-in-progress"),
    MARK_DONE("mark-done"),
    LIST("list");

    private final String label;
    Command(String label) { this.label = label; }
    public String getLabel() { return label; }

}

enum Status {
    TODO("todo"),
    IN_PROGRESS("in-progress"),
    DONE("done");

    private final String label;
    Status(String label) { this.label = label; }
    public String getLabel() { return label; }
}

