# FV-SEC001 - Ad Performance Aggregator

Java CLI application for aggregating large advertising CSV datasets by `campaign_id` and generating:
- `top10_ctr.csv`
- `top10_cpa.csv`

## Requirements

- Java 17+
- Maven 3.9+ (if using Maven project)
- Input CSV with the following columns:

```csv
campaign_id,date,impressions,clicks,spend,conversions
```

## How it works

The application reads the input file line by line and aggregates metrics per `campaign_id`:

- `total_impressions`
- `total_clicks`
- `total_spend`
- `total_conversions`
- `CTR = total_clicks / total_impressions`
- `CPA = total_spend / total_conversions`

Campaigns with `total_conversions = 0` are excluded from the CPA ranking.

## Performance approach

The implementation is optimized for large files by:

- Reading the CSV sequentially with buffered I/O.
- Avoiding `String.split(...)` and parsing each row with fixed-column offsets.
- Aggregating results in a `HashMap<String, CampaignStats>`.
- Using a `PriorityQueue` to keep only the top 10 CPA results instead of sorting all campaigns.

This keeps memory usage proportional to the number of unique campaigns, not the number of rows.

## Project structure

```text
src/main/java/com/flinters/
├── AdAggregatorApp.java
├── CampaignStats.java
└── CsvProcessor.java
```

## Build

```bash
mvn clean package
```

## Run

```bash
java -jar target/fv-sec-001-ad-aggregator-1.0.jar \
  --input ad_data.csv \
  --output results/
```

## Output files

### `top10_ctr.csv`
Top 10 campaigns with the highest CTR.

### `top10_cpa.csv`
Top 10 campaigns with the lowest CPA, excluding campaigns with zero conversions.

## Libraries used

- Java Standard Library only

## Performance Results (1 GB file)

The application processes the real 1 GB dataset in approximately **6 seconds** on the local test machine.

## Notes

- Invalid or malformed rows are skipped.
- The application is designed to be simple, readable, and efficient for the given challenge.