JAVAC = javac
JAVA_FILES = com/example/cmpt434project/*.java
MODULE_PATH = javafx-sdk-21.0.2/lib
CLASS_FILES = com/example/cmpt434project/*.class

.PHONY: all clean

all:
	$(JAVAC) --module-path $(MODULE_PATH) --add-modules ALL-MODULE-PATH $(JAVA_FILES)

clean:
	rm -rf $(CLASS_FILES)
