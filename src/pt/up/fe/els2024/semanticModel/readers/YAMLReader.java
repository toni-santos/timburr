package pt.up.fe.els2024.semanticModel.readers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

public class YAMLReader extends JacksonReader {
    @Override
    protected ObjectMapper getMapper() {
        return new ObjectMapper(new YAMLFactory());
    }
}