package com.capstone.jobportal.dto;

import java.util.Map;

public record StatsResponse(long openJobs, long closedJobs, long applicants, Map<String, Long> byStatus) { }
