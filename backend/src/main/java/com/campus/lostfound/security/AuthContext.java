package com.campus.lostfound.security;

import java.util.Set;

public final class AuthContext {
    public record CurrentUser(Long userId, String username, Set<String> roles, Set<String> permissions) {
    }

    private static final ThreadLocal<CurrentUser> HOLDER = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void set(CurrentUser user) {
        HOLDER.set(user);
    }

    public static CurrentUser get() {
        return HOLDER.get();
    }

    public static Long userId() {
        CurrentUser u = HOLDER.get();
        return u == null ? null : u.userId();
    }

    public static boolean hasPermission(String code) {
        CurrentUser u = HOLDER.get();
        return u != null && u.permissions().contains(code);
    }

    public static void clear() {
        HOLDER.remove();
    }
}
