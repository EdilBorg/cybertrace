package com.cybertrace.core.service;

import com.cybertrace.core.domain.ScanScope;

public interface ScopeValidator {
    boolean covers(ScanScope scope, String path);
}