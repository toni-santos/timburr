package pt.up.fe.els2024;

import com.google.inject.Inject;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.xtext.parser.IParser;
import pt.up.fe.els2024.g7.tabledsl.TableDslStandaloneSetup;
import pt.up.fe.els2024.g7.tabledsl.tableDsl.Type;

import java.io.IOException;
import java.util.Collections;
import java.util.stream.Collectors;

public class DomainModelTester {

    @Inject
    private IParser parser;

    public DomainModelTester() {
        // EMF Registration is important,
        // otherwise cross-references (e.g., type.getSuperType()) will always return null
        var injector = new TableDslStandaloneSetup().createInjectorAndDoEMFRegistration();
        injector.injectMembers(this);
    }

    public static void main(String[] args) {

        // File extension is important!
        // If it is not the same as defined in the xtext configuration, it will not find it
        new DomainModelTester().parse("example.tabledsl");
    }


    public void parse(String filePath) {

        ResourceSet resourceSet = new ResourceSetImpl();
        Resource resource = resourceSet.createResource(URI.createFileURI(filePath));
        try {
            resource.load(Collections.emptyMap());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        var errors = resource.getErrors();
        if (!errors.isEmpty()) {
            var message = "There were errors:\n" + errors.stream()
                    .map(Object::toString)
                    .collect(Collectors.joining("\n- ", "- ", "\n"));
            throw new RuntimeException(message);
        }

        var treeIterator = resource.getAllContents();

        while(treeIterator.hasNext()) {
            var element = treeIterator.next();

            // Find Entity instances
            if (element instanceof Type type) {
                System.out.println("Found Entity: " + type.getName());

//                var superType = type.getSuperType();
//
//                // If superType is present in the Entity (i.e., Entity has 'extends').
//                // automatically returns a reference to the corresponding node,
//                // instead of just the name of the superType.
//                // This happens because superType was defined in the Xtext DSL as superType=[Entity],
//                // the [] creates cross-references.
//                if(superType != null) {
//                    System.out.println("Entity extends " + type.getSuperType().getName());
//                }

            }
        }

    }

}
