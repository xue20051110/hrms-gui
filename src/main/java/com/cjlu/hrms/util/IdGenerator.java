package com.cjlu.hrms.util;

import java.util.Collection;

/** Generates the next human readable key (D001, E014, EMP014) from the ids already stored. */
public final class IdGenerator {

    private IdGenerator() {
    }

    public static String next(String prefix, Collection<String> existingIds) {
        int max = 0;
        for (String id : existingIds) {
            if (id != null && id.startsWith(prefix)) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(prefix.length())));
                } catch (NumberFormatException ignored) {
                    // Ids that do not follow the generated pattern are simply skipped.
                }
            }
        }
        return String.format("%s%03d", prefix, max + 1);
    }
}