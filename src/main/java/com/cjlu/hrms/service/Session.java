package com.cjlu.hrms.service;

import com.cjlu.hrms.model.User;

/** Holds the signed-in user for the lifetime of the window. */
public final class Session {

    private static volatile User currentUser;

    private Session() {
    }

    public static User currentUser() {
        return currentUser;
    }

    public static void signIn(User user) {
        currentUser = user;
    }

    public static void signOut() {
        currentUser = null;
    }

    /** Username written into the audit trail. */
    public static String actor() {
        return currentUser == null ? "system" : currentUser.getUsername();
    }
}