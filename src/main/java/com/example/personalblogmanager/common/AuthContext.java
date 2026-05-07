package com.example.personalblogmanager.common;

public final class AuthContext {

    private static final ThreadLocal<UserSession> SESSION_HOLDER = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void setSession(UserSession userSession) {
        SESSION_HOLDER.set(userSession);
    }

    public static UserSession getSession() {
        return SESSION_HOLDER.get();
    }

    public static Integer requireUserId() {
        UserSession session = getSession();
        if (session == null) {
            throw new ApiException("请先登录后再操作");
        }
        return session.getUserId();
    }

    public static boolean isAdmin() {
        UserSession session = getSession();
        return session != null && "ADMIN".equalsIgnoreCase(session.getRole());
    }

    public static void requireAdmin() {
        requireUserId();
        if (!isAdmin()) {
            throw new ApiException("仅管理员可执行该操作");
        }
    }

    public static void clear() {
        SESSION_HOLDER.remove();
    }
}
