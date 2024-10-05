package pt.up.fe.els2024.frontend;

import pt.up.fe.els2024.semanticModel.Config;

import java.util.List;

public interface ConfigParser {
    Config parse(String path);
    List<ParserError> getErrors();
}
