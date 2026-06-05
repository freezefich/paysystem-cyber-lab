// FIXED VUL-006: GET /api/admin/payments/{id} now restricted to ADMIN role only.
// MANAGER role can list payments via paginated GET /api/admin/payments
// but cannot directly access individual payments by ID without being ADMIN.
//
// For a stronger fix, add client-scoping: MANAGERs only see payments
// for clients they are explicitly assigned to.

@GetMapping("/{id}")
@PreAuthorize("hasRole('ADMIN')")   // FIXED: was accessible to MANAGER too
public ResponseEntity<PaymentResponse> getPaymentById(
    @PathVariable("id") @Positive Long paymentId
) {
    PaymentResponse payment = paymentManagementService.findById(paymentId);
    return new ResponseEntity<>(payment, HttpStatus.OK);
}

// Alternatively — for full IDOR prevention, verify the requesting user
// has explicit scope over this payment's client:
//
// @GetMapping("/{id}")
// @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
// public ResponseEntity<PaymentResponse> getPaymentById(
//     @PathVariable @Positive Long paymentId,
//     @AuthenticationPrincipal UserDetails userDetails
// ) {
//     PaymentResponse payment = paymentManagementService.findByIdForUser(
//         paymentId, userDetails.getUsername()
//     );
//     return ResponseEntity.ok(payment);
// }
