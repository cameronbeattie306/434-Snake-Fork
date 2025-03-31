JAVAC = javac
JAVA_FILES = com/example/cmpt434project/*.java
MODULE_PATH = javafx-sdk-21.0.2/lib
OUTPUT_DIR = $(JAVA_FILES)

.PHONY: all clean

all: $(OUTPUT_DIR)
	$(JAVAC) --module-path $(MODULE_PATH) --add-modules ALL-MODULE-PATH -d $(OUTPUT_DIR) $(JAVA_FILES)

$(OUTPUT_DIR):
	mkdir -p $(OUTPUT_DIR)

clean:
	rm -rf $(OUTPUT_DIR)
