package com.example.myapp.repository;

import android.content.Context;
import com.example.myapp.data.DataParser;
import com.example.myapp.factory_observer.DataSourceFactory;
import com.example.myapp.factory_observer.DataSourceFactory.SourceType;
import com.example.myapp.data.RegulationDataParser;
import com.example.myapp.model.RegulationData;

import org.w3c.dom.Element;

import java.util.List;

/**
 * XML-backed repository for RegulationData.
 */
public class RegulationRepositoryXml {
    private static RegulationRepositoryXml instance;
    private final List<RegulationData> cache;

    private RegulationRepositoryXml(Context context, String fileName) {
        DataParser<RegulationData> parser = new DataParser<>() {
            @Override
            public RegulationData parse(Element element) {
                return null;
            }
        };
        this.cache = DataSourceFactory.create(
                SourceType.FILE,
                context.getApplicationContext(),
                fileName,
                parser,
                0
        ).loadData();
    }

    public static synchronized RegulationRepositoryXml getInstance(Context context) {
        if (instance == null) {
            instance = new RegulationRepositoryXml(context, "regulations.xml");
        }
        return instance;
    }

    /**
     * Returns all RegulationData items loaded from XML.
     */
    public List<RegulationData> getAll() {
        return cache;
    }

    /**
     * Finds a RegulationData by its ID.
     */
    public RegulationData getById(int id) {
        for (RegulationData r : cache) {
            if (r.getId() == id) return r;
        }
        return null;
    }
}