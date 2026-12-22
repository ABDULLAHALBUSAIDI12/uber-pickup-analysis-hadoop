# Uber Pickup Demand Analysis with Hadoop MapReduce

Mini project for Programming for Big Data (COMP 20045), Fall 2026.

The program counts Uber pickups in New York City (April to September 2014) for each
day of the week and each hour of the day. The output has 168 lines (7 days x 24 hours).

## Files

| File | Purpose |
|---|---|
| `src/UberPickupMapper.java` | Mapper: reads one CSV line, writes (day + hour, 1) |
| `src/UberPickupReducer.java` | Reducer and Combiner: adds the counts for each key |
| `src/UberPickupDriver.java` | Driver: configures and starts the job |
| `uberpickup.jar` | Compiled program (Hadoop 3.4.1) |
| `streaming/mapper.py` | Python mapper for Hadoop Streaming: reads one CSV line, prints day, hour and 1 |
| `streaming/reducer.py` | Python reducer and combiner for Hadoop Streaming: adds the counts for each key |
| `output/part-r-00000.txt` | Result of the job |
| `download_data.sh` | Downloads the 6 dataset files into `data/` |

## Dataset

FiveThirtyEight. (2015). *Uber TLC FOIL response* [Data set]. GitHub.
https://github.com/fivethirtyeight/uber-tlc-foil-response

6 CSV files, about 200 MB, 4,534,327 records. Columns: `Date/Time, Lat, Lon, Base`.

## How to run (commands guide)

You need Java and Hadoop 3.x. Run all commands inside this folder.

### 1. Start Hadoop and check the services
```bash
start-dfs.sh
start-yarn.sh
jps                 # must show NameNode, DataNode, ResourceManager, NodeManager
hadoop version
```

### 2. Download the dataset
```bash
bash download_data.sh
ls -lh data
```

### 3. Load the data into HDFS
```bash
hdfs dfs -mkdir -p /uberproject/input
hdfs dfs -put data/uber-raw-data-*.csv /uberproject/input
hdfs dfs -ls /uberproject/input
hdfs dfs -du -s -h /uberproject/input
hdfs dfs -count /uberproject/input
hdfs dfs -cat /uberproject/input/uber-raw-data-apr14.csv | head -5
hdfs dfs -tail /uberproject/input/uber-raw-data-sep14.csv
hdfs dfs -stat '%n %b bytes, replication %r, block size %o' /uberproject/input/uber-raw-data-sep14.csv
hdfs fsck /uberproject/input -files -blocks
hdfs dfs -df -h /
```

### 4. Compile and create the JAR
```bash
mkdir -p classes
javac -classpath "$(hadoop classpath)" -d classes src/*.java
jar -cvf uberpickup.jar -C classes .
```

### 5. Run the job
```bash
hadoop jar uberpickup.jar UberPickupDriver /uberproject/input /uberproject/output
```
If the output folder already exists, delete it first:
```bash
hdfs dfs -rm -r /uberproject/output
```

### 6. See the result
```bash
hdfs dfs -ls /uberproject/output
hdfs dfs -cat /uberproject/output/part-r-00000 | head -30
hdfs dfs -get /uberproject/output/part-r-00000 results.txt
wc -l results.txt   # 168
```

### 7. Python version with Hadoop Streaming

The same logic is also written in Python. Copy the data and the scripts into one working directory:
```bash
mkdir -p ~/hadoop_streaming/data
cp ~/Downloads/uber-raw-data-*.csv ~/hadoop_streaming/data/
cp streaming/mapper.py streaming/reducer.py ~/hadoop_streaming/
cd ~/hadoop_streaming
chmod +x mapper.py reducer.py
```

Test the scripts locally before using Hadoop:
```bash
head -5 data/uber-raw-data-apr14.csv | python3 mapper.py
head -2000 data/uber-raw-data-apr14.csv | python3 mapper.py | sort | python3 reducer.py
```

Run the scripts on the cluster with Hadoop Streaming:
```bash
hadoop jar $HADOOP_HOME/share/hadoop/tools/lib/hadoop-streaming-3.4.1.jar \
  -D mapreduce.job.name="Uber Pickup Analysis (Hadoop Streaming, Python)" \
  -D stream.num.map.output.key.fields=2 \
  -D stream.num.reduce.output.key.fields=2 \
  -D mapreduce.job.reduces=1 \
  -files mapper.py,reducer.py \
  -mapper "python3 mapper.py" \
  -combiner "python3 reducer.py" \
  -reducer "python3 reducer.py" \
  -input /uberproject/input \
  -output /uberproject/output_streaming
```

Compare the result with the Java result (the two files are identical):
```bash
hdfs dfs -get /uberproject/output_streaming/part-00000 results_streaming.txt
hdfs dfs -get /uberproject/output/part-r-00000 results_java.txt
diff results_streaming.txt results_java.txt
```

### 8. Web interfaces
- NameNode (HDFS): http://localhost:9870  (Utilities > Browse the file system > /uberproject)
- YARN ResourceManager (jobs): http://localhost:8088

### 9. Stop Hadoop
```bash
stop-yarn.sh
stop-dfs.sh
```

## Expected result

- Map input records: 4,534,333 (4,534,327 valid records + 6 header lines)
- Reduce output records: 168
- Busiest hour: 17:00 (336,190 pickups). Quietest hour: 02:00 (45,865 pickups)
- Busiest day: Thursday (755,145). Quietest day: Sunday (490,180)

Output format: `day <tab> hour <tab> pickups`, for example `4-Thursday	17	56704`.
