Here the config is in a js code block so that we can interweave comments in the json.

```js
// referencing must start with "$" (e.g. "$parameters.name.id") and may be escaped else it is treated as a string literal
// some special fields are also available, such as "$table.id" (table identifier), "$table.name" (table file name), "$table.columns" (table columns), "$table.custom" (custom columns), "$file.name" (original file name of that row)
// important to note that tables are built row by row, so referencing a column from another row will not work
let config = {
    "sources": [ // source(s) to be processed
        {
            "path": "", // the path to the file (may be a regex expression) (if regex expression all matches are processed targetting the same table (different rows))
            "extension": "", // the extension of the source (json, yaml, wtv, ...)
            "id": "" // table identifier (used for actions and table referencing)
        }
    ],
    "targets": [ // the path to the result
        {
            "path": "", // the path to the destination
            "extension": "", // the extension of the source (HTML, XML, CSV, ...)
            "id": "" // table identifier saved in the file
        }
    ], 
    "tables": [ // table(s) to be processed
        {
            "id": "", // table identifier defined in the source
            "name": "", // table file name
            "columns": [ // table columns
                {
                    "name": "", // column name
                    "id": "", // (optional) column identifier (used for actions)
                    "value": "", // reference value to be returned (e.g. "$parameters.name.id")
                    "default": "" // (optional) default value replaces missing values
                }
            ],
            "custom": [ // custom columns
                {
                    "name": "", // custom column name
                    "id": "", // (optional) custom column identifier (used for actions)
                    "value": "" // custom column value
                }
            ]
        }
    ],
    // actions are performed after the table is built
    // actions are performed in the order they are defined
    // supported actions: join (joins two tables and adds columns if necessary leaving empty values wherever), custom (allows the user to run a custom function, the current state of the application is passed as an argument "tables")
    "actions": [
        {
            "actor_1": "",
            "actor_2": "", // (optional) if the action is between two actors
            "action": {
                "type": "", // action type (join, custom, ...)
                "value": "" // (optional) action value
            },
            "result": {
                "overwrite": false, // overwrite the original actor_1 value (keeps the same table identifier)
                "table": { // (if overwrite is set to true this is ignored) create a new table with the result
                    "id": "", // table identifier defined in the source
                    "name": "" // table file name
                }
            }
        }
    ],
    "options": {
        "separate_tables": false // separate tables in different files (only works if there are multiple sources)
    }
}
```