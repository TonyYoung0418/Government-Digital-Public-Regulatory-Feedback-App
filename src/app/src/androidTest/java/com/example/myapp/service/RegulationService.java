package com.example.myapp.service;

import android.content.Context;
import android.util.Log;

import com.example.myapp.model.RegulationData;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Test-only stub that completely overrides the production RegulationService in
 * instrumentation tests.  It uses a shared static in-memory store so that any
 * RegulationService instance sees the same data, and it never initializes Firestore.
 */
public class RegulationService {

    private static final List<RegulationData> STORE = new ArrayList<>();
    private static boolean throwOnGetAll = false;

    /**
     * Matches the production constructor signature.
     * No backend initialization occurs here.
     *
     * @param ctx any Context (ignored)
     */
    public RegulationService(Context ctx) {
        // no-op
    }

    // --- Test utilities ---

    /**
     * Clear all regulations from the in-memory store.
     * Call this in your @Before() to reset state.
     */
    public static void clearAll() {
        STORE.clear();
    }

    public static void setThrowOnGetAll(boolean flag) {
        throwOnGetAll = flag;
    }

    /**
     * Replace the in-memory store with the given list of regulations.
     * Call this in your @Before() to seed test data.
     *
     * @param regs list of RegulationData to use in tests
     */
    public static void setAll(List<RegulationData> regs) {
        clearAll();
        if (regs != null) {
            STORE.addAll(regs);
        }
    }

    // --- Production‐facing API (stubbed) ---

    /**
     * Return a copy of all regulations in the in-memory store.
     *
     * @return all RegulationData
     */
    public List<RegulationData> getAllRegulations() {
        if (throwOnGetAll) {
            throw new RuntimeException("Simulated error");
        }
        return new ArrayList<>(STORE);
    }

    /**
     * Lookup a single regulation by its ID.
     *
     * @param id the regulation ID to find
     * @return the matching RegulationData, or null if not found
     */
    public RegulationData getRegulationById(int id) {
        for (RegulationData r : STORE) {
            if (r.getId() == id) {
                return r;
            }
        }
        return null;
    }

    /**
     * Return only those regulations whose categoryID is in the given set.
     * If the set is null or empty, returns all regulations.
     *
     * @param cats set of category IDs to include
     * @return filtered list of RegulationData
     */
    public List<RegulationData> getRegulationsByCategories(Set<Integer> cats) {
        if (cats == null || cats.isEmpty()) {
            return getAllRegulations();
        }
        List<RegulationData> out = new ArrayList<>();
        for (RegulationData r : STORE) {
            if (cats.contains(r.getCategoryID())) {
                out.add(r);
            }
        }
        return out;
    }

    /**
     * Search regulations by category set and name or ID substring.
     *
     * @param cats set of category IDs to include (null or empty means all)
     * @param q    query string to match against regulationName or ID
     * @return list of matching RegulationData
     */
    public List<RegulationData> searchRegulations(Set<Integer> cats, String q) {
        String lower = (q == null ? "" : q).toLowerCase();
        List<RegulationData> out = new ArrayList<>();
        for (RegulationData r : getRegulationsByCategories(cats)) {
            if (r.getRegulationName().toLowerCase().contains(lower)
                    || String.valueOf(r.getId()).contains(lower)) {
                out.add(r);
            }
        }
        return out;
    }

    public void addRegulation(RegulationData reg) {
        STORE.add(reg);
        // Shared in-memory data across all stub instances
        String TAG = "RegulationService";
        Log.d(TAG, "Regulation added successfully");
    }
}
