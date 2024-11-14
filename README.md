# ELS Project - Group 7

## A DSL for Data Extraction from Arbitrary Sources

- António Santos - up202008004
- Martim Videira - up202006289
- Ricardo Inácio - up202302742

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
