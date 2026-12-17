import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.conf.Configured;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.input.TextInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.mapreduce.lib.output.TextOutputFormat;
import org.apache.hadoop.util.Tool;
import org.apache.hadoop.util.ToolRunner;

/**
 * Driver class for the Uber Pickup Analysis project.
 * It configures the MapReduce job and sends it to the Hadoop cluster.
 *
 * How to run:
 *   hadoop jar uberpickup.jar UberPickupDriver <input path> <output path>
 */
public class UberPickupDriver extends Configured implements Tool {

    @Override
    public int run(String[] args) throws Exception {

        // Step 1: check that the user gave the input path and the output path
        if (args.length != 2) {
            System.err.println("Usage: UberPickupDriver <input path> <output path>");
            return -1;
        }

        // Step 2: create the job and give it a name (shown in the Web interface)
        Configuration conf = getConf();
        Job job = Job.getInstance(conf, "Uber Pickup Analysis by Day and Hour");
        job.setJarByClass(UberPickupDriver.class);

        // Step 3: set the Mapper, Combiner and Reducer classes
        job.setMapperClass(UberPickupMapper.class);
        job.setCombinerClass(UberPickupReducer.class);
        job.setReducerClass(UberPickupReducer.class);

        // Step 4: set the data types of the output key and value
        job.setMapOutputKeyClass(Text.class);
        job.setMapOutputValueClass(IntWritable.class);
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(IntWritable.class);

        // Step 5: set the input and output formats (plain text files)
        job.setInputFormatClass(TextInputFormat.class);
        job.setOutputFormatClass(TextOutputFormat.class);

        // Step 6: use one reducer so that all results are in one sorted file
        job.setNumReduceTasks(1);

        // Step 7: set the input and output paths in HDFS
        FileInputFormat.addInputPath(job, new Path(args[0]));
        FileOutputFormat.setOutputPath(job, new Path(args[1]));

        // Step 8: start the job and wait until it finishes
        return job.waitForCompletion(true) ? 0 : 1;
    }

    public static void main(String[] args) throws Exception {
        int exitCode = ToolRunner.run(new Configuration(), new UberPickupDriver(), args);
        System.exit(exitCode);
    }
}
