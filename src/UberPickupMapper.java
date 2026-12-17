import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * Mapper class for the Uber Pickup Analysis project.
 *
 * Input  key  : LongWritable - byte offset of the line in the file (not used)
 * Input  value: Text         - one line of the CSV file, for example
 *                              "4/1/2014 0:11:00",40.769,-73.9549,"B02512"
 * Output key  : Text         - day of week and hour, for example "2-Tuesday\t00"
 * Output value: IntWritable  - the number 1 (one pickup)
 */
public class UberPickupMapper extends Mapper<LongWritable, Text, Text, IntWritable> {

    // Counters are shown in the job summary after the job finishes
    public enum RecordCounter { VALID_RECORDS, HEADER_LINES, BAD_RECORDS }

    // The date format used in the dataset: month/day/year hour:minute:second
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("M/d/yyyy H:mm:ss");

    // Day names with a number in front so the output is sorted Monday to Sunday
    private static final String[] DAY_NAMES = {
        "1-Monday", "2-Tuesday", "3-Wednesday", "4-Thursday",
        "5-Friday", "6-Saturday", "7-Sunday"
    };

    // These objects are created once and reused for every record (saves memory)
    private static final IntWritable ONE = new IntWritable(1);
    private final Text outputKey = new Text();

    @Override
    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {

        // Step 1: convert the line to a String and remove the quotation marks
        String line = value.toString().replace("\"", "").trim();

        // Step 2: skip empty lines and the header line of each CSV file
        if (line.isEmpty()) {
            return;
        }
        if (line.startsWith("Date/Time")) {
            context.getCounter(RecordCounter.HEADER_LINES).increment(1);
            return;
        }

        // Step 3: split the line into its 4 fields: Date/Time, Lat, Lon, Base
        String[] fields = line.split(",");
        if (fields.length != 4) {
            context.getCounter(RecordCounter.BAD_RECORDS).increment(1);
            return;
        }

        try {
            // Step 4: read the date and time from the first field
            LocalDateTime pickupTime = LocalDateTime.parse(fields[0].trim(), DATE_FORMAT);

            // Step 5: get the day of the week (1 = Monday ... 7 = Sunday) and the hour (0-23)
            String day = DAY_NAMES[pickupTime.getDayOfWeek().getValue() - 1];
            String hour = String.format("%02d", pickupTime.getHour());

            // Step 6: write the output pair, for example ("2-Tuesday\t00", 1)
            outputKey.set(day + "\t" + hour);
            context.write(outputKey, ONE);
            context.getCounter(RecordCounter.VALID_RECORDS).increment(1);

        } catch (DateTimeParseException e) {
            // The date could not be read, so the record is counted as bad and skipped
            context.getCounter(RecordCounter.BAD_RECORDS).increment(1);
        }
    }
}
