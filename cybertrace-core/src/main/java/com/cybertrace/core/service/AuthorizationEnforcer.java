package com.cybertrace.core.service;

import com.cybertrace.core.domain.Asset;
import com.cybertrace.core.exception.AuthorizationException;

public interface AuthorizationEnforcer {
    void enforceCanScan(Asset asset, ScanRequest request) throws AuthorizationException;

    record ScanRequest(String targetUrl, boolean activeScan, com.cybertrace.core.domain.ScanScope scope, boolean userAttested) {}
}