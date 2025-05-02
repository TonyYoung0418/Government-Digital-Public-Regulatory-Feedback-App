package com.example.myapp.service;

import android.content.Context;
import com.example.myapp.model.RegulationData;
import com.example.myapp.repository.RegulationRepositoryJson;

import java.util.List;

/**
 * Service layer for business operations on regulations.
 * Delegates to XML-backed repository.
 */
public class RegulationServiceXml {
    private final RegulationRepositoryJson repo;

    /**
     * Constructs the service with application context for repository.
     *
     * @param context Android context used by repository
     */
    public RegulationServiceXml(Context context) {
        this.repo = RegulationRepositoryJson.getInstance(context);
    }

    /**
     * Retrieves all regulations.
     *
     * @return list of RegulationData
     */
    public List<RegulationData> getAllRegulations() {
        return repo.getAll();
    }

    /**
     * Retrieves a regulation by its ID.
     *
     * @param regulationId unique identifier
     * @return RegulationData or null if not found
     */
    public RegulationData getRegulationById(int regulationId) {
        return repo.getById(regulationId);
    }
}
