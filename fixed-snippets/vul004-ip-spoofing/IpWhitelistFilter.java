// FIXED VUL-004: IP extraction only trusts X-Forwarded-For
// when the request originates from a known trusted proxy CIDR.
//
// Trusted proxies are configured via ip-filter.trusted-proxies in application.properties.
// If the actual remote address is not a trusted proxy, we use remoteAddr directly.

@Value("${ip-filter.trusted-proxies:}")
private List<String> trustedProxyCidrs;

private String extractClientIp(HttpServletRequest request) {
    String remoteAddr = request.getRemoteAddr();

    if (!isTrustedProxy(remoteAddr)) {
        // Request did not come through a trusted proxy — use the real remote address
        return remoteAddr;
    }

    String forwardedFor = request.getHeader("X-Forwarded-For");
    if (forwardedFor != null && !forwardedFor.isBlank()) {
        return forwardedFor.split(",")[0].trim();
    }

    return remoteAddr;
}

private boolean isTrustedProxy(String remoteAddr) {
    if (trustedProxyCidrs == null || trustedProxyCidrs.isEmpty()) {
        return false;
    }
    return trustedProxyCidrs.stream().anyMatch(cidr -> isInCidr(remoteAddr, cidr));
}

// application.properties addition:
// ip-filter.trusted-proxies=10.0.0.0/8,172.16.0.0/12
