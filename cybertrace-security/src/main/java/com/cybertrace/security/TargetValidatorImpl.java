package com.cybertrace.security;

import com.cybertrace.core.service.TargetValidator;
import com.cybertrace.core.exception.ValidationException;

import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

public class TargetValidatorImpl implements TargetValidator {
    private static final Set<String> BLOCKED_IPV4_RANGES = Set.of(
        "127.0.0.0/8", "10.0.0.0/8", "172.16.0.0/12", "192.168.0.0/16",
        "169.254.0.0/16", "0.0.0.0/8", "224.0.0.0/4", "240.0.0.0/4"
    );

    private static final Set<String> BLOCKED_IPV6_RANGES = Set.of(
        "::1/128", "fe80::/10", "::/128", "::ffff:0:0/96", "100::/64"
    );

    private static final Pattern IPV4_PATTERN = Pattern.compile(
        "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
    );

    private static final Pattern HOSTNAME_PATTERN = Pattern.compile(
        "^([a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,}$"
    );

    private final ConcurrentHashMap<String, DnsCacheEntry> dnsCache = new ConcurrentHashMap<>();
    private static final long DNS_TTL_MS = TimeUnit.SECONDS.toMillis(60);

    @Override
    public TargetValidator.ValidationResult validate(String url) {
        if (url == null || url.isBlank()) {
            return new TargetValidator.ValidationResult(false, "INVALID_URL", "URL cannot be empty");
        }

        String trimmed = url.strip();

        // 1. Parse URL
        URI uri;
        try {
            uri = new URI(trimmed);
        } catch (URISyntaxException e) {
            return new TargetValidator.ValidationResult(false, "INVALID_URL", "Invalid URL syntax: " + e.getMessage());
        }

        // 2. Scheme must be HTTPS
        if (!"https".equalsIgnoreCase(uri.getScheme())) {
            return new TargetValidator.ValidationResult(false, "INSECURE_SCHEME", "Only HTTPS scheme is allowed");
        }

        String host = uri.getHost();
        if (host == null || host.isBlank()) {
            return new TargetValidator.ValidationResult(false, "INVALID_URL", "Host is required");
        }

        // 3. Check for localhost
        if (isLocalhost(host)) {
            return new TargetValidator.ValidationResult(false, "LOCALHOST_BLOCKED", "Localhost addresses are not allowed");
        }

        // 4. Resolve DNS and validate IP
        try {
            List<InetAddress> addresses = resolveWithCache(host);
            for (InetAddress addr : addresses) {
                if (isBlockedIp(addr)) {
                    return new TargetValidator.ValidationResult(false, getBlockedCode(addr), host + " resolves to blocked IP: " + addr.getHostAddress());
                }
            }
        } catch (Exception e) {
            return new TargetValidator.ValidationResult(false, "DNS_UNRESOLVABLE", "Failed to resolve host: " + e.getMessage());
        }

        // 5. Validate port if specified
        if (uri.getPort() != -1 && (uri.getPort() < 1 || uri.getPort() > 65535)) {
            return new TargetValidator.ValidationResult(false, "INVALID_PORT", "Invalid port number");
        }

        return new TargetValidator.ValidationResult(true, null, null);
    }

    private boolean isLocalhost(String host) {
        String lower = host.toLowerCase();
        return lower.equals("localhost") || lower.equals("localhost.localdomain") ||
               lower.equals("127.0.0.1") || lower.equals("::1") ||
               lower.startsWith("127.");
    }

    private List<InetAddress> resolveWithCache(String host) throws Exception {
        DnsCacheEntry cached = dnsCache.get(host);
        if (cached != null && !cached.isExpired()) {
            return cached.addresses();
        }

        InetAddress[] addresses = InetAddress.getAllByName(host);
        List<InetAddress> addrList = Arrays.asList(addresses);
        dnsCache.put(host, new DnsCacheEntry(addrList, System.currentTimeMillis() + DNS_TTL_MS));
        return addrList;
    }

    private boolean isBlockedIp(InetAddress addr) {
        String hostAddress = addr.getHostAddress();
        if (addr instanceof java.net.Inet4Address) {
            return BLOCKED_IPV4_RANGES.stream().anyMatch(range -> ipInRange(hostAddress, range));
        } else if (addr instanceof java.net.Inet6Address) {
            return BLOCKED_IPV6_RANGES.stream().anyMatch(range -> ipInRange(hostAddress, range));
        }
        return false;
    }

    private String getBlockedCode(InetAddress addr) {
        if (addr instanceof java.net.Inet4Address) {
            String hostAddress = addr.getHostAddress();
            if (hostAddress.startsWith("127.")) return "LOCALHOST_BLOCKED";
            if (hostAddress.startsWith("10.") || hostAddress.startsWith("172.16.") || hostAddress.startsWith("172.17.") ||
                hostAddress.startsWith("172.18.") || hostAddress.startsWith("172.19.") || hostAddress.startsWith("172.20.") ||
                hostAddress.startsWith("172.21.") || hostAddress.startsWith("172.22.") || hostAddress.startsWith("172.23.") ||
                hostAddress.startsWith("172.24.") || hostAddress.startsWith("172.25.") || hostAddress.startsWith("172.26.") ||
                hostAddress.startsWith("172.27.") || hostAddress.startsWith("172.28.") || hostAddress.startsWith("172.29.") ||
                hostAddress.startsWith("172.30.") || hostAddress.startsWith("172.31.") || hostAddress.startsWith("192.168."))
                return "PRIVATE_IP_BLOCKED";
            if (hostAddress.startsWith("169.254.")) return "LINK_LOCAL_BLOCKED";
            if (hostAddress.startsWith("0.") || hostAddress.startsWith("224.") || hostAddress.startsWith("240."))
                return "RESERVED_IP_BLOCKED";
        }
        return "BLOCKED_IP";
    }

    private boolean ipInRange(String ip, String range) {
        String[] parts = range.split("/");
        String baseIp = parts[0];
        int prefixLength = Integer.parseInt(parts[1]);

        long ipLong = ipToLong(ip);
        long baseLong = ipToLong(baseIp);
        long mask = prefixLength == 0 ? 0 : ~0L << (32 - prefixLength);

        return (ipLong & mask) == (baseLong & mask);
    }

    private long ipToLong(String ip) {
        String[] octets = ip.split("\\.");
        long result = 0;
        for (String octet : octets) {
            result = (result << 8) + Long.parseLong(octet);
        }
        return result;
    }

    private record DnsCacheEntry(List<java.net.InetAddress> addresses, long expiresAt) {
        boolean isExpired() { return System.currentTimeMillis() > expiresAt; }
    }
}