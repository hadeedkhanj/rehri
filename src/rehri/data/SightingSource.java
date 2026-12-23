package src.rehri.data;

import java.util.List;

import src.rehri.model.Sighting;

public interface SightingSource {
    List<Sighting> load();
}
