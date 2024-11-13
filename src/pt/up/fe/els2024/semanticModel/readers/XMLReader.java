package pt.up.fe.els2024.semanticModel.readers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

public class XMLReader extends JacksonReader {
    @Override
    protected ObjectMapper getMapper() {
        return new XmlMapper();
    }
}
