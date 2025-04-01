# Set JavaFX path
$JavaFXPath = "src/javafx-sdk-24/lib"

# Run the JavaFX application with arguments
java --module-path $JavaFXPath --add-modules ALL-MODULE-PATH -cp . src.com.example.cmpt434project.Main @args
