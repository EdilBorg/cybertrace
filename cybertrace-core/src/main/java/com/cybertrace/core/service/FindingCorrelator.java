package com.cybertrace.core.service;

import com.cybertrace.core.domain.Finding;

import java.util.List;
import java.util.Map;

public interface FindingCorrelator {
    Map<String, String> correlate(List<Finding> findings);
}