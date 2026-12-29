import os

dirs = [
    r"src/main/java/view/paginas_cliente",
    r"src/main/java/view/paginas_oficina"
]

for d in dirs:
    for root, _, files in os.walk(d):
        for file in files:
            if file.endswith(".java"):
                path = os.path.join(root, file)
                with open(path, "r", encoding="utf-8") as f:
                    content = f.read()

                # Check if import view.*; or individual imports are needed
                # Let's add import view.*; right after package declaration if not present
                if "import view.*;" not in content and "import view.EstiloCliente;" not in content:
                    pkg_line = "package " + os.path.basename(root) + ";"
                    # Actually package is view.paginas_cliente or view.paginas_oficina
                    # Let's find package line
                    lines = content.splitlines()
                    new_lines = []
                    imported = False
                    for line in lines:
                        new_lines.append(line)
                        if line.startswith("package "):
                            new_lines.append("")
                            new_lines.append("import view.*;")
                            imported = True
                    if imported:
                        with open(path, "w", encoding="utf-8") as f:
                            f.write("\n".join(new_lines) + "\n")
                        print(f"Added import to {path}")
