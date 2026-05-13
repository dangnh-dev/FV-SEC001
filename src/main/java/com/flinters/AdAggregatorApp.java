package com.flinters;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class AdAggregatorApp {
    public static void main(String[] args) throws Exception {
        String input = arg(args, "--input");
        String output = arg(args, "--output");
        Path outDir = Paths.get(output);
        Files.createDirectories(outDir);

        long startTime = System.nanoTime();
        CsvProcessor processor = new CsvProcessor();
        Map<String, CampaignStats> stats = processor.processCsv(input);

        writeCsv(outDir.resolve("top10_ctr.csv"), top10Ctr(stats));
        writeCsv(outDir.resolve("top10_cpa.csv"), top10Cpa(stats));

        long endTime = (System.nanoTime() - startTime) / 1_000_000;
        System.out.println("Done in " + endTime + " ms, campaigns=" + stats.size());
    }

    private static String arg(String[] args, String key) {
        for (int i = 0; i + 1 < args.length; i++) if (key.equals(args[i])) return args[i + 1];
        throw new IllegalArgumentException("Missing arg: " + key);
    }

    private static List<CampaignStats> top10Ctr(Map<String, CampaignStats> stats) {
        ArrayList<CampaignStats> list = new ArrayList<>(stats.values());
        list.sort(Comparator.comparingDouble(CampaignStats::getCtr).reversed());
        return list.size() > 10 ? list.subList(0, 10) : list;
    }

    private static List<CampaignStats> top10Cpa(Map<String, CampaignStats> stats) {
        PriorityQueue<CampaignStats> heap = new PriorityQueue<>(Comparator.comparingDouble(CampaignStats::getCpa).reversed());
        for (CampaignStats s : stats.values()) {
            if (s.getTotalConversions() == 0) continue;
            if (heap.size() < 10) heap.offer(s);
            else if (s.getCpa() < heap.peek().getCpa()) {
                heap.poll();
                heap.offer(s);
            }
        }
        ArrayList<CampaignStats> list = new ArrayList<>(heap);
        list.sort(Comparator.comparingDouble(CampaignStats::getCpa));
        return list;
    }

    private static void writeCsv(Path path, List<CampaignStats> rows) throws IOException {
        try (var w = Files.newBufferedWriter(path)) {
            w.write("campaign_id,total_impressions,total_clicks,total_spend,total_conversions,CTR,CPA\n");
            for (CampaignStats s : rows) {
                Double cpa = s.getCpa();
                w.write(String.format("%s,%d,%d,%.2f,%d,%.4f,%s%n",
                        s.getCampaignId(), s.getTotalImpressions(), s.getTotalClicks(), s.getTotalSpend(),
                        s.getTotalConversions(), s.getCtr(), cpa == null ? "null" : String.format("%.2f", cpa)));
            }
        }
    }
}
