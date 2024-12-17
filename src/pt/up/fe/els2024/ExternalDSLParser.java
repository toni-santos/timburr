package pt.up.fe.els2024;

import com.google.errorprone.annotations.Var;
import com.google.inject.Inject;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.xtext.parser.IParser;
import pt.up.fe.els2024.g7.tabledsl.TableDslStandaloneSetup;
import pt.up.fe.els2024.g7.tabledsl.tableDsl.*;
import pt.up.fe.els2024.g7.tabledsl.tableDsl.impl.ExpressionImpl;
import pt.up.fe.els2024.g7.tabledsl.tableDsl.impl.VariableReferenceImpl;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.tools.*;
import java.io.*;
import java.lang.reflect.*;

public class ExternalDSLParser {

    @Inject
    private IParser parser;

    public ExternalDSLParser() {
        // EMF Registration is important,
        // otherwise cross-references (e.g., type.getSuperType()) will always return null
        var injector = new TableDslStandaloneSetup().createInjectorAndDoEMFRegistration();
        injector.injectMembers(this);
    }

    public static void main(String[] args) {

        // File extension is important!
        // If it is not the same as defined in the xtext configuration, it will not find it
        var code = new ExternalDSLParser().parse("example.tabledsl");
        try {
            executeJavaCode(code);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public String parse(String filePath) {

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

        LinkedHashMap<String, String> sourceMap = new LinkedHashMap<>();
        LinkedHashMap<String, Object> targetMap = new LinkedHashMap<>();
        LinkedHashMap<String, Object> tableMap = new LinkedHashMap<>();
        LinkedList<LinkedHashMap<String, Object>> actionList = new LinkedList<>();

        var treeIterator = resource.getAllContents();
        while(treeIterator.hasNext()) {
            var element = treeIterator.next();

            if (element instanceof Source source) {
                System.out.println("\nFound source: " + source.getName());
                if (!source.getParams().isEmpty()) {
                    for (var param : source.getParams()) {
                        String mapKey = param.getName();
                        String  mapValue = param.getValues().toString().replaceAll("[\\[\\]]", "");
                        sourceMap.put(mapKey, mapValue);
                    }
                }
                System.out.println("Source Map: " + sourceMap);
            }

            if (element instanceof Target target) {
                System.out.println("\nFound target: " + target.getName());
                if (!target.getParams().isEmpty()) {
                    for (var param : target.getParams()) {
                        String paramName = param.getName();
                        switch (param.getValues().getFirst()) {
                            case "String":
                                targetMap.put(paramName, param.getValues());
                                break;
                            case "List":
                                String listItems = param.getList().getItems().toString();
                                paramName = String.valueOf(param.getValues());
                                targetMap.put(listItems, paramName); // Key: list, Value: type
                                break;
                            default:
                                System.out.println("Unexpected value type for param: " + paramName);
                                break;
                        }
                    }
                }
                System.out.println("Target Map: " + targetMap);
            }

            if (element instanceof Table table) {
                System.out.println("\nFound table: " + table.getName());
                LinkedHashMap thisTableMap = new LinkedHashMap();
                if (!table.getParams().isEmpty()) {
                    for (var param : table.getParams()) {
                        String paramName = param.getValues().getFirst();
                        switch (paramName) {
                            case "String":
                                tableMap.put(paramName, param.getValues());
                                break;
                            case "Column":
                                String listItems = param.getList().getItems().toString();
                                thisTableMap.put(listItems, paramName);
                                break;
                            default:
                                System.out.println("Unexpected value type for param: " + paramName);
                                break;
                        }
                    }
                }
                tableMap.put(table.getName(), thisTableMap); // Key: name, Value: Map ( Key: list, Value: type )
                System.out.println("Table Map: " + tableMap);
            }


//            if (element instanceof Action action) {
//                System.out.println("\nFound action: " + action.getName());
//                for (var param : action.getParameters()) {
//                    System.out.println("\tparams: " + param.getName());
//                }
//                System.out.println("-> " + action.getReturnType());
//                System.out.println("\t{");
//                for (var statement : action.getStatements()) {
//                    if (statement instanceof Assignment a) {
//                        if(a.getType() != null) System.out.println("\n\t\tA-type: " + a.getType());
//                        else System.out.println("\n\t\tA-type: Not specificed");
//                        System.out.println("\t\tA-variables: "+ a.getVariable());
//                        var exp = a.getExpression();
//                        if (exp instanceof ActionAccess){
//                            System.out.println("\t\tA-methods: "+((ActionAccess) exp).getMethod());
//                            System.out.println("\t\tA-caller: "+((ActionAccess) exp).getTable());
//                            var args = ((ActionAccess) exp).getArguments();
//                            for(var arg : args) {
//                                if (arg instanceof VariableReferenceImpl vr)
//                                    System.out.println("\t\tA-arg: " + vr.getName());
//                                else System.out.println("\t\tA-arg: undefined argument");
//                            }
//                        }
//
//                    }
//                    // TODO: Will this be used?
//                    //if (statement instanceof FunctionCall fc) {
//                    //    System.out.println("\tFC: " + fc.getName() +"("+ fc.getArguments() +")");
//                    //}
//                    if (statement instanceof ReturnStatement rs) {
//                        if (rs.getExpression() instanceof VariableReferenceImpl vr)
//                            System.out.println("\t\tA-return: " + vr.getName());
//                        else System.out.println("\t\tA-return: undefined variable");
//                    }
//                }
//                System.out.println("\t}");
//            }

            if (element instanceof Action action) {
                System.out.println("\nFound action: " + action.getName());
                LinkedHashMap<String, Object> actionMap = new LinkedHashMap<>();
                actionMap.put("name", action.getName());
                ArrayList<Object> paramsList = new ArrayList<>();

                for (var param : action.getParameters()) {
                    // handle Map parameters
                    if (param.getMap() != null) {
                        System.out.println("\t" + param.getMap().getItems() +": "+param.getValues().getFirst());
                        List<String> flatMapItems = param.getMap().getItems().stream().toList();
                        StringBuilder mapBuilder = new StringBuilder("Map.of(");

                        for (int i = 0; i < flatMapItems.size(); i += 2) {
                            Object key = flatMapItems.get(i);
                            Object value = flatMapItems.get(i + 1);

                            if ("true".equalsIgnoreCase(key.toString()) || "false".equalsIgnoreCase(key.toString())) {
                                mapBuilder.append(Boolean.parseBoolean(key.toString()));
                            } else {
                                mapBuilder.append("\"").append(key).append("\"");
                            }

                            mapBuilder.append(", ");

                            if ("true".equalsIgnoreCase(value.toString()) || "false".equalsIgnoreCase(value.toString())) {
                                mapBuilder.append(Boolean.parseBoolean(value.toString()));
                            } else {
                                mapBuilder.append("\"").append(value).append("\"");
                            }

                            if (i + 2 < flatMapItems.size()) {
                                mapBuilder.append(", ");
                            }
                        }

                        mapBuilder.append(")");
                        paramsList.add(mapBuilder);

                    } else if (param.getList() != null) {
                        // handle List parameters
                        System.out.println("LIST: " + param.getList().getItems());
                        List<String> listItems = param.getList().getItems();
                        StringBuilder listBuilder = new StringBuilder("List.of(");
                        for (var item : listItems) {
                                listBuilder.append("\"").append(item).append("\",");


                        }
                        // remove trailing comma
                        listBuilder.deleteCharAt(listBuilder.length() - 1);
                        listBuilder.append(")");
                        paramsList.add(listBuilder);

                    } else {
                        // handle simple parameters
                        System.out.println("\t" + param.getName() + ": " + param.getValues().getFirst());

                        if ("Bool".equals(param.getValues().getFirst())) {
                            boolean boolValue = Boolean.parseBoolean(param.getName());
                            paramsList.add(boolValue);
                        } else {
                            paramsList.add(param.getName());
                        }
                    }
                }
                actionMap.put("params", paramsList);

                String returnType = action.getReturnType();
                actionMap.put("returnType", returnType);
                System.out.println("-> " + returnType);

                System.out.println("\t{");
                List<Map<String, Object>> statementList = new ArrayList<>();

                for (var statement : action.getStatements()) {
                    Map<String, Object> statementMap = new LinkedHashMap<>();

                    if (statement instanceof Assignment a) {
                        if (a.getType() != null) {
                            statementMap.put("type", a.getType());
                            System.out.println("\n\t\tA-type: " + a.getType());
                        } else {
                            statementMap.put("type", "Not specified");
                            System.out.println("\n\t\tA-type: Not specified");
                        }

                        statementMap.put("variable", a.getVariable());
                        System.out.println("\t\tA-variables: " + a.getVariable());

                        var exp = a.getExpression();
                        if (exp instanceof ActionAccess) {
                            List<String> methods = ((ActionAccess) exp).getMethod();
                            statementMap.put("methods", methods);
                            System.out.println("\t\tA-methods: " + methods);

                            String caller = ((ActionAccess) exp).getTable();
                            statementMap.put("caller", caller);
                            System.out.println("\t\tA-caller: " + caller);

                            List<String> arguments = new ArrayList<>();
                            var args = ((ActionAccess) exp).getArguments();
                            for (var arg : args) {
                                if (arg instanceof VariableReferenceImpl vr) {
                                    arguments.add(vr.getName());
                                    System.out.println("\t\tA-arg: " + vr.getName());
                                } else {
                                    arguments.add("undefined argument");
                                    System.out.println("\t\tA-arg: undefined argument");
                                }
                            }
                            statementMap.put("arguments", arguments);
                        }
                    }

                    if (statement instanceof ReturnStatement rs) {
                        String returnValue = "undefined variable";
                        if (rs.getExpression() instanceof VariableReferenceImpl vr) {
                            returnValue = vr.getName();
                        }
                        statementMap.put("return", returnValue);
                        System.out.println("\t\tA-return: " + returnValue);
                    }

                    statementList.add(statementMap);
                }

                actionMap.put("statements", statementList);
                System.out.println("\t}");

                actionList.add(actionMap);
            }

        }
        return generateJavaCode(sourceMap, targetMap, tableMap, actionList);
        //return String.valueOf("Done.");
    }

    public String generateJavaCode(
            LinkedHashMap<String, String> sourceMap,
            LinkedHashMap<String, Object> targetMap,
            LinkedHashMap<String, Object> tableMap,
            LinkedList<LinkedHashMap<String, Object>> actionList
    ) {

        System.out.println("\nGenerating Java code...\n");

        StringBuilder code = new StringBuilder();

        code.append("var conf = ConfigBuilder.exportAs(\"json\");\n\n");

        /* SOURCE */
        StringBuilder sources = new StringBuilder();
        for (String sourceKey : sourceMap.keySet()) {
            if (!sources.isEmpty()) sources.append(", ");
            sources.append("\"").append(sourceKey).append("\"");
        }

        code.append("conf.addSource(")
                .append(sources)
                .append(");\n\n");

        /* TARGET */
        StringBuilder targetParams = new StringBuilder();
        for (String targetKey : targetMap.keySet()) {
            if (!targetParams.isEmpty()) targetParams.append(", ");
            if (targetKey.startsWith("[") && targetKey.endsWith("]")) {
                targetKey = targetKey.substring(1, targetKey.length() - 1);
                targetParams.append("List.of(")
                        .append("\"")
                        .append(targetKey.replace(", ", "\",\""))
                        .append("\"")
                        .append(")");
            } else {
                targetParams.append("\"").append(targetKey).append("\"");
            }
        }
        code.append("conf.addTarget(")
                .append(targetParams)
                .append(");\n\n");

        /* TABLES */
            for (String tableName : tableMap.keySet()) {
                code.append("conf.addTable(\"")
                        .append(tableName)
                        .append("\")");

                Map<String, String> columns = (Map<String, String>) tableMap.get(tableName);
                if (columns != null && !columns.isEmpty()) {
                    for (Map.Entry<String, String> column : columns.entrySet()) {
                        String columnName = column.getKey();
                        String columnType = column.getValue();

                        if ("Column".equals(columnType)) {
                            StringBuilder columnParameters = new StringBuilder();

                            if (columnName.startsWith("[") && columnName.endsWith("]")) {
                                String[] listItems = columnName.substring(1, columnName.length() - 1).split(",\\s*");
                                for (String item : listItems) {
                                    if (!columnParameters.isEmpty()) columnParameters.append(", ");
                                    columnParameters.append("\"").append(item).append("\"");
                                }
                            } else {
                                if (!columnParameters.isEmpty()) columnParameters.append(", ");
                                columnParameters.append("\"").append(columnName).append("\"");
                            }

                            if (!columnParameters.isEmpty()) {
                                code.append("\n\t.addColumnToTable(\"")
                                        .append(tableName)
                                        .append("\", ")
                                        .append(columnParameters)
                                        .append(", \"\")");
                            }
                        }
                    }
                }
        code.append(";\n");
        }

        /* ACTIONS */
        for (LinkedHashMap<String, Object> action : actionList) {
            String actionName = (String) action.get("name");
            List<Object> params = (List<Object>) action.get("params");

            code.append("\nconf.")
                    .append(actionName)
                    .append("(");

            StringBuilder paramList = new StringBuilder();
            for (Object param : params) {
                if (param instanceof String) {
                    paramList.append("\"").append(param).append("\"");
                } else {
                    paramList.append(param);
                }
                paramList.append(", ");
            }

            if (paramList.length() > 0) {
                paramList.setLength(paramList.length() - 2); // Remove trailing ", "
            }

            code.append(paramList)
                    .append(");\n");
        }

        code.append("conf.build(\"conf\", true);\n" + "conf.run();\n");
        System.out.println(code);
        return code.toString();
    }

    public static void executeJavaCode(String code) throws Exception {
        String codePrefix =
                "package pt.up.fe.els2024;\n\n" +
                        "import pt.up.fe.els2024.semanticModel.ConfigBuilder;\n" +
                        "import pt.up.fe.els2024.semanticModel.Table;\n" +
                        "import pt.up.fe.specs.util.SpecsIo;\n\n" +
                        "import java.io.IOException;\n" +
                        "import java.util.List;\n" +
                        "import java.util.Map;\n" +
                        "import java.util.function.Function;\n\n" +
                        "public class executableConfig {\n\n" +
                        "    static Function<String, Function<String, String>> fileContentDir = (dir) -> (path) -> SpecsIo.getResource(dir + path);\n" +
                        "    static String directory = \"resources/source_files/\";\n" +
                        "    static Function<String, String> fromSources = fileContentDir.apply(directory);\n\n" +
                        "    public static void main(String[] args) throws Exception {\n";

        String codeSuffix = "\n    }\n}";

        code = codePrefix + code + codeSuffix;

        String fileName = "src/pt/up/fe/els2024/executableConfig.java";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write(code);
        }

        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        int compileResult = compiler.run(null, null, null, fileName);
        if (compileResult != 0) {
            throw new RuntimeException("Compilation failed");
        }

        String className = "pt.up.fe.els2024.executableConfig";
        URL[] classLoaderUrls = new URL[]{new File("src").toURI().toURL()};
        URLClassLoader classLoader = new URLClassLoader(classLoaderUrls);

        Class<?> cls = Class.forName(className, true, classLoader);

        Method method = cls.getMethod("main", String[].class);
        method.invoke(null, (Object) new String[]{});

        new File(fileName).delete();
        new File("src/pt/up/fe/els2024/executableConfig.class").delete();
    }
}
