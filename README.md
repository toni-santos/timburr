# ELS Project - Group 7

## A DSL for Data Extraction from Arbitrary Sources

- António Santos - up202008004
- Martim Videira - up202006289
- Ricardo Inácio - up202302742

___

## Assignment 3

## External DSL - Timburr (.tbr)

```                                                                                                                                                                                                                       
                                                █░░░░░░░░░░░▒███                                          
                                             █░░░░░░░░░░░░░░░░░░░░░▒██                                    
                                         █░▒░░░░░░░░░░░░░░░░░░░░░░░░░░░░░▓█                               
                                       █▒▒▒░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░█                           
                                      █▒▒▒▓░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░▒█                       
                                      █▒▒▒▒░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░▓                     
                                    █░▒▒▒▒░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░▒                   
                                   █░▓▒▒▒▒░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░█                  
                                  ▒▒█▒▒▒▒▒█░░░░░░░░░░░█░░░░░░▓░░░░░░░░░░░░░░░░░░░░░░░░█                   
                                █▒▒▒▒▒▒▒▒▒▒█░░░░░░░░░░░▒░░░░░░░▒▒░░░░░░░░░░░░░░░░░░█                      
                               ▓▒▒▒▒▒▒▒▒▒▒▒▒▒█░░░░░░░░▓██░░░░░░░▒▒▒▓▓░░░░░░░░░▓██                         
                               ▓▒▒█▒░░▒█▒▒▒▒▒▒░░░░░█▓▓█░░█░░░░░░░░░░░░░░█                                 
                  ██████        █░░░░░░░░░▒▒▒▒░░░█▓▓▓▓▓░░░░░░░░░░░░░░░░░█                                 
              █░░░░░░░░▒▒▒▒▒▓█  █░░░░░░░░░░░░░░░█▓▓░▓▓█░░░█░░░░░░░░░░░░░                                  
               █░░░░░░▒▒▒▒▒▒▒▒▒▒█░░░░░░░░░░░░░░▓▓█▓▓▓█░░░░░░░░░░░░░░░░░▓                                  
                █░░░▒▒▒▒▒▒▒▒▒▒▒▒▒▒░░░░░░░░░░░░░▓▓▓▓▓█░░░░▒░█░░░░░░░░░░░█                                  
                  █▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒░░░░░░░░░░░░░▓▓▓█░░░░░▒░░░░░░░░░░▒███                                   
                    █▒▒▒▒▒▒▒▒▒▒▒▒▒▓░░░░░░░░░░░░▒░░░░░░█░░░░░░░░░░░█▓▓▓                                    
                       ██▓▒▒█▒▒▒▒▒▒█▒░░░░░▒░░░░░░░▒░░░░░░░░░░░░░░█░▓▓█                                    
                          █▒▒▒▒▒▒▒▒▒▒█░░░░░█░░░░░░░░░░░░░░░░░░░░▓▒▓▓█                                     
                         █▒▒▒▒▒▒▒▒▒▒▒▒▓▒░░▒░░░░░░░░░░░░░░░░░░░░█▓▓▓█                                      
                         ▓▒▒▒░▒▒▒▒▒▒▒▒▒█▒▒░▒█░▒░░░░░░░░░░▓▓▓▓▓▓▓▓█                                        
                         █░░░░░█▒▒▒▒▒▒▒▒▒▒▒▒▓▒░░░▓▒░░░░░▒▓▓▓▓▓▓▓▓░▓██                                     
                      █░░░░░░░░░▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒█▓▓█▒░░░░░▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓█      ███████▓▓▒▒███             
                    ▓░░░░░░░░░░░█▒▒▒▒▒▒▒░▒▒▒▒▒▒▓▓▓▓█▓▓▓▓▓▓███▓▓▓▓▓▓▓██▓▓▓▓▓▓▓▓▓▓██▓▒▒▒▒▒▒█░░░░░░░░░▒▓██   
                 █░░░░░░░░░░░░░░▒▒▒▒▒▒▒█░░▒▒▒▒▒█▓▓▓▓▓▓▓██████████████▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓░░░░░░░░░░░░▒▒▒▒▓
     █████▓▓▓▓▓█░░░░░░░░░░░░░░░░█▒▒▒▒▒▓░░░░░▒▒▒█▓▓█▓████████████████▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓░▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒█
█▓▓▓▓▓▓▓▓▓▓▓▓█░░░░░░░░░░░░░▓█▓▓▓▓▓▓▓▓█░░░░░░░░░▒███████████████████▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒ 
▓▓▓▓▓▓▓▓▓▓▓█░░░░░░░░▒█████████████▓░░░░░░░░░░░░░░████████████████▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▓ 
█▓▓▓▓▓▓▓▓█░░░░░░░░█████████████░░░░░░░░░░░░░░░░░░░████████████▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓█▓▓▓▓▓█▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒█
█▓▓▓▓▓▓▓▓▓██░░░░░▒████████████░░░░░░░░░░░░░░░░░░░░░▓████████▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▒▒▒▒▒▒▒▒▒▒▒▒▒▒█
 ▓▓█████▓███▓█████████████░▒▒▒█░░░░░░░░░░░░░░░░░░░░░░█▒▓█▓▓▓▓▓▓▓▓▓▓▓▓▓██▓▓████▓▓▓▓▓▓▓▓▓▓▓▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒ 
 █▓▓▓▓▓▓████████████████▒▒▒▒▒▒▒▒▒█░░░░░░░░░░░░░░░░░░░░▒▒▒▒▒▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓█▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒ 
 █▓████████████████████▒▒▒▒▒▒▒▒▒▒▒▒█░░░░░░░░░░░░░░░░░░▒▒▒▒▒▒▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒ 
 ██████████████████████▒▒▒▒▒▒▒▒▒▒▒▒▒▒░░░░░░░░░░░░░░░░▒▒▒▒▒▒▒▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▒▒▒▒▒▒▒▒▒▒▒▒▒░░░█ 
 ██████████████████████▒░░░░░░▓▓▒▒▒▒▒▒░░░░░░░░░░░░░░░░▒▒▒▒█▒█▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓███▒▒▒▒▒▒▒░░░░▒░▒▒▒█ 
  ██▓█████████████████░░░░░░░░░░░░▒▒░░░░░░░░░░░░░░░░░░░▒▒▒▒▒▓               ███████████████████           
                     ▒▒▒▒▒▒░░░░░░░░░░░░░░░░░░░░░░░▒▒▒▒▒▒▒▒▒▒▒                                             
                    █▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▓                                             
                    ▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒                                              
                   █▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▓▓████▓▒▒▒▒▒▒▒▒▒▒▒                                               
                   █▒▒▒▒▒▒▒▒▒▒▒▒▒▒█              █▒▒▒▒▒▒▒█                                                
                    ▓▒▒▒▒▒▒▒▒▒█                 █▒▒▒▒▒▒▒▒▒▒▒█                                             
                     ▒▒▒▒▒▒▒▒▒█                    ██▓▒▒▒▒▒▒▒██                                           
                    ██▓▒▒▒▒▒▒▒▓                                                                           
                  ▓▒▒▒▒▒▒▒██                                                                                                                          
```
### Key Features

