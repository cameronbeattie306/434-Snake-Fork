JAVAC = javac
JAVA_FILES = src/com/example/cmpt434project/*.java
MODULE_PATH = src/javafx-sdk-21/lib
CLASS_FILES = src/com/example/cmpt434project/*.class

.PHONY: all clean

all:
	$(JAVAC) --module-path $(MODULE_PATH) --add-modules ALL-MODULE-PATH $(JAVA_FILES)

clean:
	rm -rf $(CLASS_FILES)
