package pt.up.fe.els2024;

import com.google.inject.Inject;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.xtext.parser.IParser;
import pt.up.fe.els2024.g7.timburr.timburr.*;
import pt.up.fe.els2024.g7.timburr.TimburrStandaloneSetup;
import pt.up.fe.els2024.g7.timburr.timburr.impl.VariableReferenceImpl;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.tools.*;
import java.io.*;
import java.lang.reflect.*;

public class ExternalDSLParser {

    // helper class to represent parsed entities from Timburr files
    public class ParsedObject {
        List<List<String>> sourceMap;
        LinkedHashMap<String, Object> targetMap;
        LinkedHashMap<String, Object> tableMap;
        LinkedList<LinkedHashMap<String, Object>> actionList;
        LinkedList<ParsedObject> subConfigList;

        public ParsedObject() {
            this.sourceMap = new ArrayList<>();
            this.targetMap = new LinkedHashMap<>();
            this.tableMap = new LinkedHashMap<>();
            this.actionList = new LinkedList<>();
            this.subConfigList = new LinkedList<>();
        }
    }

    @Inject
    private IParser parser;
    ParsedObject parsedObject = new ParsedObject();
    int currentId = 1;

    public ExternalDSLParser() {
        var injector = new TimburrStandaloneSetup().createInjectorAndDoEMFRegistration();
        injector.injectMembers(this);
    }

    public static String processTabs(String input, String code) {
        int fIndex = input.indexOf('f');
        if (fIndex == -1 || fIndex == input.length() - 1) return code;
        char numChar = input.charAt(fIndex + 1);
        int numTabs;
        try {
            numTabs = Character.getNumericValue(numChar);
        } catch (IllegalArgumentException e) {
            return code;
        }
        String tabs = "\t".repeat(numTabs);
        return tabs + code;
    }

    public static void main(String[] args) {

        // var timburr_file = "example.tbr";
        var timburr_file = "assignement.tbr";
        var code = new ExternalDSLParser().parse(timburr_file);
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

        var treeIterator = resource.getContents();
        for(var element : treeIterator) {
            visit(element, parsedObject);
        }
        return generateJavaCode(parsedObject.sourceMap, parsedObject.targetMap, parsedObject.tableMap, parsedObject.actionList, parsedObject.subConfigList, nextConf());
    }

    public String nextConf(){
        return "conf" + (currentId++);
    }