1. **Portability**:
  - Based on Java, adhering to the "write once, run anywhere" principle.
  - Ensures cross-platform compatibility and ease of deployment.

2. **Source-to-Source Compilation**:
  - Converts identified elements in the DSL to their internal API counterparts.
  - Allows for efficient execution while maintaining a user-friendly syntax.

3. **Action-based Paradigm**:
  - Focuses on performing actions on tables and returning modified versions.
  - Supports both atomic actions and complex pipelines based on sequences of effects.

4. **Declarative Approach**:
  - Provides a more intuitive way to define and alter tables.
  - Reduces the complexity of data manipulation tasks.

### Syntax and Structure

1. **Config**:
  - Represents an execution scope.
  - Defines the overall structure of the data processing task.

2. **Entities**:
  - Sources: Define where the data comes from.
  - Targets: Specify where the processed data should be saved.
  - Tables: Determine where to apply the actions.

3. **Table Definition**:
  - Simple syntax for defining tables.
  - Example: `Table ass3 (["test", "t", "total.results.static."]:Column)`

### Subconfig Feature

Introduced to handle actions and definitions that must be applied to multiple directories or files:

1. **Purpose**:
  - Allows for sub-execution of a configuration.
  - Enables application of a group of related actions to multiple tables.

2. **Scope**:
  - Returns a single table associated with the global config/scope.
  - Local sources and targets can be defined within the subconfig.

