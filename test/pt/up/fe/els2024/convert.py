import json 
import yaml
import sys
import os

"""
    Utility to convert json files into yaml files
    This utility was created so that tests files in either format could
    be easily converted into the other format

    usage:
        python3 convert.py <sourceDir> <destinyDir>
"""

def convert_name(name,new_extension):
    s = name.split(".")
    if len(s) > 1:
        s = s[:-1]
    s.append(new_extension)
    return ".".join(s)

if __name__ == "__main__":
    print(sys.argv)
    flag = True
    source_dir = sys.argv[1]
    print(convert_name(source_dir,"yaml"))
    destiny_dir = sys.argv[2]
    to_convert = os.listdir(source_dir)

    for file in os.listdir(source_dir):
        with open(f"{source_dir}/{file}") as f:
            j = json.load(f)
        
        with open(f"{destiny_dir}/{convert_name(file,'yaml')}","w") as f:
            f.write(yaml.dump(j))
