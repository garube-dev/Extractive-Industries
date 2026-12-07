package com.garube.extractiveindustries.materials.part;

import java.util.Arrays;
import java.util.List;

public interface PartKeyProvider {
    PartKey key();

    static List<PartKey> of(PartKeyProvider... providers) {
        return Arrays.stream(providers).map(PartKeyProvider::key).toList();
    }
}