3. **Usage**:
  - Defined using the `subconfig` keyword followed by a block of code.

### New Actions

1. **sort**:
  - Parameters: `Table table, String column, Boolean reverse`
  - Sorts the table based on a specified column.

2. **sum**:
  - Parameters: `Table table, String column`
  - Calculates the sum of values in a specified column.

3. **compute**:
  - Parameters: `Table table, List<String> types`
  - Applies one or more "computable" actions (sum, max, min, average) to the table.

4. **rename**:
  - Parameters: `Table table, List<String> columns, String name, String type`
  - Renames specified columns by appending a suffix/prefix or replacing the name.

5. **topX**:
  - Parameters: `Table table, String column, List<String> keep, Integer amount, Boolean reverse`
  - Retrieves top (or bottom) results based on a column, keeping specified columns.

### Assignment 3 Specific Features

1. **subConfig**:
  - An option that takes in a config and runs on the subfolders of the provided source.
  - Allows for hierarchical processing of data.

2. **sourceBasis**:
  - Specifies the file path of the parent folder for the subconfig.
  - Enables relative path resolution within subconfigs.

#### Restrictions for subConfig:
- Only one source allowed per subconfig.
- The final action must return a table named "final".
- Nested subConfigs are not allowed (no recursiveness).
- Source paths in the subConfig are relative to the subfolder.

### Future Work

- Implementation of user-defined actions to further extend the DSL's capabilities.

___

## Assignment 2

## Semantic Model Enhancements

The project expands the **semantic model** to support:
- **Additional file types**: Input/output support for XML, YAML, JSON, and more.
- **Richer tables**:
  - Inclusion of metadata about columns via a `colInfo` map.
  - Support for nested tables, improving representation of complex data.
  - Enhanced error checking for better reliability.
  - Support for type inference on table values, for operations.

### Actions on Tables

All actions operate on tables and generate new tables. Core actions include:
- **`min/max`**: Computes the minimum/maximum value in a specified column.
- **`join`**: Combines the specified list of tables.
- **`drop`**: Drops the specified column from a table
- **`select`**: Selects specified columns from a table.
- **`filter`**: Filters rows based on class or condition.
- **`at`**: Retrieves a value from a specific row and column.

#### Example Parameters for Actions:
- `min/max`: Includes options like `saveRow` to retain the entire row containing the value.
- `join`: Includes `saveTable` to save the resulting table immediately.
- `drop`: Includes `saveTable` to save the resulting table immediately.

## Internal DSL and API

The project introduces an internal DSL for configuring and executing the semantic model. Key features include:

### API Features
- **Java-based configuration**:
  - Sequential action pipelines for streamlined processing.
  - Modular action chaining, with state preservation for reproducibility.
- **Configuration compatibility**: Supports JSON/YAML for reproducible setups.

### Parameters
- Action parameters are passed as a flexible dictionary (`Map<String, Object>`).
- Configurations can be saved and reused as pipelines or standalone modules.

## Options

To simplify repetitive tasks, **shortcuts (Options)** are provided:
- **`keepFileCol`**: Preserves the "File" column in the output table.
- **`convertFileToFolder`**: Converts "File" column content to folder paths.

## File Readers and Writers

### Readers
- **XML Support**: Added via Jackson's `jackson-databind-xml` package.
- Generic API allows seamless interaction with XML nodes.

### Writers
- **HTML Writer**:
  - Converts tables to valid HTML `<table>` elements.
  - Includes basic JavaScript and CSS for better styling.
- Previous writers (CSV, JSON, etc.) remain compatible with enhanced table structures.

## Usage Example: `Main.java` assignment task:

Transform a folder of report files into a single-row table, which is output as HTML.

