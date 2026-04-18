import os

HEADER = "/* Copyright (c) 2026 Jayson Rivers (jedidragonsurfer). All Rights Reserved. Licensed under CC BY-NC 4.0. */\n\n"

def add_header_to_file(filepath):
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()
    
    if "Copyright (c) 2026 Jayson Rivers" not in content:
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(HEADER + content)
        print(f"Added header to {filepath}")

def main():
    for root, dirs, files in os.walk('.'):
        for file in files:
            if file.endswith('.kt') or file.endswith('.java'):
                filepath = os.path.join(root, file)
                add_header_to_file(filepath)

if __name__ == "__main__":
    main()
