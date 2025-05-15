package com.example.myapp.service;

import android.content.Context;
import com.example.myapp.LocalData;
import com.example.myapp.model.RegulationData;
import com.example.myapp.repository.DaoRepository;
import java.util.*;

/**
 * Service layer for managing RegulationData.
 * Supports category filtering, search, and basic CRUD.
 *
 * Author: Zhihao Li (u7985777)
 */
public class RegulationService {
    private final DaoRepository<RegulationData> repo;

    public RegulationService(Context context) {
        LocalData app = (LocalData) context.getApplicationContext();
        this.repo = app.getRepo("regulations");
    }

    public List<RegulationData> getAllRegulations() {
        return repo.getAllInOrder();
    }

    public RegulationData getRegulationById(int id) {
        for (RegulationData r : repo.getAllInOrder()) {
            if (r.getId() == id) return r;
        }
        return null;
    }

    public List<RegulationData> getRegulationsByCategories(Set<Integer> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) return getAllRegulations();
        List<RegulationData> result = new ArrayList<>();
        for (RegulationData r : repo.getAllInOrder()) {
            if (categoryIds.contains(r.getCategoryID())) result.add(r);
        }
        return result;
    }

    public List<RegulationData> searchRegulations(Set<Integer> categoryIds, String searchQuery) {
        List<RegulationData> result = new ArrayList<>();
        for (RegulationData r : repo.getAllInOrder()) {
            boolean matchesCategory = categoryIds.isEmpty() || categoryIds.contains(r.getCategoryID());
            boolean matchesSearch = searchQuery.isEmpty() ||
                    r.getRegulationName().toLowerCase().contains(searchQuery.toLowerCase()) ||
                    String.valueOf(r.getId()).contains(searchQuery);
            if (matchesCategory && matchesSearch) result.add(r);
        }
        return result;
    }

    public void addRegulation(RegulationData regulation) {
        repo.add(regulation);
    }

    public void updateRegulation(RegulationData regulation) {
        repo.update(regulation);
    }

    public void deleteRegulation(RegulationData regulation) {
        repo.delete(regulation);
    }
}