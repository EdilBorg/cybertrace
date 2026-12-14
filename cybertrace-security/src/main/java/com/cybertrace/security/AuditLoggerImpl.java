package com.cybertrace.security;

import com.cybertrace.core.domain.SecurityEvent;
import com.cybertrace.core.port.EventPublisher;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Base64;
import java.util.concurrent.locks.ReentrantLock;

public class AuditLoggerImpl implements EventPublisher {
    private final Path logFile;
    private final Mac hmac;
    private byte[] lastHmac = new byte[0];
    private final ReentrantLock lock = new ReentrantLock();

    public AuditLoggerImpl(Path logFile) {
        this.logFile = logFile;
        logFile.getParent().toFile().mkdirs();

        try {
            this.hmac = Mac.getInstance("HmacSHA256");
            // In production, this key should be derived from a secure source
            // For now, using a fixed key (should be configurable)
            this.hmac.init(new SecretKeySpec("cybertrace-audit-hmac-key-32-bytes!!".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to initialize audit logger HMAC", e);
        }
    }

    @Override
    public void publish(SecurityEvent event) {
        String json = toJson(event);
        byte[] hmacBytes;

        lock.lock();
        try {
            String chainInput = (lastHmac.length == 0 ? "" : Base64.getEncoder().encodeToString(lastHmac)) + json;
            hmacBytes = hmac.doFinal(chainInput.getBytes(StandardCharsets.UTF_8));
            lastHmac = hmacBytes;

            String line = json + "|" + Base64.getEncoder().encodeToString(hmacBytes);
            Files.writeString(logFile, line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception e) {
            // Log to stderr but don't throw - audit logging should never break the app
            System.err.println("AUDIT LOG FAILED: " + e.getMessage());
        } finally {
            lock.unlock();
        }
    }

    private String toJson(SecurityEvent event) {
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        appendField(sb, "id", event.id(), true);
        appendField(sb, "type", event.type().name(), false);
        appendField(sb, "timestamp", event.timestamp(), false);
        appendField(sb, "userId", event.userId(), false);
        appendField(sb, "entityId", event.entityId(), false);
        appendField(sb, "entityType", event.entityType(), false);
        appendMap(sb, "metadata", event.metadata(), false);
        sb.append('}');
        return sb.toString();
    }

    private void appendField(StringBuilder sb, String name, Object value, boolean first) {
        if (!first) sb.append(',');
        sb.append('"').append(name).append("\":");
        if (value == null) {
            sb.append("null");
        } else if (value instanceof String) {
            sb.append('"').append(escapeJson((String) value)).append('"');
        } else if (value instanceof Number || value instanceof Boolean) {
            sb.append(value);
        } else {
            sb.append('"').append(escapeJson(value.toString())).append('"');
        }
    }

    private void appendMap(StringBuilder sb, String name, java.util.Map<String, Object> map, boolean first) {
        if (!first) sb.append(',');
        sb.append('"').append(name).append("\":{");
        boolean firstEntry = true;
        if (map != null) {
            for (var entry : map.entrySet()) {
                if (!firstEntry) sb.append(',');
                firstEntry = false;
                sb.append('"').append(escapeJson(entry.getKey())).append("\":");
                Object val = entry.getValue();
                if (val == null) {
                    sb.append("null");
                } else if (val instanceof String) {
                    sb.append('"').append(escapeJson((String) val)).append('"');
                } else if (val instanceof Number || val instanceof Boolean) {
                    sb.append(val);
                } else {
                    sb.append('"').append(escapeJson(val.toString())).append('"');
                }
            }
        }
        sb.append('}');
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}