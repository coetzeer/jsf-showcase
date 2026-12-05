.PHONY: help start stop test start-% stop-% test-% logs-% clean install

# Default target
help:
	@echo "JSF Showcase - Multi-module Maven Project"
	@echo ""
	@echo "Usage: make <target>"
	@echo ""
	@echo "Module targets (replace MODULE with: mojarra, myfaces, bootsfaces, butterfaces, icefaces,"
	@echo "                 bootsfaces-reduced-scope, butterfaces-reduced-scope, icefaces-reduced-scope):"
	@echo "  start-MODULE    Start a specific module (runs in background)"
	@echo "  stop-MODULE     Stop a specific module"
	@echo "  test-MODULE     Run tests for a specific module"
	@echo "  logs-MODULE     Show logs for a specific module"
	@echo ""
	@echo "All-modules targets:"
	@echo "  start           Start all modules"
	@echo "  stop            Stop all modules"
	@echo "  test            Run tests for all modules"
	@echo "  install         Build and install all modules"
	@echo "  clean           Clean all modules"
	@echo ""
	@echo "Ports:"
	@echo "  mojarra                     -> 9090"
	@echo "  myfaces                     -> 9091"
	@echo "  bootsfaces                  -> 9092"
	@echo "  butterfaces                 -> 9093"
	@echo "  icefaces                    -> 9094"
	@echo "  bootsfaces-reduced-scope    -> 9192"
	@echo "  butterfaces-reduced-scope   -> 9193"
	@echo "  icefaces-reduced-scope      -> 9194"

# Module list
MODULES := mojarra myfaces bootsfaces butterfaces icefaces \
           bootsfaces-reduced-scope butterfaces-reduced-scope icefaces-reduced-scope

# Module to port mapping
mojarra_PORT                     := 9090
myfaces_PORT                     := 9091
bootsfaces_PORT                  := 9092
butterfaces_PORT                 := 9093
icefaces_PORT                    := 9094
bootsfaces-reduced-scope_PORT    := 9192
butterfaces-reduced-scope_PORT   := 9193
icefaces-reduced-scope_PORT      := 9194

# PID file directory (absolute path)
PID_DIR := $(CURDIR)/.pids

# Maven command (absolute path)
MVN := $(CURDIR)/mvnw

# =============================================================================
# ALL MODULES TARGETS
# =============================================================================

start: $(addprefix start-,$(MODULES))

stop: $(addprefix stop-,$(MODULES))

test: $(addprefix test-,$(MODULES))

install:
	$(MVN) clean install -Pall-modules -DskipTests

clean:
	$(MVN) clean

# =============================================================================
# PER-MODULE TARGETS
# =============================================================================

# Start a module in background
start-%:
	@mkdir -p $(PID_DIR)
	@if [ -f $(PID_DIR)/$*.pid ] && kill -0 $$(cat $(PID_DIR)/$*.pid) 2>/dev/null; then \
		echo "$* already running (PID: $$(cat $(PID_DIR)/$*.pid))"; \
	else \
		echo "Starting $* on port $($*_PORT)..."; \
		cd jsf-$* && $(MVN) spring-boot:run -Dspring-boot.run.jvmArguments="-Dserver.port=$($*_PORT)" > $(PID_DIR)/$*.log 2>&1 & \
		echo $$! > $(PID_DIR)/$*.pid; \
		echo "$* started (PID: $$!) - logs: $(PID_DIR)/$*.log"; \
	fi

# Stop a module
stop-%:
	@if [ -f $(PID_DIR)/$*.pid ]; then \
		PID=$$(cat $(PID_DIR)/$*.pid); \
		if kill -0 $$PID 2>/dev/null; then \
			echo "Stopping $* (PID: $$PID)..."; \
			kill $$PID; \
			sleep 2; \
			if kill -0 $$PID 2>/dev/null; then \
				echo "Force killing $*..."; \
				kill -9 $$PID; \
			fi; \
			echo "$* stopped"; \
		else \
			echo "$* not running (stale PID file)"; \
		fi; \
		rm -f $(PID_DIR)/$*.pid; \
	else \
		echo "$* not running (no PID file)"; \
	fi

# Run tests for a module
test-%:
	cd jsf-$* && $(MVN) test

# Show logs for a module
logs-%:
	@if [ -f $(PID_DIR)/$*.log ]; then \
		tail -f $(PID_DIR)/$*.log; \
	else \
		echo "No log file found for $*"; \
	fi

# =============================================================================
# UTILITY TARGETS
# =============================================================================

# Check status of all modules
status:
	@echo "Module Status:"
	@echo "=============="
	@for module in $(MODULES); do \
		if [ -f $(PID_DIR)/$$module.pid ] && kill -0 $$(cat $(PID_DIR)/$$module.pid) 2>/dev/null; then \
			echo "$$module: RUNNING (PID: $$(cat $(PID_DIR)/$$module.pid), Port: $$($$module_PORT))"; \
		else \
			echo "$$module: STOPPED"; \
		fi; \
	done

# Show all logs
logs:
	@for module in $(MODULES); do \
		if [ -f $(PID_DIR)/$$module.log ]; then \
			echo "=== $$module ==="; \
			tail -20 $(PID_DIR)/$$module.log; \
			echo ""; \
		fi; \
	done

# Kill all Java processes on module ports (force stop)
kill-all:
	@for module in $(MODULES); do \
		PORT=$$($$module_PORT); \
		PID=$$(lsof -ti:$$PORT 2>/dev/null); \
		if [ -n "$$PID" ]; then \
			echo "Killing process on port $$PORT (PID: $$PID)"; \
			kill -9 $$PID; \
		fi; \
	done
	@rm -f $(PID_DIR)/*.pid

# Open all modules in browser
open:
	@for module in $(MODULES); do \
		PORT=$$($$module_PORT); \
		echo "Opening http://localhost:$$PORT/jsf-$$module"; \
		open "http://localhost:$$PORT/jsf-$$module" 2>/dev/null || xdg-open "http://localhost:$$PORT/jsf-$$module" 2>/dev/null || echo "  (open manually)"; \
	done

# Quick restart (stop + start)
restart: stop start

# Development mode - start with hot reload
dev-%:
	cd jsf-$* && $(MVN) spring-boot:run -Dspring-boot.run.jvmArguments="-Dserver.port=$($*_PORT) -Dspring.devtools.restart.enabled=true"