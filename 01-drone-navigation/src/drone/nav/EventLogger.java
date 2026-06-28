package drone.nav;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * Logs events to a text file and the console.
 * Each entry gets a timestamp prefix.
 * The file name includes a random number so multiple runs dont overwrite.
 * @author Joshua Koshy
 */
public class EventLogger {

    private PrintWriter writer;
    private DateTimeFormatter dtf;
    private String fileName;

    /**
     * Creates the logger and opens the log file.
     * File name is like "log_7284.txt".
     */
    public EventLogger() {
        int id = new Random().nextInt(9000) + 1000;  // 4 digit number
        this.fileName = "log_" + id + ".txt";
        this.dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        try {
            this.writer = new PrintWriter(new FileWriter(fileName, true));
        } catch (IOException e) {
            System.err.println("could not create log file: " + e.getMessage());
        }
    }

    /**
     * Writes a message to both console and the log file with a timestamp.
     * @param msg the message to log
     */
    public void record(String msg) {
        String time = LocalDateTime.now().format(dtf);
        String line = time + " > " + msg;
        System.out.println(line);
        if (writer != null) {
            writer.println(line);
            writer.flush();
        }
    }

    /** @return the log file name */
    public String getFileName() {
        return fileName;
    }

    /** Closes the file writer. */
    public void close() {
        if (writer != null) {
            record("-- log ended --");
            writer.close();
        }
    }
}