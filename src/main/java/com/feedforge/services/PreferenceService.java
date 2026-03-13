package com.feedforge.services;

import com.feedforge.models.PreferencePair;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class PreferenceService {
    private final Map<String, PreferencePair> preferences = new ConcurrentHashMap<>();

    public PreferencePair create(PreferencePair pair) {
        preferences.put(pair.getId(), pair);
        return pair;
    }

    public List<PreferencePair> listAll() {
        return new ArrayList<>(preferences.values());
    }

    public Optional<PreferencePair> getById(String id) {
        return Optional.ofNullable(preferences.get(id));
    }

    public boolean delete(String id) {
        return preferences.remove(id) != null;
    }

    public int batchImport(List<PreferencePair> pairs) {
        int count = 0;
        for (PreferencePair pair : pairs) {
            preferences.put(pair.getId(), pair);
            count++;
        }
        return count;
    }

    public int count() {
        return preferences.size();
    }

    public void clear() {
        preferences.clear();
    }
}
