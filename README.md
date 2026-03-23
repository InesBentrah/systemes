# Systèmes avancés 2026

# Compilation d'un programme .asm vers .obj
Lancez PennSim avec la commande suivante :
```bash
java -jar PennSim.jar
```

Dans la première case de l'interface, tapez :
```
as lc3/assembleur/[nom du fichier].asm
```

Un fichier ```.obj``` ainsi qu'un ```.sym``` seront ainsi générés dans le dossier ```assembleur```.
Il vous faudra simplement déplacer ces deux fichiers dans le dossier ```binaries```. 

# Compilation et exécution

Installez Verilator :
```bash
sudo apt install -y verilator
```

Vous devez d'abord vous rendre dans le dosser ```lc3``` en tapant 
```bash
cd lc3
```

Pour compiler le programme, vous devez taper :
```bash
sbt compile
```

Enfin, pour exécuter le code :
```bash
sbt run
```

# Auteurs
- JOFFRIN Evan
- EL JAMAI Ali
- BENTRAH Inès
- DE SOUSA Mathéo