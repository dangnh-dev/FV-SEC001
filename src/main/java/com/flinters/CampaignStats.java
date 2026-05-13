package com.flinters;

public class CampaignStats {
    private final String campaignId;
    private long totalImpressions;
    private long totalClicks;
    private double totalSpend;
    private long totalConversions;

    public CampaignStats(String campaignId) {
        this.campaignId = campaignId;
    }

    public void aggregate(long impressions, long clicks, double spend, long conversions) {
        totalImpressions += impressions;
        totalClicks += clicks;
        totalSpend += spend;
        totalConversions += conversions;
    }

    public double getCtr() {
        return totalImpressions == 0 ? 0.0 : (double) totalClicks / totalImpressions;
    }

    public Double getCpa() {
        return totalConversions == 0 ? null : totalSpend / totalConversions;
    }

    public String getCampaignId() { return campaignId; }
    public long getTotalImpressions() { return totalImpressions; }
    public long getTotalClicks() { return totalClicks; }
    public double getTotalSpend() { return totalSpend; }
    public long getTotalConversions() { return totalConversions; }
}
