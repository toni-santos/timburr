package pt.up.fe.els2024.semanticModel.readers;

import com.fasterxml.jackson.databind.ObjectMapper;

public class JSONReader extends JacksonReader {
    @Override
    protected ObjectMapper getMapper() {
        return new ObjectMapper();
    }
}