    public void visit(EObject element, ParsedObject parsedRef){

        switch (element) {
            case Domainmodel d -> {
                for (var child : element.eContents()) {
                    visit(child, parsedObject);
                }
            }
            case Source source -> {
                System.out.println("\nFound source: " + source.getName());
                var s = new ArrayList<String>();
                if (!source.getParams().isEmpty()) {
                    for (var param : source.getParams()) {
                        String mapKey = param.getName();
                        s.add(mapKey);

                    }
                    parsedRef.sourceMap.add(s);
                }
                System.out.println("Source Map: " + parsedRef.sourceMap);
            }
            case Target target -> {
                System.out.println("\nFound target: " + target.getName());
                if (!target.getParams().isEmpty()) {
                    for (var param : target.getParams()) {
                        String paramName = param.getName();
                        switch (param.getValues().getFirst()) {
                            case "String":
                                parsedRef.targetMap.put(paramName, param.getValues());
                                break;
                            case "List":
                                String listItems = param.getList().getItems().toString();
                                paramName = String.valueOf(param.getValues());
                                parsedRef.targetMap.put(listItems, paramName); // Key: list, Value: type
                                break;
                            default:
                                System.out.println("Unexpected value type for param: " + paramName);
                                break;
                        }
                    }
                }
                System.out.println("Target Map: " + parsedRef.targetMap);
            }
            case Table table -> {
                System.out.println("\nFound table: " + table.getName());
                LinkedHashMap thisTableMap = new LinkedHashMap();
                if (!table.getParams().isEmpty()) {
                    for (var param : table.getParams()) {
                        String paramName = param.getValues().getFirst();
                        switch (paramName) {
                            case "String":
                                parsedRef.tableMap.put(paramName, param.getValues());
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
                parsedRef.tableMap.put(table.getName(), thisTableMap); // Key: name, Value: Map ( Key: list, Value: type )

                System.out.println("Table Map: " + parsedRef.tableMap);
            }
            case Action action -> {
                System.out.println("\nFound action: " + action.getName());
                LinkedHashMap<String, Object> actionMap = new LinkedHashMap<>();
                actionMap.put("name", action.getName());
                ArrayList<Object> paramsList = new ArrayList<>();

                for (var param : action.getParameters()) {
                    // handle Map parameters
                    if (param.getMap() != null) {
                        System.out.println("\t" + param.getMap().getItems() + ": " + param.getValues().getFirst());
                        List<String> flatMapItems = param.getMap().getItems().stream().toList();
                        StringBuilder mapBuilder = new StringBuilder("Map.of(");

                        for (int i = 0; i < flatMapItems.size(); i += 2) {
                            Object key = flatMapItems.get(i);
                            Object value = flatMapItems.get(i + 1);

                            Function<Object, String> formatObject = (obj) -> {
                                String strValue = obj.toString();
                                if ("true".equalsIgnoreCase(strValue) || "false".equalsIgnoreCase(strValue)) {
                                    return Boolean.toString(Boolean.parseBoolean(strValue));
                                } else {
                                    try {
                                        Integer.parseInt(strValue);
                                        return strValue;
                                    } catch (NumberFormatException e) {
                                        return "\"" + strValue + "\"";
                                    }
                                }
                            };

                            mapBuilder.append(formatObject.apply(key));
                            mapBuilder.append(", ");
                            mapBuilder.append(formatObject.apply(value));

                            if (i + 2 < flatMapItems.size()) {
                                mapBuilder.append(", ");
                            }
                        }

                        mapBuilder.append(")");
                        paramsList.add(mapBuilder);

                    } else if (param.getList() != null) {
                        // handle List parameters
                        System.out.println("\t" + param.getList().getItems() + ": " + param.getValues().getFirst());
                        List<String> listItems = param.getList().getItems();
                        StringBuilder listBuilder = new StringBuilder("List.of(");
                        listItems.forEach(item -> listBuilder.append("\"").append(item).append("\","));
                        // remove trailing comma
                        listBuilder.deleteCharAt(listBuilder.length() - 1);
                        listBuilder.append(")");
                        paramsList.add(listBuilder);
                    } else {
                        // handle simple parameters
                        switch (param.getValues().getFirst()) {
                            case "Bool" -> {
                                boolean boolValue = Boolean.parseBoolean(param.getName());
                                System.out.println("\t" + param.getName() + ": " + param.getValues().getFirst());
                                paramsList.add(boolValue);
                            }
                            case "float" -> {
                                float floatValue = Float.parseFloat(param.getDec());
                                System.out.println("\t" + param.getDec() + ": " + param.getValues().getFirst());
                                paramsList.add(floatValue);
                            }
                            case "int" -> {
                                System.out.println("\t" + param.getName() + ": " + param.getValues().getFirst());
                                paramsList.add(param.getNum());
                            }
                            case null, default -> paramsList.add(param.getName());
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

                parsedRef.actionList.add(actionMap);
            }

            /* SUBCONFIGS */
            case SubConfig sc -> {
                System.out.println("Found subconfig: " + sc);
                ParsedObject new_sc = new ParsedObject();
                for (var el : sc.getElements()) {
                    visit(el, new_sc);
                }
                System.out.println(new_sc);
                parsedRef.subConfigList.add(new_sc);
            }
            case null, default -> System.err.println("Unrecognized element: " + element);
        }
    }

    public String generateJavaCode(
            List<List<String>> sourceMap,
            LinkedHashMap<String, Object> targetMap,
            LinkedHashMap<String, Object> tableMap,
            LinkedList<LinkedHashMap<String, Object>> actionList,
            LinkedList<ParsedObject> subConfigList,
            String conf
    ) {

        System.out.println("\nGenerating Java code...\n");

        StringBuilder code = new StringBuilder();

       code.append(processTabs(conf,"var ")).append(conf).append(" = ConfigBuilder.exportAs(\"json\");\n\n");

        /* SOURCE */
        for (List<String> source : sourceMap) {
            code.append(processTabs(conf,conf)).append(".addSource(");
            for (String s : source) {
                code.append("\"").append(s).append("\",");
            }
            code.deleteCharAt(code.length() - 1);
            code.append(");\n\n");
        }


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
        if (!targetParams.isEmpty())
            code.append(processTabs(conf,conf)+".addTarget(")
                .append(targetParams)
                .append(");\n\n");

        /* TABLES */
        for (String tableName : tableMap.keySet()) {
                code.append(processTabs(conf,conf)+".addTable(\"")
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
                                code.append("\n").append(processTabs(conf, "")).append(processTabs(conf, "")).append(".addColumnToTable(\"")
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

            code.append("\n").append(processTabs(conf,conf)).append(".")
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

            if (!paramList.isEmpty()) {
                paramList.setLength(paramList.length() - 2); // Remove trailing ", "
            }

            code.append(paramList)
                    .append(");\n");
        }

        /* SUBCONFIGS */
        for (ParsedObject sc : subConfigList) {
            var newConf = nextConf();
            code.append("\n").append(processTabs(conf, conf)).append(".subConfig(o -> {\n");
            code.append(generateJavaCode(sc.sourceMap, sc.targetMap, sc.tableMap, sc.actionList, sc.subConfigList, newConf));
            code.append(processTabs(conf,"")).append("\n\t\ttry {\n").append(processTabs(conf,"")).append("\t\t\treturn ").append(newConf).append(".stringify();\n").append("\t\t} catch (IOException e) {\n").append(processTabs(conf,"")).append("\t\t\tthrow new RuntimeException(e);\n").append("\t\t}\n").append("\t});");
        }

        return code.toString();
    }

    public static void executeJavaCode(String code) throws Exception {
        String codePrefix =
                "package pt.up.fe.els2024;\n" +
                "import pt.up.fe.els2024.semanticModel.ConfigBuilder;\n" +
                "import pt.up.fe.els2024.semanticModel.Table;\n" +
                "import pt.up.fe.specs.util.SpecsIo;\n" +
                "import java.io.IOException;\n" +
                "import java.util.List;\n" +
                "import java.util.Map;\n" +
                "import java.util.function.Function;\n" +
                "public class executableConfig {\n" +
                "\npublic static void main(String[] args) throws Exception {\n";

        // conf1 here is static has it is always the root (global) configuration
        String codeSuffix = """
                \tconf1.build("subTest", false);
                \tconf1.run();
                \t}
                }""";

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
