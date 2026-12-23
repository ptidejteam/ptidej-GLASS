package glass.padl.experiments;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.Properties;

/**
 * Reads the paths of the projects to analyse from the file glass.properties,
 * which must be in the working directory (see glass.properties.example).
 */
public class ProjectPaths {

	private static final String FILE_NAME = "glass.properties";

	public static String get(String key) throws IOException {
		Properties properties = new Properties();
		try (Reader reader = new FileReader(FILE_NAME)) {
			properties.load(reader);
		}

		String path = properties.getProperty(key);
		if (path == null) {
			throw new IllegalArgumentException("No path for '" + key + "' in " + FILE_NAME);
		}
		return path;
	}
}
