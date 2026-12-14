package com.example.rbac.security;

import java.util.List;

/**
 * An authorization decision with human-readable reasons. Explainable
 * denials are a feature: auditors, support staff, and the user all
 * deserve better than a bare 403, and the audit log stores these.
 */
public record Decision(boolean allowed, List<String> reasons) {

    public Decision {
        reasons = reasons == null ? List.of() : List.copyOf(reasons);
    }

    public static Decision allow() {
        return new Decision(true, List.of());
    }

    public static Decision deny(List<String> reasons) {
        return new Decision(false, reasons);
    }
}
