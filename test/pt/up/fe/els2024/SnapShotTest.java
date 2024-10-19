package pt.up.fe.els2024;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;

import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

public class SnapShotTest {

    private final String snapShotDir;

    public SnapShotTest(String dir) throws IOException {
        snapShotDir = dir;
        File f = new File(snapShotDir);
        if (!(f.exists() && f.isDirectory())) {
            Path path = Paths.get(snapShotDir);
            Files.createDirectories(path);
        }
    }

    public String expectedFileName(String fileName) {

        return "expected_" + fileName;
    }

    public String actualFileName(String fileName) {

        return "actual_" + fileName;
    }

    public String getExpectedPath(String methodName) {
        return snapShotDir + "/" + expectedFileName(methodName);

    }

    public String gtActualPath(String methodName) {
        return snapShotDir + "/" + actualFileName(methodName);
    }

    private void writeFile(String contents, String path) throws IOException {
        Files.write(Paths.get(path), contents.getBytes());
    }

    private String readFile(String path) throws IOException {
        return Files.readString(Paths.get(path));
    }

    public void writeExpected(String fileName, String contents) throws IOException {
        var gotPath = gtActualPath(fileName);
        var expectedPath = getExpectedPath(fileName);

        writeFile(contents, gotPath);

        if (Files.notExists(Paths.get(expectedPath))) {
            update(fileName);
        }
    }

    public String getExpected(String methodName) throws IOException {
        return readFile(getExpectedPath(methodName));
    }

    public String getActual(String methodName) throws IOException {
        return readFile(gtActualPath(methodName));

    }

    public boolean update(String fileName) throws IOException {
        var actualPath = Paths.get(gtActualPath(fileName));
        System.out.printf("[SNAPSHOT] Updated  Expected File Of: %s\n", fileName);
        if (Files.notExists(actualPath)) {
            return false;
        }
        var expectedPath = Paths.get(getExpectedPath(fileName));
        if (Files.notExists(expectedPath)) {
            Files.createFile(expectedPath);
            expectedPath = Paths.get(getExpectedPath(fileName));

        }
        Files.copy(actualPath, expectedPath, REPLACE_EXISTING);
        return true;
    }

    public void updateAll() throws IOException {
        for (Iterator<Path> it = Files.list(Paths.get(snapShotDir)).iterator(); it.hasNext(); ) {
            var f = it.next();
            if (f.getFileName().toString().startsWith("actual_")) {
                var fileName = f.getFileName().toString().substring("actual_".length());
                update(fileName);
            }

        }
    }

}
