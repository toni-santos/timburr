package pt.up.fe.els2024.semanticModel.runners;

import pt.up.fe.els2024.ir.Options;
import pt.up.fe.els2024.ir.Source;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SourcesRunner extends Runner {
    public SourcesRunner(Options options) {
        super(options);
    }

    public Map<String, String> run(List<Source> sources) {
        Map<String, String> source_maps = new HashMap<>();

        for (Source source : sources) {
            for (String id: source.getIds()) {
                source_maps.put(id, source.getPath());
            }
        }
        return source_maps;
    }
}
