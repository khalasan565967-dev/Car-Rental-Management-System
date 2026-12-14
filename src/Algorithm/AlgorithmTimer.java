package Algorithm;

import javax.swing.JLabel;
import java.util.Locale;

/**
 * High-precision execution timer for Data Structures & Algorithms (DSA) operations.
 * Measures search, filter, and sort durations in nanoseconds and formats them in seconds.
 */
public class AlgorithmTimer {

    private long startTimeNano;
    private long endTimeNano;
    private boolean running;

    public AlgorithmTimer() {
        this.startTimeNano = 0L;
        this.endTimeNano = 0L;
        this.running = false;
    }

    /**
     * Starts or restarts the timer using System.nanoTime().
     */
    public void start() {
        this.startTimeNano = System.nanoTime();
        this.endTimeNano = this.startTimeNano;
        this.running = true;
    }

    /**
     * Stops the timer and records the ending timestamp.
     */
    public void stop() {
        if (this.running) {
            this.endTimeNano = System.nanoTime();
            this.running = false;
        }
    }

    /**
     * Returns the elapsed time in nanoseconds.
     */
    public long getElapsedNanos() {
        long end = this.running ? System.nanoTime() : this.endTimeNano;
        return Math.max(0L, end - this.startTimeNano);
    }

    /**
     * Returns the elapsed time in seconds (e.g., 0.000142).
     */
    public double getElapsedSeconds() {
        return getElapsedNanos() / 1_000_000_000.0;
    }

    /**
     * Formats the elapsed time in seconds to 6 decimal places.
     */
    public String getFormattedSeconds() {
        return String.format(Locale.US, "%.6f sec", getElapsedSeconds());
    }

    /**
     * Builds a presentable summary string for UI labels.
     * Example: "Bubble Sort: 0.000124 sec | 8 records"
     */
    public String formatResult(String operationName, int recordCount) {
        String unit = (recordCount == 1) ? "record" : "records";
        return operationName + ": " + getFormattedSeconds() + "  |  " + recordCount + " " + unit;
    }

    /**
     * Stops the timer and directly updates a Swing JLabel with the formatted result.
     */
    public void stopAndDisplay(JLabel targetLabel, String operationName, int recordCount) {
        stop();
        if (targetLabel != null) {
            targetLabel.setText(formatResult(operationName, recordCount));
        }
    }
}