package pt.up.fe.els2024;

public interface FileLoader {
    default String getFileExtension(String path) {
            int i = path.lastIndexOf('.');

            if (i != -1)
                return path.substring(i+1);

            return "";
    };
}