1. **`vitis-report.xml`**: Extracts the table under `<Resources>` (within `<AreaEstimates>`).
2. **`decision_tree.yaml`**: Extracts root-level key-value pairs (non-composite) and key-values under the `params` object.
3. **`profiling.json`**: Extracts the function with the highest execution time and its percentage.

The extracted data is concatenated into a table with:
- The folder name of the report files as the first column.
- All extracted data as additional columns.
- Output generated as a styled HTML table.

___

## Assignment 1

### Configuration

For this assignment user input is handled through a configuration file, in which the following elements must be specified:
- **sources**: a list of objects that feature the path (`folder`) to the sources and the id(s) to be associated with the table (`table_id`).
- **targets**: a list featuring the path and extension(s) of the outputs as well as the `table_ids` to be saved.
- **tables**: initial tables to be created from the sources (`id = table_id`).
- **columns**: the columns to be extracted from the source into the table, allows to easily configure the display name and associate an alias, for simple selection.
- **actions**: the list of methods (`Actions`) to be executed, defined by the type and stored in a new table with `resullt_id`.
- **params**: a flexible object that includes the `parameters` necessary to execute the action.
- **options**: application specific settings that the user may want to tinker (currently unused). 
> ! Both `.yaml` and `.json` are acceptable configuration file formats.

### Frontend

In order to keep the project somewhat agnostic to the configuration file:

- **ConfigParsers**: create nodes of each of the configurations objects.
- **NodeGenerators**: take in the nodes and output the node’s semantic model equivalent.
- 
> ! NodeGenerators run at configuration processing time, so tables are still not created, and actions aren’t checked at this time.

### Semantic Model

1. **Table Extraction**: The `Reader` Interface specifies a method that returns a `Table` from a given structured string, based on a specified location within the structure, allowing multi-line tables if the location points to a list.
2. **Definition of Tables**: A `Table` is an object containing data from structured strings, typically extracted into maps where each key-value pair represents a column, and each file corresponds to a map entry.
3. **Methods & Interactions**: The `Table` class includes methods like `Join`, `Union`, `Rename`/`Reorder Columns`, `Column Average`, and adding new columns with `Get` and `Set` functions.

#### Actions (Example of the Average Column Action):

1. **ActionParams**: Provides easy access to action parameters via an interface.
2. **ActionConfigAverageParams**: Specifies parameters for actions, such as the table identifier and column, to compute an average.
3. **ActionConfigAverage**: Defines the specific action to perform by receiving parameters and identifying the action type with a string.
4. **ActionAverage**: Implements the action method using received parameters to perform tasks and return results to the user.
5. **ActionRunner**: Implements actions as interfaces for atomic, chainable tasks, functioning like a pipeline where outputs are directed to users or other actions.

### Exporting

Extraction to CSV Pipeline:
- The `write` method from our `WriterCSV` class receives a `Table` (instance) and a `path` (String);
- We first create an instance of a `FileWriter` on the specified file path;
- Then we check the `columns` of the Table, and if it has the `“File”` column, put it in the first place (`reorderColumns` method);
  - We then use the `formatHeader` method to make sure it adheres to requirements, and add said header (`column names`) to the CSV file;
- Then, for all rows on the `Table` (`getMatrix` method), we add it one by one to the file, escaping special characters (e.g., commas in arrays) that may break the file structure;
- If we have the `“File”` column, we use the `reorderRows` method, to put it first place as well (match header);
- We then save it to the path, using the `FileWriter`.

#### Config to Table Pipeline

- From the set of `sources`, create the `sourceMap`, which contains the identifier and location to get the object to make the `tables`;
  - Also building the list of the column names to build the header;
- From the directory of the `sources`, we use the `createTable` method, to create new tables, adding each file (row) at a time.
  - Each table has an `identifier`, so we can easily select them to add new rows;
  - We iterate through the existing tables, and we add the rows to them if the identifiers match, or create new tables if it was never seen;
  - We can handle cases where  only one file is provided;
  - As requested, by default, the first column is the `“File”` name column;
- The remaining columns get added in the specified order as well;
  - They are, by default, renamed through the specified schema (`_ -> spaces, capitalized`);
- If the user wishes to, the tables can be arbitrarily named;
- We then use the `WriterCSV` to save the table, as previously specified.
