// FIXED VUL-005: Rate limit key uses only the verified remote IP (remoteAddr),
// not the spoofable X-Forwarded-For header.
//
// Even if Nginx/proxy sets X-Forwarded-For, the brute-force key must be
// based on the actual TCP source IP seen by the server — which cannot be spoofed
// without controlling the network path.
//
// If you need to support a reverse proxy, apply the trusted-proxy check
// from VUL-004 fix before accepting X-Forwarded-For.

private static String resolveClientIp(HttpServletRequest req) {
    // FIXED: always use the actual TCP connection IP for rate limiting
    // X-Forwarded-For is NOT used here because it is client-controlled
    return req.getRemoteAddr();
}

private static String buildLimiterKey(String email, String ip) {
    return email.trim().toLowerCase() + "|" + ip;
}
