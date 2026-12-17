import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * Reducer class for the Uber Pickup Analysis project.
 *
 * Input  key  : Text                  - day of week and hour, for example "2-Tuesday\t00"
 * Input  value: Iterable<IntWritable> - list of counts for this key, for example [1, 1, 1, ...]
 * Output key  : Text                  - the same day of week and hour
 * Output value: IntWritable           - total number of pickups for this day and hour
 *
 * The same class is also used as the Combiner, because adding numbers
 * gives the same answer if it is done in parts or all at once.
 */
public class UberPickupReducer extends Reducer<Text, IntWritable, Text, IntWritable> {

    // Reused for every key (saves memory)
    private final IntWritable total = new IntWritable();

    @Override
    protected void reduce(Text key, Iterable<IntWritable> values, Context context)
            throws IOException, InterruptedException {

        // Step 1: add all the values that belong to this key
        int sum = 0;
        for (IntWritable value : values) {
            sum += value.get();
        }

        // Step 2: write the key and the total, for example ("2-Tuesday\t00", 12345)
        total.set(sum);
        context.write(key, total);
    }
}
