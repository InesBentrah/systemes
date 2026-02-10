SHELL := /bin/bash

LC3_DIR := lc3
ASM_DIR := $(LC3_DIR)/assembleur
BIN_DIR := $(LC3_DIR)/binaries
PENNSIM_JAR ?= PennSim.jar
PENNSIM_FLAGS ?= -t

ASM_FILES := $(wildcard $(ASM_DIR)/*.asm)
OBJ_TARGETS := $(patsubst $(ASM_DIR)/%.asm,$(BIN_DIR)/%.obj,$(ASM_FILES))

.PHONY: help compile run test asm clean

help:
	@echo "Targets: compile | run | test | asm | clean"
	@echo "Variables: PENNSIM_JAR=/path/PennSim.jar"

compile:
	@cd $(LC3_DIR) && sbt compile

run:
	@cd $(LC3_DIR) && sbt run

test:
	@cd $(LC3_DIR) && sbt test

asm: $(OBJ_TARGETS)

$(BIN_DIR)/%.obj: $(ASM_DIR)/%.asm
	@mkdir -p $(BIN_DIR)
	@if [ ! -f "$(PENNSIM_JAR)" ]; then \
		echo "PennSim.jar introuvable: $(PENNSIM_JAR)"; \
		echo "Définis PENNSIM_JAR=/chemin/PennSim.jar"; \
		exit 1; \
	fi
	@printf "as $(ASM_DIR)/$*.asm\nquit\n" | java -jar "$(PENNSIM_JAR)" $(PENNSIM_FLAGS)
	@if [ -f "$(ASM_DIR)/$*.obj" ]; then mv -f "$(ASM_DIR)/$*.obj" "$(BIN_DIR)/$*.obj"; else echo "Erreur: $*.obj non généré"; exit 1; fi
	@if [ -f "$(ASM_DIR)/$*.sym" ]; then mv -f "$(ASM_DIR)/$*.sym" "$(BIN_DIR)/$*.sym"; fi

clean:
	@rm -rf $(LC3_DIR)/simWorkspace
