package pt.up.fe.els2024;


import org.json.simple.parser.ParseException;

import java.io.IOException;

public class Main {
	
	public static void main(String[] args) throws IOException {
		String configPath = "src/resources/config.yaml";

		// Load config
		Config config = new ConfigLoader(configPath).load();

		// TODO: rest of the logic :P
	}
}